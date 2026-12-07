/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import app.MainApp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import model.Bike;
import model.Boost;
import model.GameManager;
import model.Obstacle;
import model.OilSpill;
import model.Player;
import model.Track;
import model.TrackObject;
import model.Truck;
import model.Vehicle;

public class RaceScene {

    private static final double WIDTH = 1280.0;
    private static final double HEIGHT = 720.0;
    private static final double ROAD_WIDTH = GameManager.ROAD_HALF_WIDTH * 2.0;
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat AUDIO_FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private static final Color[] CELEBRATION_COLORS = {
        Color.web("#0d47a1"),
        Color.web("#ff1744"),
        Color.web("#1565c0"),
        Color.web("#ff5252"),
        Color.web("#1e3a8a"),
        Color.web("#ffffff")
    };

    private static final Color[] SPARK_COLORS = {
        Color.web("#ff1744"),
        Color.web("#ff5252"),
        Color.web("#ffffff"),
        Color.web("#1565c0")
    };

    private final MainApp app;
    private final GameManager gameManager;
    private final Scene scene;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final WritableImage trackSnapshot;
    private final HUD hud;
    private final WinnerScreen winnerScreen;
    private final Set<KeyCode> activeKeys;
    private final List<ConfettiParticle> confetti;
    private final List<Firework> fireworks;
    private final List<Spark> collisionSparks;
    private final List<SkidMark> skidMarks;
    private final Random random;

    private final SoundEngine soundEngine;
    private final short[] beepSamples;
    private final short[] goSamples;
    private final short[] crashSamples;
    private final short[] turboSamples;
    private final short[] skidSamples;

    private AnimationTimer gameLoop;
    private long lastFrameTime;
    private boolean winnerDisplayed;
    private double fireworkSpawnTimer;
    private int lastCountdownStep;
    private double goDisplayTimer;
    private double crashSoundCooldown;
    private double turboSoundCooldown;
    private double skidSoundCooldown;
    private double screenShakeTimer;

    public RaceScene(MainApp app, GameManager gameManager) {
        this.app = app;
        this.gameManager = gameManager;
        this.activeKeys = new HashSet<>();
        this.confetti = new ArrayList<>();
        this.fireworks = new ArrayList<>();
        this.collisionSparks = new ArrayList<>();
        this.skidMarks = new ArrayList<>();
        this.random = new Random();
        this.lastFrameTime = 0L;
        this.winnerDisplayed = false;
        this.fireworkSpawnTimer = 0.0;
        this.lastCountdownStep = -1;
        this.goDisplayTimer = 0.0;
        this.crashSoundCooldown = 0.0;
        this.turboSoundCooldown = 0.0;
        this.skidSoundCooldown = 0.0;
        this.screenShakeTimer = 0.0;

        this.beepSamples = buildCountdownBeepSamples();
        this.goSamples = buildCountdownGoSamples();
        this.crashSamples = buildCrashSamples();
        this.turboSamples = buildTurboSamples();
        this.skidSamples = buildSkidSamples();
        this.soundEngine = new SoundEngine();
        this.soundEngine.start();

        this.canvas = new Canvas(WIDTH, HEIGHT);
        this.gc = canvas.getGraphicsContext2D();
        this.trackSnapshot = createStaticTrackSnapshot();

        this.hud = new HUD();
        Node hudNode = hud.getNode();
        if (hudNode instanceof Region) {
            ((Region) hudNode).setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }

        this.winnerScreen = new WinnerScreen(this::handleRestart, this::handleBackToMenu);
        Node winnerNode = winnerScreen.getNode();
        if (winnerNode instanceof Region) {
            ((Region) winnerNode).setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }
        winnerNode.setVisible(false);

        StackPane root = new StackPane();
        root.getChildren().addAll(canvas, hudNode, winnerNode);
        StackPane.setAlignment(hudNode, Pos.TOP_CENTER);
        StackPane.setMargin(hudNode, new Insets(8, 0, 0, 0));
        StackPane.setAlignment(winnerNode, Pos.CENTER);

        this.scene = new Scene(root, WIDTH, HEIGHT);
        setupControls();
        setupGameLoop();

        hud.update(gameManager);
        render();
    }

    private WritableImage createStaticTrackSnapshot() {
        Canvas bgCanvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext bgGc = bgCanvas.getGraphicsContext2D();
        drawEnvironment(bgGc);
        drawCircuit(bgGc);
        drawTrackDecorations(bgGc);
        drawStartGridAndGantry(bgGc);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return bgCanvas.snapshot(params, null);
    }

    private short[] buildCountdownBeepSamples() {
        int durationMs = 230;
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        short[] samples = new short[numSamples];
        int attackSamples = (int) (0.015 * SAMPLE_RATE);

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            double t = i / SAMPLE_RATE;
            double env = Math.pow(1.0 - progress, 1.35);
            if (i < attackSamples) {
                env *= (double) i / attackSamples;
            }
            double wave = 0.65 * Math.sin(2.0 * Math.PI * 440.0 * t)
                        + 0.22 * Math.sin(2.0 * Math.PI * 220.0 * t)
                        + 0.13 * Math.sin(2.0 * Math.PI * 880.0 * t);
            samples[i] = (short) (wave * env * 10500);
        }
        return samples;
    }

    private short[] buildCountdownGoSamples() {
        int durationMs = 460;
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        short[] samples = new short[numSamples];
        int attackSamples = (int) (0.015 * SAMPLE_RATE);

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            double t = i / SAMPLE_RATE;
            double env = Math.pow(1.0 - progress, 1.45);
            if (i < attackSamples) {
                env *= (double) i / attackSamples;
            }
            double wave = 0.50 * Math.sin(2.0 * Math.PI * 880.0 * t)
                        + 0.30 * Math.sin(2.0 * Math.PI * 659.25 * t)
                        + 0.20 * Math.sin(2.0 * Math.PI * 440.0 * t);
            samples[i] = (short) (wave * env * 11500);
        }
        return samples;
    }

    private short[] buildCrashSamples() {
        int durationMs = 170;
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        short[] samples = new short[numSamples];
        Random noiseRand = new Random(42);
        double lpNoise = 0.0;

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            double t = i / SAMPLE_RATE;
            double env = Math.pow(1.0 - progress, 2.1);
            if (i < 180) {
                env *= i / 180.0;
            }

            double freq = 115.0 * (1.0 - 0.62 * progress);
            double thud = Math.sin(2.0 * Math.PI * freq * t);

            double rawNoise = noiseRand.nextDouble() * 2.0 - 1.0;
            lpNoise += 0.14 * (rawNoise - lpNoise);

            double wave = (0.72 * thud + 0.45 * lpNoise) * env;
            samples[i] = (short) Math.max(-32767, Math.min(32767, wave * 13000));
        }
        return samples;
    }

    private short[] buildTurboSamples() {
        int durationMs = 460;
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        short[] samples = new short[numSamples];
        Random whooshRand = new Random(77);
        double phase = 0.0;
        double lpAir = 0.0;

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            double env = (progress < 0.14)
                    ? (progress / 0.14)
                    : Math.pow(1.0 - (progress - 0.14) / 0.86, 1.4);

            double freq = 135.0 + 215.0 * Math.sin(progress * Math.PI * 0.65);
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;

            double spool = 0.48 * Math.sin(phase) + 0.22 * Math.sin(phase * 2.0);

            double rawAir = whooshRand.nextDouble() * 2.0 - 1.0;
            double alpha = 0.06 + 0.16 * Math.sin(progress * Math.PI);
            lpAir += alpha * (rawAir - lpAir);

            double wave = (spool + 1.35 * lpAir) * env;
            samples[i] = (short) Math.max(-32767, Math.min(32767, wave * 12000));
        }
        return samples;
    }

    private short[] buildSkidSamples() {
        int durationMs = 380;
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        short[] samples = new short[numSamples];
        Random skidRand = new Random(99);
        double phase = 0.0;
        double lpRubber = 0.0;

        for (int i = 0; i < numSamples; i++) {
            double progress = (double) i / numSamples;
            double env = (progress < 0.10)
                    ? (progress / 0.10)
                    : Math.pow(1.0 - (progress - 0.10) / 0.90, 1.3);

            double wobble = Math.sin(2.0 * Math.PI * 11.0 * (i / SAMPLE_RATE));
            double freq = 250.0 + 35.0 * wobble - 55.0 * progress;
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;

            double tireTone = 0.35 * Math.sin(phase);
            double rawFriction = skidRand.nextDouble() * 2.0 - 1.0;
            lpRubber += 0.13 * (rawFriction - lpRubber);

            double wave = (tireTone + 1.45 * lpRubber) * env;
            samples[i] = (short) Math.max(-32767, Math.min(32767, wave * 11500));
        }
        return samples;
    }

    private void setupControls() {
        scene.setOnKeyPressed(e -> activeKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> activeKeys.remove(e.getCode()));
    }

    private void setupGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrameTime == 0L) {
                    lastFrameTime = now;
                    return;
                }

                double dt = (now - lastFrameTime) / 1_000_000_000.0;
                lastFrameTime = now;
                if (dt > 0.05) {
                    dt = 0.05;
                }

                update(dt);
                render();
            }
        };
    }

    public void start() {
        lastFrameTime = 0L;
        lastCountdownStep = -1;
        goDisplayTimer = 0.0;
        gameLoop.start();
    }

    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        soundEngine.shutdown();
    }

    private void update(double dt) {
        if (goDisplayTimer > 0.0) {
            goDisplayTimer = Math.max(0.0, goDisplayTimer - dt);
        }
        if (crashSoundCooldown > 0.0) {
            crashSoundCooldown = Math.max(0.0, crashSoundCooldown - dt);
        }
        if (turboSoundCooldown > 0.0) {
            turboSoundCooldown = Math.max(0.0, turboSoundCooldown - dt);
        }
        if (skidSoundCooldown > 0.0) {
            skidSoundCooldown = Math.max(0.0, skidSoundCooldown - dt);
        }
        if (screenShakeTimer > 0.0) {
            screenShakeTimer = Math.max(0.0, screenShakeTimer - dt);
        }

        if (gameManager.isRaceStarted() && !gameManager.isRaceFinished()) {
            processPlayerOneInput(dt);
            processPlayerTwoInput(dt);
        }

        gameManager.update(dt);
        soundEngine.ambience.update(
                gameManager.getPlayerOne().getVehicle(),
                gameManager.getPlayerTwo().getVehicle(),
                activeKeys.contains(KeyCode.W), activeKeys.contains(KeyCode.UP),
                gameManager.isRaceStarted(), gameManager.isRaceFinished());

        double collisionImpact = gameManager.consumeCollisionIntensity();
        if (collisionImpact > 0.0) {
            spawnCollisionSparks(
                gameManager.getLastCollisionX(),
                gameManager.getLastCollisionY(),
                collisionImpact
            );
            if (collisionImpact > 65.0) {
                screenShakeTimer = 0.14;
            }
            if (crashSoundCooldown <= 0.0) {
                crashSoundCooldown = 0.25;
                soundEngine.play(crashSamples);
            }
        }

        if (gameManager.consumeBoostTriggered()) {
            spawnTurboSparks(gameManager.getLastBoostX(), gameManager.getLastBoostY());
            if (turboSoundCooldown <= 0.0) {
                turboSoundCooldown = 0.55;
                soundEngine.play(turboSamples);
            }
        }

        if (gameManager.consumeOilSkidTriggered()) {
            spawnOilSplatter(gameManager.getLastSkidX(), gameManager.getLastSkidY());
            if (skidSoundCooldown <= 0.0) {
                skidSoundCooldown = 0.65;
                soundEngine.play(skidSamples);
            }
        }

        recordActiveSkidEffects();
        updateSkidMarks(dt);
        updateCollisionSparks(dt);
        updateCountdownAudio();
        hud.update(gameManager);

        if (gameManager.isRaceFinished() && !winnerDisplayed) {
            winnerDisplayed = true;
            activeKeys.clear();
            startVictoryCelebration();
            winnerScreen.showWinner(gameManager.getWinner());
            winnerScreen.getNode().setVisible(true);
        }

        if (winnerDisplayed) {
            updateVictoryCelebration(dt);
        }
    }

    private void recordActiveSkidEffects() {
        if (!gameManager.isRaceStarted() || gameManager.isRaceFinished()) {
            return;
        }
        Player[] players = {gameManager.getPlayerOne(), gameManager.getPlayerTwo()};
        for (Player p : players) {
            if (p == null || p.getVehicle() == null) {
                continue;
            }
            Vehicle v = p.getVehicle();
            boolean steering = p == players[0] ? (activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.D)) : (activeKeys.contains(KeyCode.LEFT) || activeKeys.contains(KeyCode.RIGHT));
            boolean visualDrift = steering && Math.abs(v.getSpeed()) > v.getMaxSpeed() * .65;
            if (!v.hasControl() || visualDrift) {
                double rad = Math.toRadians(v.getAngle());
                double perpX = -Math.sin(rad) * 7.0;
                double perpY = Math.cos(rad) * 7.0;
                skidMarks.add(new SkidMark(v.getX() + perpX - Math.cos(rad)*15, v.getY() + perpY - Math.sin(rad)*15, rad));
                skidMarks.add(new SkidMark(v.getX() - perpX - Math.cos(rad)*15, v.getY() - perpY - Math.sin(rad)*15, rad));
                if (skidMarks.size() > 180) {
                    skidMarks.remove(0);
                    skidMarks.remove(0);
                }

                if (random.nextDouble() < 0.45) {
                    double smokeAngle = random.nextDouble() * 2.0 * Math.PI;
                    double smokeSpeed = 20.0 + random.nextDouble() * 45.0;
                    collisionSparks.add(new Spark(
                        v.getX() - Math.cos(rad) * 12.0,
                        v.getY() - Math.sin(rad) * 12.0,
                        Math.cos(smokeAngle) * smokeSpeed,
                        Math.sin(smokeAngle) * smokeSpeed,
                        Color.web("#cfd8dc"),
                        0.35
                    ));
                }
            }
        }
    }

    private void updateSkidMarks(double dt) {
        Iterator<SkidMark> it = skidMarks.iterator();
        while (it.hasNext()) {
            SkidMark sm = it.next();
            sm.age += dt;
            if (sm.age >= sm.maxAge) {
                it.remove();
            }
        }
    }

    private void drawSkidMarks() {
        for (SkidMark sm : skidMarks) {
            double alpha = Math.max(0.0, 0.55 * (1.0 - sm.age / sm.maxAge));
            gc.setFill(Color.web("#0b0e14", alpha));
            gc.setStroke(Color.rgb(8, 10, 12, alpha));
            gc.setLineWidth(2.8);
            gc.strokeLine(sm.x,sm.y,sm.x-Math.cos(sm.angle)*7,sm.y-Math.sin(sm.angle)*7);
        }
    }

    private void spawnTurboSparks(double cx, double cy) {
        for (int i = 0; i < 18; i++) {
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double speed = 75.0 + random.nextDouble() * 165.0;
            Color c = (i % 2 == 0) ? Color.web("#0d47a1") : Color.web("#2563eb");
            collisionSparks.add(new Spark(
                cx,
                cy,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                c,
                0.36
            ));
        }
    }

    private void spawnOilSplatter(double cx, double cy) {
        for (int i = 0; i < 16; i++) {
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double speed = 55.0 + random.nextDouble() * 120.0;
            Color c = (i % 2 == 0) ? Color.web("#ff1744") : Color.web("#1565c0");
            collisionSparks.add(new Spark(
                cx,
                cy,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                c,
                0.42
            ));
        }
    }

    private void spawnCollisionSparks(double cx, double cy, double intensity) {
        int count = Math.min(28, Math.max(12, (int) (intensity / 12.0)));
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double speed = 85.0 + random.nextDouble() * 195.0;
            Color color = SPARK_COLORS[random.nextInt(SPARK_COLORS.length)];
            collisionSparks.add(new Spark(
                cx,
                cy,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                color,
                0.32 + random.nextDouble() * 0.14
            ));
        }
    }

    private void updateCollisionSparks(double dt) {
        Iterator<Spark> it = collisionSparks.iterator();
        while (it.hasNext()) {
            Spark s = it.next();
            s.age += dt;
            s.x += s.vx * dt;
            s.y += s.vy * dt;
            s.vx *= 0.92;
            s.vy *= 0.92;
            if (s.age >= s.maxAge) {
                it.remove();
            }
        }
    }

    private void drawCollisionSparks() {
        for (Spark s : collisionSparks) {
            double alpha = Math.max(0.0, 1.0 - (s.age / s.maxAge));
            if (s.color.equals(Color.web("#cfd8dc"))) {
                double r=3+12*(1-alpha);
                gc.setFill(new RadialGradient(0,0,s.x,s.y,r,false,CycleMethod.NO_CYCLE,new Stop(0,Color.rgb(195,201,210,alpha*.28)),new Stop(1,Color.TRANSPARENT)));
                gc.fillOval(s.x-r,s.y-r,2*r,2*r); continue;
            }
            gc.setFill(s.color.deriveColor(0, 1, 1, alpha * 0.4));
            gc.fillOval(s.x - 4.5, s.y - 4.5, 9, 9);

            gc.setFill(s.color.deriveColor(0, 1, 1, alpha));
            gc.fillOval(s.x - 2.2, s.y - 2.2, 4.4, 4.4);
        }
    }

    private void updateCountdownAudio() {
        if (!gameManager.isRaceStarted()) {
            int step = (int) Math.ceil(gameManager.getCountdownRemaining());
            if (step > 0 && step != lastCountdownStep) {
                lastCountdownStep = step;
                soundEngine.play(beepSamples);
            }
        } else if (lastCountdownStep != 0) {
            lastCountdownStep = 0;
            goDisplayTimer = 0.75;
            soundEngine.play(goSamples);
        }
    }

    private void startVictoryCelebration() {
        confetti.clear();
        fireworks.clear();
        fireworkSpawnTimer = 0.0;

        for (int i = 0; i < 130; i++) {
            confetti.add(new ConfettiParticle(
                random.nextDouble() * WIDTH,
                -random.nextDouble() * HEIGHT * 0.6,
                (random.nextDouble() - 0.5) * 90.0,
                95.0 + random.nextDouble() * 140.0,
                random.nextDouble() * 360.0,
                (random.nextDouble() - 0.5) * 320.0,
                CELEBRATION_COLORS[random.nextInt(CELEBRATION_COLORS.length)]
            ));
        }

        spawnFireworkBurst(280, 195);
        spawnFireworkBurst(1000, 195);
        spawnFireworkBurst(640, 160);
    }

    private void updateVictoryCelebration(double dt) {
        for (ConfettiParticle p : confetti) {
            p.x += p.vx * dt + Math.sin(p.y * 0.03) * 28.0 * dt;
            p.y += p.vy * dt;
            p.rotation += p.vRot * dt;

            if (p.y > HEIGHT + 15) {
                p.y = -12;
                p.x = random.nextDouble() * WIDTH;
            }
        }

        fireworkSpawnTimer += dt;
        if (fireworkSpawnTimer >= 0.65) {
            fireworkSpawnTimer = 0.0;
            double fx = 180.0 + random.nextDouble() * (WIDTH - 360.0);
            double fy = 120.0 + random.nextDouble() * 240.0;
            spawnFireworkBurst(fx, fy);
        }

        Iterator<Firework> it = fireworks.iterator();
        while (it.hasNext()) {
            Firework fw = it.next();
            fw.age += dt;
            for (Spark s : fw.sparks) {
                s.x += s.vx * dt;
                s.y += s.vy * dt;
                s.vy += 140.0 * dt;
                s.vx *= 0.98;
            }
            if (fw.age >= fw.maxAge) {
                it.remove();
            }
        }
    }

    private void spawnFireworkBurst(double cx, double cy) {
        Color mainColor = CELEBRATION_COLORS[random.nextInt(CELEBRATION_COLORS.length)];
        Color secondColor = CELEBRATION_COLORS[random.nextInt(CELEBRATION_COLORS.length)];
        List<Spark> sparks = new ArrayList<>();
        int count = 34;

        for (int i = 0; i < count; i++) {
            double angle = (2.0 * Math.PI * i) / count + (random.nextDouble() - 0.5) * 0.15;
            double speed = 65.0 + random.nextDouble() * 145.0;
            sparks.add(new Spark(
                cx,
                cy,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                i % 2 == 0 ? mainColor : secondColor
            ));
        }

        fireworks.add(new Firework(sparks, 1.15));
    }

    private void drawVictoryCelebration() {
        if (!winnerDisplayed) {
            return;
        }

        for (Firework fw : fireworks) {
            double alpha = Math.max(0.0, 1.0 - (fw.age / fw.maxAge));
            for (Spark s : fw.sparks) {
                gc.setFill(s.color.deriveColor(0, 1, 1, alpha * 0.35));
                gc.fillOval(s.x - 5, s.y - 5, 10, 10);

                gc.setFill(s.color.deriveColor(0, 1, 1, alpha));
                gc.fillOval(s.x - 2.5, s.y - 2.5, 5, 5);
            }
        }

        for (ConfettiParticle p : confetti) {
            gc.save();
            gc.translate(p.x, p.y);
            gc.rotate(p.rotation);
            gc.setFill(p.color);
            gc.fillRect(-5, -3, 10, 6);
            gc.restore();
        }
    }

    private void processPlayerOneInput(double dt) {
        Player p1 = gameManager.getPlayerOne();
        if (p1 == null || p1.getVehicle() == null) {
            return;
        }
        Vehicle v = p1.getVehicle();

        if (activeKeys.contains(KeyCode.W)) {
            v.accelerate(dt);
        } else if (activeKeys.contains(KeyCode.S)) {
            v.brakeOrReverse(dt);
        } else {
            v.applyFriction(dt);
        }

        if (activeKeys.contains(KeyCode.A)) {
            v.steerLeft(dt);
        }
        if (activeKeys.contains(KeyCode.D)) {
            v.steerRight(dt);
        }
    }

    private void processPlayerTwoInput(double dt) {
        Player p2 = gameManager.getPlayerTwo();
        if (p2 == null || p2.getVehicle() == null) {
            return;
        }
        Vehicle v = p2.getVehicle();

        if (activeKeys.contains(KeyCode.UP)) {
            v.accelerate(dt);
        } else if (activeKeys.contains(KeyCode.DOWN)) {
            v.brakeOrReverse(dt);
        } else {
            v.applyFriction(dt);
        }

        if (activeKeys.contains(KeyCode.LEFT)) {
            v.steerLeft(dt);
        }
        if (activeKeys.contains(KeyCode.RIGHT)) {
            v.steerRight(dt);
        }
    }

    private void render() {
        gc.save();
        if (screenShakeTimer > 0.0) {
            double shakeX = (random.nextDouble() - 0.5) * 7.0;
            double shakeY = (random.nextDouble() - 0.5) * 7.0;
            gc.translate(shakeX, shakeY);
        }

        gc.drawImage(trackSnapshot, 0, 0);
        drawSpectatorMotion();
        drawSkidMarks();
        drawTrackObjects();
        drawVehicles();
        drawCollisionSparks();
        gc.restore();

        drawVictoryCelebration();
        drawCountdownOverlay();
    }

    // Lightweight animated flags and camera flashes; spectators themselves are cached.
    private void drawSpectatorMotion() {
        double t = gameManager.getElapsedTime();
        if (!gameManager.isRaceStarted()) t = GameManager.COUNTDOWN_SECONDS - gameManager.getCountdownRemaining();
        for (int i=0; i<12; i++) {
            double x = i < 6 ? 20 + i*91 : 780 + (i-6)*91;
            double y = 48 + (i%2)*9;
            double wave = Math.sin(t*4 + i*1.8)*2.3;
            gc.setStroke(Color.web("#c6cbd0")); gc.setLineWidth(.8);
            gc.strokeLine(x,y,x,y-8);
            gc.setFill(Color.web(i<6 ? "#5bade8" : "#d65962"));
            gc.fillPolygon(new double[]{x,x+9,x+9,x},new double[]{y-8,y-7+wave,y-3+wave,y-4},4);
            if (Math.sin(t*3.2+i*9.2) > .985) {
                gc.setFill(Color.rgb(232,244,255,.8)); gc.fillOval(x+13,y-5,2.5,2.5);
            }
        }
    }

    private void drawEnvironment(GraphicsContext targetGc) {
        targetGc.setFill(RacingArt.texture("grass", 160));
        targetGc.fillRect(0, 0, WIDTH, HEIGHT);
        targetGc.setFill(new RadialGradient(0, 0, 640, 360, 735, false,
                CycleMethod.NO_CYCLE, new Stop(0, Color.rgb(90, 107, 55, .08)),
                new Stop(1, Color.rgb(0, 0, 0, .54))));
        targetGc.fillRect(0, 0, WIDTH, HEIGHT);
        drawGrandstands(targetGc);
        drawCenterTriangleHedge(targetGc);
        drawNightTree(targetGc, 525, 65, 14);
        drawNightTree(targetGc, 755, 65, 14);
        drawNightTree(targetGc, 275, 378, 22);
        drawNightTree(targetGc, 998, 376, 22);
        drawNightTree(targetGc, 345, 445, 12);
        drawNightTree(targetGc, 931, 425, 12);
    }

    private void drawGrandstands(GraphicsContext targetGc) {
        // All seating remains outside the road. Deterministic art in the cached background.
        drawStand(targetGc, 0, 0, 515, 74);
        drawStand(targetGc, 765, 0, 515, 74);
        drawStand(targetGc, 0, 693, 525, 27);
        drawStand(targetGc, 755, 693, 525, 27);
        drawStand(targetGc, 0, 105, 29, 490);
        drawStand(targetGc, 1251, 105, 29, 490);
        targetGc.setFill(RacingArt.texture("concrete", 120));
        targetGc.fillRect(535, 0, 210, 47);
        targetGc.fillRect(535, 695, 210, 25);
        targetGc.setFill(Color.web("#121b23"));
        targetGc.fillRect(535, 41, 210, 5);
        targetGc.setFont(Font.font("System", FontWeight.BOLD, 11));
        targetGc.setTextAlign(TextAlignment.CENTER);
        targetGc.setFill(Color.web("#d9e0e5"));
        targetGc.fillText("MOTORSPORT  /  CHAMPIONSHIP", 640, 714);
    }

    private void drawStand(GraphicsContext g, double x, double y, double w, double h) {
        g.save();
        g.setFill(Color.web("#10161c"));
        g.fillRect(x, y, w, h);
        boolean vertical = h > w;
        double length = vertical ? h : w;
        double depth = vertical ? w : h;
        g.translate(x, y);
        if (vertical) { g.translate(w, 0); g.rotate(90); }
        g.setFill(RacingArt.texture("concrete", 96));
        g.fillRect(2, 2, length - 4, depth - 4);
        Random crowd = new Random((long)(x * 17 + y * 31 + 123));
        Color[] jackets = {Color.web("#354c69"), Color.web("#b9bec4"), Color.web("#162333"),
            Color.web("#7d303b"), Color.web("#96784e"), Color.web("#505a62"), Color.web("#32637b")};
        for (double row = 5; row < depth - 7; row += 9) {
            g.setFill(Color.web("#252b31"));
            g.fillRect(3, row + 4, length - 6, 3);
            for (double col = 7; col < length - 5; col += 6.5) {
                if ((int)col % 86 < 6 || crowd.nextDouble() < .14) continue;
                double jitter = crowd.nextDouble() * 1.5;
                g.setFill(Color.rgb(0, 0, 0, .45));
                g.fillOval(col - 2, row + 1, 5, 6);
                g.setFill(jackets[crowd.nextInt(jackets.length)]);
                g.fillRoundRect(col - 2.2, row, 4.4, 5.4, 2, 2);
                g.setFill(Color.web(crowd.nextBoolean() ? "#c2a08a" : "#8e6f60"));
                g.fillOval(col - 1.25, row - 1.8 + jitter, 2.5, 2.5);
                if (crowd.nextDouble() < .10) {
                    g.setStroke(Color.web("#d5d6cd")); g.setLineWidth(.7);
                    g.strokeLine(col, row, col + 3, row - 3);
                }
            }
        }
        g.setFill(Color.web("#0c1116"));
        g.fillRect(0, depth - 5, length, 5);
        g.setStroke(Color.web("#8a939b")); g.setLineWidth(1);
        g.strokeLine(0, depth - 5, length, depth - 5);
        for (double col = 4; col < length; col += 12) g.strokeLine(col, depth - 5, col, depth - 1);
        g.restore();
    }

    private void drawCenterTriangleHedge(GraphicsContext targetGc) {
        double[] xs = {555, 725, 640};
        double[] ys = {175, 175, 310};

        targetGc.setStroke(Color.web("#142b17"));
        targetGc.setLineWidth(24);
        targetGc.setLineJoin(StrokeLineJoin.ROUND);
        targetGc.strokePolygon(xs, ys, 3);

        targetGc.setStroke(Color.web("#2e5a31"));
        targetGc.setLineWidth(16);
        targetGc.strokePolygon(xs, ys, 3);

        targetGc.setFill(Color.web("#1d3b21"));
        targetGc.fillPolygon(xs, ys, 3);
    }

    private void drawNightTree(GraphicsContext g, double cx, double cy, double r) {
        g.setFill(Color.rgb(0, 0, 0, .35));
        g.fillOval(cx-r+5, cy-r+6, r*2, r*2);
        Random leaves = new Random((long)(cx*11+cy*19));
        for (int i=0; i<52; i++) {
            double a=leaves.nextDouble()*Math.PI*2, d=Math.sqrt(leaves.nextDouble())*r*.76;
            double size=r*(.22+leaves.nextDouble()*.30);
            int shade=leaves.nextInt(23);
            g.setFill(Color.rgb(22+shade, 42+shade, 22+shade/2));
            g.fillOval(cx+Math.cos(a)*d-size/2, cy+Math.sin(a)*d-size/2, size, size);
        }
    }

    private void drawCircuit(GraphicsContext targetGc) {
        List<double[]> pts = GameManager.getTrackCenterline();
        if (pts.isEmpty()) return;
        targetGc.setLineCap(StrokeLineCap.ROUND);
        targetGc.setLineJoin(StrokeLineJoin.ROUND);
        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#0c1013"));
        targetGc.setLineWidth(ROAD_WIDTH + 22); targetGc.stroke();
        tracePath(targetGc, pts);
        targetGc.setStroke(RacingArt.texture("concrete", 110));
        targetGc.setLineWidth(ROAD_WIDTH + 13); targetGc.stroke();
        tracePath(targetGc, pts);
        targetGc.setStroke(RacingArt.texture("asphalt", 170));
        targetGc.setLineWidth(ROAD_WIDTH); targetGc.stroke();
        // Rubbered-in racing line; the same centreline is used by the physics.
        tracePath(targetGc, pts);
        targetGc.setStroke(Color.rgb(9, 13, 17, .15));
        targetGc.setLineWidth(44); targetGc.stroke();
        tracePath(targetGc, pts);
        targetGc.setStroke(Color.rgb(155,165,175,.055)); targetGc.setLineWidth(20); targetGc.stroke();
        for (int side : new int[]{-1, 1}) {
            traceOffset(targetGc, pts, side * 29);
            targetGc.setLineWidth(1.5); targetGc.setStroke(Color.rgb(12, 14, 17, .32)); targetGc.stroke();
            traceOffset(targetGc, pts, side * (GameManager.ROAD_HALF_WIDTH-3));
            targetGc.setLineWidth(1.6); targetGc.setStroke(Color.web("#d5d7d1")); targetGc.stroke();
        }
        tracePath(targetGc, pts);
        targetGc.setLineDashes(15, 13);
        targetGc.setStroke(Color.rgb(214, 219, 222, .42));
        targetGc.setLineWidth(1.2); targetGc.stroke(); targetGc.setLineDashes(0);
        drawNeonSideWalls(targetGc, pts);
        drawTireBarrierArc(targetGc, pts);
    }

    private void traceOffset(GraphicsContext g, List<double[]> pts, double offset) {
        g.beginPath();
        double[] first=offsetPoint(pts, 0, offset); g.moveTo(first[0], first[1]);
        for (int i=1;i<pts.size();i++) { double[] p=offsetPoint(pts,i,offset); g.lineTo(p[0],p[1]); }
        g.closePath();
    }

    private void tracePath(GraphicsContext targetGc, List<double[]> pts) {
        targetGc.beginPath();
        double[] first = pts.get(0);
        targetGc.moveTo(first[0], first[1]);
        for (int i = 1; i < pts.size(); i++) {
            double[] p = pts.get(i);
            targetGc.lineTo(p[0], p[1]);
        }
        targetGc.closePath();
    }

    private void drawTireBarrierArc(GraphicsContext targetGc, List<double[]> pts) {
        int n = pts.size();
        double outerOffset = GameManager.ROAD_HALF_WIDTH + 13.0;

        for (int i = 0; i < n; i += 2) {
            double[] p = pts.get(i);
            boolean rightSweep = p[0] > 940.0 && p[1] > 170.0 && p[1] < 580.0;
            boolean leftSweep = p[0] < 240.0 && p[1] > 180.0 && p[1] < 580.0;
            if (rightSweep || leftSweep) {
                double[] wallPt = offsetPoint(pts, i, outerOffset);
                double wx = wallPt[0];
                double wy = wallPt[1];

                targetGc.setFill(Color.web("#181c24"));
                targetGc.fillOval(wx - 7, wy - 7, 14, 14);
                targetGc.setStroke(Color.web("#556070"));
                targetGc.setLineWidth(1.5);
                targetGc.strokeOval(wx - 5, wy - 5, 10, 10);
            }
        }
    }

    private void drawNeonSideWalls(GraphicsContext g, List<double[]> pts) {
        int n=pts.size();
        for (int side : new int[]{-1,1}) {
            double distance=0;
            for (int i=0;i<n;i++) {
                double[] a=offsetPoint(pts,i,side*(GameManager.ROAD_HALF_WIDTH+1));
                double[] b=offsetPoint(pts,(i+1)%n,side*(GameManager.ROAD_HALF_WIDTH+1));
                g.setLineWidth(7); g.setStroke(((int)(distance/13)%2==0) ? Color.web("#c8c8be") : Color.web("#a42d35"));
                g.strokeLine(a[0],a[1],b[0],b[1]);
                distance+=Math.hypot(b[0]-a[0],b[1]-a[1]);
            }
            traceOffset(g,pts,side*(GameManager.ROAD_HALF_WIDTH+8));
            g.setStroke(Color.web("#111820")); g.setLineWidth(4.5); g.stroke();
            traceOffset(g,pts,side*(GameManager.ROAD_HALF_WIDTH+8));
            g.setStroke(Color.web("#858e97")); g.setLineWidth(1.4); g.stroke();
            for (int i=0;i<n;i+=4) {
                double[] a=offsetPoint(pts,i,side*(GameManager.ROAD_HALF_WIDTH+9));
                g.setFill(Color.web("#a7aeb1")); g.fillRect(a[0]-1,a[1]-1,2,2);
            }
        }
    }

    private double[] offsetPoint(List<double[]> pts, int idx, double offset) {
        int n = pts.size();
        double[] prev = pts.get((idx - 1 + n) % n);
        double[] curr = pts.get(idx);
        double[] next = pts.get((idx + 1) % n);

        double tx = next[0] - prev[0];
        double ty = next[1] - prev[1];
        double len = Math.hypot(tx, ty);
        if (len == 0) {
            return new double[]{curr[0], curr[1]};
        }
        double nx = -ty / len;
        double ny = tx / len;
        return new double[]{curr[0] + nx * offset, curr[1] + ny * offset};
    }

    private void drawTrackDecorations(GraphicsContext targetGc) {
        drawIslandBarrier(targetGc, 310, 315, -25, true);
        drawIslandBarrier(targetGc, 300, 475, 20, false);
        drawIslandBarrier(targetGc, 965, 315, 25, true);
        drawIslandBarrier(targetGc, 965, 475, -20, false);

        drawTrafficCone(targetGc, 915, 295);
        drawTrafficCone(targetGc, 915, 450);
        drawTrafficCone(targetGc, 1015, 480);

        drawRoadChevronStrip(targetGc, 115, 345, 90, Color.web("#1565c0"));
        drawRoadChevronStrip(targetGc, 1165, 415, -90, Color.web("#ff1744"));

        drawStreetLamp(targetGc, 135, 130);
        drawStreetLamp(targetGc, 560, 92);
        drawStreetLamp(targetGc, 720, 92);
        drawStreetLamp(targetGc, 1145, 130);
        drawStreetLamp(targetGc, 28, 365);
        drawStreetLamp(targetGc, 1252, 365);
        drawStreetLamp(targetGc, 515, 695);
        drawStreetLamp(targetGc, 765, 695);
    }

    private void drawIslandBarrier(GraphicsContext targetGc, double cx, double cy, double angleDeg, boolean hazardRed) {
        targetGc.save();
        targetGc.translate(cx, cy);
        targetGc.rotate(angleDeg);

        Color glow = hazardRed ? Color.web("#ff1744", 0.35) : Color.web("#0d47a1", 0.50);
        Color main = hazardRed ? Color.web("#ff1744") : Color.web("#1565c0");

        targetGc.setFill(glow);
        targetGc.fillRoundRect(-34, -12, 68, 24, 8, 8);

        targetGc.setFill(Color.web("#263238"));
        targetGc.fillRect(-26, 6, 5, 10);
        targetGc.fillRect(21, 6, 5, 10);

        targetGc.setFill(main);
        targetGc.fillRoundRect(-28, -7, 56, 14, 4, 4);

        targetGc.setFill(Color.WHITE);
        for (int x = -20; x <= 14; x += 14) {
            targetGc.fillPolygon(
                    new double[]{x, x + 6, x + 2, x - 4},
                    new double[]{-6, -6, 6, 6},
                    4
            );
        }
        targetGc.restore();
    }

    private void drawTrafficCone(GraphicsContext targetGc, double x, double y) {
        targetGc.setFill(Color.web("#ff1744"));
        targetGc.fillOval(x - 7, y - 7, 14, 14);
        targetGc.setFill(Color.WHITE);
        targetGc.fillOval(x - 4, y - 4, 8, 8);
        targetGc.setFill(Color.web("#ff1744"));
        targetGc.fillOval(x - 2, y - 2, 4, 4);
    }

    private void drawRoadChevronStrip(GraphicsContext targetGc, double x, double y, double angleDeg, Color color) {
        targetGc.save();
        targetGc.translate(x, y);
        targetGc.rotate(angleDeg);

        for (int i = -1; i <= 1; i++) {
            double ox = i * 14.0;
            targetGc.setStroke(color.deriveColor(0, 1, 1, 0.45));
            targetGc.setLineWidth(7.0);
            targetGc.strokePolyline(
                    new double[]{ox - 6, ox + 5, ox - 6},
                    new double[]{-10, 0, 10},
                    3
            );
            targetGc.setStroke(color.brighter());
            targetGc.setLineWidth(3.0);
            targetGc.strokePolyline(
                    new double[]{ox - 6, ox + 5, ox - 6},
                    new double[]{-10, 0, 10},
                    3
            );
        }
        targetGc.restore();
    }

    private void drawStreetLamp(GraphicsContext g, double x, double y) {
        g.setFill(new RadialGradient(0,0,x,y,64,false,CycleMethod.NO_CYCLE,
                new Stop(0,Color.rgb(222,235,250,.20)),new Stop(.45,Color.rgb(207,224,240,.08)),
                new Stop(1,Color.TRANSPARENT)));
        g.fillOval(x-64,y-64,128,128);
        g.setFill(Color.web("#303942")); g.fillRoundRect(x-9,y-4,18,8,2,2);
        g.setFill(Color.web("#f3f7ff"));
        for(int i=0;i<4;i++) g.fillOval(x-7+i*4,y-2,3,4);
    }

    private void drawStartGridAndGantry(GraphicsContext targetGc) {
        double[] boxYs = {598.0, 642.0};
        targetGc.setStroke(Color.web("#cfd8dc", 0.85));
        targetGc.setLineWidth(2.5);
        for (double by : boxYs) {
            targetGc.strokePolyline(
                    new double[]{338, 302, 302, 338},
                    new double[]{by - 14, by - 14, by + 14, by + 14},
                    4
            );
        }

        double gx = 395.0;
        double topY = 560.0;
        double botY = 680.0;

        int rows = 12;
        double cellH = (botY - topY) / rows;
        for (int r = 0; r < rows; r++) {
            targetGc.setFill(r % 2 == 0 ? Color.web("#eceff1") : Color.web("#263238"));
            targetGc.fillRect(gx - 6, topY + r * cellH, 6, cellH);
            targetGc.setFill(r % 2 == 0 ? Color.web("#263238") : Color.web("#eceff1"));
            targetGc.fillRect(gx, topY + r * cellH, 6, cellH);
        }

        targetGc.setFill(Color.web("#0b1118", 0.16));
        targetGc.fillRect(gx - 22, topY - 12, 44, (botY - topY) + 24);

        targetGc.setFill(Color.web("#455a64"));
        targetGc.fillRect(gx - 10, topY - 18, 20, 12);
        targetGc.fillRect(gx - 10, botY + 6, 20, 12);
        targetGc.setStroke(Color.web("#90a4ae"));
        targetGc.setLineWidth(2.0);
        targetGc.strokeRect(gx - 10, topY - 18, 20, 12);
        targetGc.strokeRect(gx - 10, botY + 6, 20, 12);

        for (double ly : new double[]{topY - 12, botY + 12}) {
            targetGc.setFill(Color.web("#2563eb"));
            targetGc.fillOval(gx - 4, ly - 3, 8, 6);
        }
    }

    private void drawTrackObjects() {
        Track track = gameManager.getTrack();
        if (track == null || track.getTrackObjects() == null) {
            return;
        }

        for (TrackObject obj : track.getTrackObjects()) {
            if (obj == null || !obj.isActive()) {
                continue;
            }

            double x = obj.getX();
            double y = obj.getY();
            double r = obj.getRadius();
            double angle = getNearestTrackAngle(x, y);

            if (obj instanceof Boost) {
                gc.save();
                gc.translate(x, y);
                gc.rotate(angle);

                gc.setFill(Color.rgb(5, 11, 18, 0.78));
                gc.fillRoundRect(-r - 9, -r * 0.95 - 6, (r + 9) * 2, (r * 0.95 + 6) * 2, 12, 12);
                gc.setFill(new LinearGradient(-r, -r, r, r, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#314354")),
                        new Stop(0.55, Color.web("#111922")),
                        new Stop(1, Color.web("#3b4d63"))));
                gc.fillRoundRect(-r - 2, -r * 0.82, (r + 2) * 2, r * 1.64, 10, 10);
                gc.setStroke(Color.web("#90a4b8", 0.7));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(-r - 2, -r * 0.82, (r + 2) * 2, r * 1.64, 10, 10);

                gc.setFill(Color.web("#0a2040"));
                gc.fillRoundRect(-r + 4, -r * 0.54, (r - 1) * 2, r * 1.08, 8, 8);
                gc.setStroke(Color.web("#61b8ff", 0.95));
                gc.setLineWidth(2.8);
                gc.strokePolyline(new double[]{-11, -1, -11}, new double[]{-8, 0, 8}, 3);
                gc.strokePolyline(new double[]{2, 12, 2}, new double[]{-8, 0, 8}, 3);
                gc.setFill(Color.web("#8fd6ff", 0.25));
                gc.fillRoundRect(-r + 4, -r * 0.54, (r - 1) * 2, r * 1.08, 8, 8);
                gc.restore();
            } else if (obj instanceof Obstacle) {
                gc.save();
                gc.translate(x, y);
                gc.rotate(angle + 90.0);

                double halfW = r + 7.0;
                gc.setFill(Color.rgb(0, 0, 0, 0.22));
                gc.fillOval(-halfW - 6.0, -11.0, (halfW + 6.0) * 2.0, 22.0);
                gc.setFill(new LinearGradient(0, -9, 0, 9, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#ff9b8f")),
                        new Stop(0.5, Color.web("#e44738")),
                        new Stop(1, Color.web("#a51612"))));
                gc.fillRoundRect(-halfW, -7.0, halfW * 2.0, 14.0, 6.0, 6.0);
                gc.setStroke(Color.web("#ffd7d1", 0.55));
                gc.setLineWidth(1.2);
                gc.strokeRoundRect(-halfW, -7.0, halfW * 2.0, 14.0, 6.0, 6.0);

                gc.setFill(Color.web("#eef2f7"));
                for (double sx = -halfW + 4.0; sx <= halfW - 11.0; sx += 18.0) {
                    gc.fillPolygon(
                            new double[]{sx, sx + 10.0, sx + 18.0, sx + 8.0},
                            new double[]{7.0, 7.0, -7.0, -7.0},
                            4
                    );
                }
                gc.setFill(Color.web("#1b232c"));
                gc.fillRoundRect(-halfW - 6.0, -4.5, 6.5, 9.0, 3, 3);
                gc.fillRoundRect(halfW - 0.5, -4.5, 6.5, 9.0, 3, 3);
                gc.restore();
            } else if (obj instanceof OilSpill) {
                gc.save();
                gc.translate(x, y);
                gc.rotate(angle * 0.2);
                gc.setFill(Color.rgb(0, 0, 0, 0.34));
                gc.fillOval(-r * 1.00, -r * 0.74, r * 2.0, r * 1.46);
                gc.setFill(new RadialGradient(0, 0, -r * 0.18, -r * 0.12, r * 1.08, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#222e35", 0.82)),
                        new Stop(0.22, Color.web("#4f6c77", 0.50)),
                        new Stop(0.45, Color.web("#261f2d", 0.60)),
                        new Stop(0.72, Color.web("#0f141b", 0.92)),
                        new Stop(1.0, Color.web("#040608", 0.98))));
                gc.fillOval(-r * 0.92, -r * 0.66, r * 1.84, r * 1.32);
                gc.setFill(Color.web("#9ad0ff", 0.12));
                gc.fillOval(-r * 0.48, -r * 0.26, r * 0.66, r * 0.22);
                gc.fillOval(r * 0.08, -r * 0.02, r * 0.48, r * 0.14);
                gc.restore();
            }
        }
    }

    private double getNearestTrackAngle(double x, double y) {
        List<double[]> pts = GameManager.getTrackCenterline();
        int n = pts.size();
        int bestIdx = 0;
        double bestDist = Double.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            double[] p = pts.get(i);
            double d = Math.hypot(p[0] - x, p[1] - y);
            if (d < bestDist) {
                bestDist = d;
                bestIdx = i;
            }
        }

        double[] prev = pts.get((bestIdx - 1 + n) % n);
        double[] next = pts.get((bestIdx + 1) % n);
        return Math.toDegrees(Math.atan2(next[1] - prev[1], next[0] - prev[0]));
    }

    private void drawVehicles() {
        Player p1 = gameManager.getPlayerOne();
        Player p2 = gameManager.getPlayerTwo();

        if (p1 != null && p1.getVehicle() != null) {
            double steer1 = 0.0;
            if (activeKeys.contains(KeyCode.A)) {
                steer1 -= 24.0;
            }
            if (activeKeys.contains(KeyCode.D)) {
                steer1 += 24.0;
            }
            boolean braking1 = gameManager.isRaceStarted() && !gameManager.isRaceFinished() && activeKeys.contains(KeyCode.S);
            drawVehicle(p1.getVehicle(), Color.web("#0d47a1"), Color.web("#3b82f6"), "P1", steer1, braking1);
        }
        if (p2 != null && p2.getVehicle() != null) {
            double steer2 = 0.0;
            if (activeKeys.contains(KeyCode.LEFT)) {
                steer2 -= 24.0;
            }
            if (activeKeys.contains(KeyCode.RIGHT)) {
                steer2 += 24.0;
            }
            boolean braking2 = gameManager.isRaceStarted() && !gameManager.isRaceFinished() && activeKeys.contains(KeyCode.DOWN);
            drawVehicle(p2.getVehicle(), Color.web("#ff1744"), Color.web("#ff8a80"), "P2", steer2, braking2);
        }
    }

    private void drawVehicle(Vehicle v, Color bodyColor, Color lightColor, String tag, double steerAngle, boolean isBraking) {
        double x = v.getX();
        double y = v.getY();

        double renderAngle = v.getAngle();
        if (!v.hasControl()) {
            renderAngle += Math.sin(gameManager.getElapsedTime() * 20.0) * 42.0;
        }

        gc.save();
        gc.translate(x, y);
        gc.rotate(renderAngle);

        RadialGradient underglow = new RadialGradient(
                0, 0, 0, 0, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.10)),
                new Stop(0.65, bodyColor.deriveColor(0, 1, 1, 0.06)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(underglow);
        gc.fillOval(-34, -22, 68, 44);

        LinearGradient beam = new LinearGradient(
                18, 0, 86, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(219, 233, 250, .34)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(beam);
        gc.fillPolygon(
                new double[]{18, 86, 86, 18},
                new double[]{-8, -24, 24, 8},
                4
        );

        if (v.isBoosted()) {
            double flicker = Math.sin(gameManager.getElapsedTime() * 58.0) * 4.5 + random.nextDouble() * 3.0;
            double rearX = (v instanceof Truck) ? -28.0 : (v instanceof Bike) ? -19.0 : -24.0;

            gc.setFill(new RadialGradient(0,0,rearX-11,0,28,false,CycleMethod.NO_CYCLE,new Stop(0,Color.rgb(91,174,255,.64)),new Stop(1,Color.TRANSPARENT)));
            gc.fillOval(rearX-39,-28,56,56);
            gc.setStroke(lightColor.deriveColor(0, 1, 1, 0.85));
            gc.setLineWidth(2.0);
            gc.strokeLine(-10, -16, rearX - 14, -16);
            gc.strokeLine(-10, 16, rearX - 14, 16);

            gc.setFill(Color.web("#1d4ed8", 0.85));
            gc.fillPolygon(
                    new double[]{rearX, rearX - 24 - flicker, rearX},
                    new double[]{-7.5, 0, 7.5},
                    3
            );
            gc.setFill(Color.web("#60a5fa"));
            gc.fillPolygon(
                    new double[]{rearX, rearX - 17 - flicker * 0.7, rearX},
                    new double[]{-4.8, 0, 4.8},
                    3
            );
            gc.setFill(Color.WHITE);
            gc.fillPolygon(
                    new double[]{rearX, rearX - 10 - flicker * 0.4, rearX},
                    new double[]{-2.4, 0, 2.4},
                    3
            );
        }

        if (v instanceof Bike) {
            drawSuperBike(bodyColor, steerAngle, isBraking, v);
        } else if (v instanceof Truck) {
            drawRacingTruck(bodyColor, steerAngle, isBraking, v);
        } else {
            drawSportsCar(bodyColor, steerAngle, isBraking, v);
        }

        if (!v.hasControl()) {
            gc.setStroke(Color.web("#ff5252"));
            gc.setLineWidth(2.5);
            gc.setLineDashes(6, 6);
            gc.strokeOval(-25, -25, 50, 50);
            gc.setLineDashes(0);
        }

        gc.restore();

        gc.setFill(Color.rgb(8, 13, 19, .86));
        gc.fillRoundRect(x-13,y-34,26,15,5,5);
        gc.setFill(lightColor.brighter());
        gc.setFont(Font.font("System", FontWeight.BOLD, 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(tag, x, y - 23);
    }

    private void drawSteeredWheel(double cx, double cy, double w, double h, double angleDeg, Color rimColor) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angleDeg);
        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-w / 2.0, -h / 2.0, w, h, 2, 2);
        gc.setStroke(rimColor);
        gc.setLineWidth(1.0);
        gc.strokeLine(-w * 0.3, 0, w * 0.3, 0);
        gc.restore();
    }

    private void drawSportsCar(Color bodyColor, double steerAngle, boolean isBraking, Vehicle v) {
        RacingArt.vehicle(gc, "car", bodyColor, isBraking, v);
        if (Math.abs(steerAngle) > 1) {
            drawSteeredWheel(15, -10.8, 8, 3.4, steerAngle, Color.web("#66717b"));
            drawSteeredWheel(15, 10.8, 8, 3.4, steerAngle, Color.web("#66717b"));
        }
    }

    private void drawRacingTruck(Color bodyColor, double steerAngle, boolean isBraking, Vehicle v) {
        RacingArt.vehicle(gc, "truck", bodyColor, isBraking, v);
        if (Math.abs(steerAngle) > 1) {
            drawSteeredWheel(19, -13.6, 9, 4, steerAngle, Color.web("#66717b"));
            drawSteeredWheel(19, 13.6, 9, 4, steerAngle, Color.web("#66717b"));
        }
    }

    private void drawSuperBike(Color bodyColor, double steerAngle, boolean isBraking, Vehicle v) {
        RacingArt.vehicle(gc, "bike", bodyColor, isBraking, v);
        if (Math.abs(steerAngle) > 1) drawSteeredWheel(19, 0, 7, 3.5, steerAngle*.75, Color.web("#66717b"));
    }

    private void drawCountdownOverlay() {
        int remaining=(int)Math.ceil(gameManager.getCountdownRemaining());
        boolean go=gameManager.isRaceStarted() && goDisplayTimer>0;
        if (!go && (gameManager.isRaceStarted() || remaining<=0)) return;
        gc.save();
        if(go) gc.setGlobalAlpha(Math.min(1,goDisplayTimer/.25));
        double x=WIDTH/2-150,y=HEIGHT/2-68;
        gc.setFill(Color.rgb(9,15,22,.96)); gc.fillRoundRect(x,y,300,136,16,16);
        gc.setStroke(Color.web("#566474")); gc.setLineWidth(1.5); gc.strokeRoundRect(x,y,300,136,16,16);
        gc.setTextAlign(TextAlignment.CENTER); gc.setFont(Font.font("System",FontWeight.BOLD,12));
        gc.setFill(Color.web("#aab7c6")); gc.fillText(go?"TRACK CLEAR":"STARTING GRID",WIDTH/2,y+22);
        int active=go?5:Math.max(0,Math.min(5, (4-remaining)*2-1));
        for(int i=0;i<5;i++) {
            double cx=x+44+i*53,cy=y+49;
            Color c=go?Color.web("#52ff99"):i<active?Color.web("#ff3c46"):Color.web("#342b32");
            gc.setFill(Color.web("#070a0e"));gc.fillOval(cx-17,cy-17,34,34);
            if(go||i<active){gc.setFill(new RadialGradient(0,0,cx,cy,25,false,CycleMethod.NO_CYCLE,new Stop(0,c.deriveColor(0,1,1,.48)),new Stop(1,Color.TRANSPARENT)));gc.fillOval(cx-25,cy-25,50,50);}
            gc.setFill(c);gc.fillOval(cx-12,cy-12,24,24);
        }
        gc.setFont(Font.font("System",FontWeight.BOLD,42)); gc.setFill(go?Color.web("#71ffae"):Color.WHITE);
        gc.fillText(go?"GO!":String.valueOf(remaining),WIDTH/2,y+112); gc.restore();
    }

    private void handleRestart() {
        activeKeys.clear();
        confetti.clear();
        fireworks.clear();
        collisionSparks.clear();
        skidMarks.clear();
        winnerDisplayed = false;
        lastCountdownStep = -1;
        goDisplayTimer = 0.0;
        screenShakeTimer = 0.0;
        winnerScreen.getNode().setVisible(false);
        gameManager.restartRace();
        soundEngine.ambience.reset(gameManager.getPlayerOne().getVehicle(),
                gameManager.getPlayerTwo().getVehicle());
        hud.update(gameManager);
        lastFrameTime = 0L;
        render();
    }

    private void handleBackToMenu() {
        stop();
        activeKeys.clear();
        confetti.clear();
        fireworks.clear();
        collisionSparks.clear();
        skidMarks.clear();
        if (app != null) {
            app.showMenu();
        }
    }

    public Scene getScene() {
        return scene;
    }

    private static class SoundEngine {
        private final RacingAmbience ambience = new RacingAmbience();
        private final List<ActiveSound> activeSounds = new CopyOnWriteArrayList<>();
        private volatile boolean running = false;
        private Thread mixerThread;

        void start() {
            if (running) {
                return;
            }
            running = true;
            mixerThread = new Thread(this::mixLoop, "RaceSoundMixer");
            mixerThread.setDaemon(true);
            mixerThread.start();
        }

        void play(short[] samples) {
            if (samples != null && running) {
                activeSounds.add(new ActiveSound(samples));
            }
        }

        void shutdown() {
            running = false;
            activeSounds.clear();
        }

        private void mixLoop() {
            int chunkSamples = 512;
            byte[] outBytes = new byte[chunkSamples * 2];

            try (SourceDataLine line = AudioSystem.getSourceDataLine(AUDIO_FORMAT)) {
                line.open(AUDIO_FORMAT, 2048);
                line.start();

                while (running) {
                    RacingAmbience.State audioState = ambience.snapshot();
                    for (int i = 0; i < chunkSamples; i++) {
                        int mixed = ambience.nextSample(audioState);
                        for (ActiveSound s : activeSounds) {
                            if (s.index < s.samples.length) {
                                mixed += s.samples[s.index++];
                            }
                        }
                        if (mixed > 32767) {
                            mixed = 32767;
                        } else if (mixed < -32768) {
                            mixed = -32768;
                        }
                        outBytes[2 * i] = (byte) (mixed & 0xFF);
                        outBytes[2 * i + 1] = (byte) ((mixed >> 8) & 0xFF);
                    }

                    activeSounds.removeIf(s -> s.index >= s.samples.length);
                    line.write(outBytes, 0, outBytes.length);
                }
                line.stop();
            } catch (Exception ignored) {
            }
        }

        private static class ActiveSound {
            final short[] samples;
            int index = 0;

            ActiveSound(short[] samples) {
                this.samples = samples;
            }
        }
    }

    private static class SkidMark {
        double x;
        double y;
        double age;
        double maxAge;

        double angle;
        SkidMark(double x, double y, double angle) {
            this.angle = angle;
            this.x = x;
            this.y = y;
            this.age = 0.0;
            this.maxAge = 3.2;
        }
    }

    private static class ConfettiParticle {
        double x;
        double y;
        double vx;
        double vy;
        double rotation;
        double vRot;
        Color color;

        ConfettiParticle(double x, double y, double vx, double vy, double rotation, double vRot, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.rotation = rotation;
            this.vRot = vRot;
            this.color = color;
        }
    }

    private static class Spark {
        double x;
        double y;
        double vx;
        double vy;
        Color color;
        double age;
        double maxAge;

        Spark(double x, double y, double vx, double vy, Color color) {
            this(x, y, vx, vy, color, 1.0);
        }

        Spark(double x, double y, double vx, double vy, Color color, double maxAge) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.age = 0.0;
            this.maxAge = maxAge;
        }
    }

    private static class Firework {
        List<Spark> sparks;
        double age;
        double maxAge;

        Firework(List<Spark> sparks, double maxAge) {
            this.sparks = sparks;
            this.age = 0.0;
            this.maxAge = maxAge;
        }
    }
}