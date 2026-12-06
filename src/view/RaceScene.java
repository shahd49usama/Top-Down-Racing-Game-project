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
            if (!v.hasControl()) {
                double rad = Math.toRadians(v.getAngle());
                double perpX = -Math.sin(rad) * 7.0;
                double perpY = Math.cos(rad) * 7.0;
                skidMarks.add(new SkidMark(v.getX() + perpX, v.getY() + perpY));
                skidMarks.add(new SkidMark(v.getX() - perpX, v.getY() - perpY));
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
            gc.fillOval(sm.x - 3.0, sm.y - 3.0, 6.0, 6.0);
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
        drawSkidMarks();
        drawTrackObjects();
        drawVehicles();
        drawCollisionSparks();
        gc.restore();

        drawVictoryCelebration();
        drawCountdownOverlay();
    }

    private void drawEnvironment(GraphicsContext targetGc) {
        RadialGradient grassGrad = new RadialGradient(
                0, 0, 640, 360, 760, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#274d2c")),
                new Stop(0.65, Color.web("#1c3a22")),
                new Stop(1.0, Color.web("#0f2114"))
        );
        targetGc.setFill(grassGrad);
        targetGc.fillRect(0, 0, WIDTH, HEIGHT);

        targetGc.setFill(Color.web("#2b323d"));
        targetGc.fillRect(585, 0, 110, 105);
        targetGc.fillRect(555, 682, 170, 38);

        drawGrandstands(targetGc);

        targetGc.setFill(Color.web("#152c19"));
        targetGc.fillRect(0, 694, 555, 26);
        targetGc.fillRect(725, 694, 555, 26);

        drawCenterTriangleHedge(targetGc);

        drawNightTree(targetGc, 48, 72, 26);
        drawNightTree(targetGc, 98, 44, 22);
        drawNightTree(targetGc, 24, 210, 22);
        drawNightTree(targetGc, 24, 520, 22);
        drawNightTree(targetGc, 42, 665, 25);
        drawNightTree(targetGc, 1254, 210, 22);
        drawNightTree(targetGc, 1254, 520, 22);
        drawNightTree(targetGc, 1235, 665, 25);
        drawNightTree(targetGc, 545, 58, 17);
        drawNightTree(targetGc, 735, 58, 17);
        drawNightTree(targetGc, 520, 700, 16);
        drawNightTree(targetGc, 760, 700, 16);
    }

    private void drawGrandstands(GraphicsContext targetGc) {
        targetGc.save();
        targetGc.translate(1175, 72);
        targetGc.rotate(26);

        targetGc.setFill(Color.web("#3b424e"));
        targetGc.fillRoundRect(-105, -42, 210, 84, 8, 8);
        targetGc.setStroke(Color.web("#667080"));
        targetGc.setLineWidth(2.0);
        targetGc.strokeRoundRect(-105, -42, 210, 84, 8, 8);

        for (int row = -26; row <= 26; row += 17) {
            targetGc.setStroke(Color.web("#1f242b"));
            targetGc.setLineWidth(4.0);
            targetGc.strokeLine(-96, row, 96, row);
        }

        targetGc.setStroke(Color.web("#525b68"));
        targetGc.setLineWidth(3.0);
        targetGc.strokeLine(0, -42, 0, 42);
        targetGc.restore();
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

    private void drawNightTree(GraphicsContext targetGc, double cx, double cy, double r) {
        targetGc.setFill(Color.web("#0b180e"));
        targetGc.fillOval(cx - r, cy - r, r * 2, r * 2);
        targetGc.setFill(Color.web("#1a3820"));
        targetGc.fillOval(cx - r * 0.82, cy - r * 0.85, r * 1.55, r * 1.55);
    }

    private void drawCircuit(GraphicsContext targetGc) {
        List<double[]> pts = GameManager.getTrackCenterline();
        if (pts.isEmpty()) {
            return;
        }

        targetGc.setLineCap(StrokeLineCap.ROUND);
        targetGc.setLineJoin(StrokeLineJoin.ROUND);

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#12161f"));
        targetGc.setLineWidth(ROAD_WIDTH + 20.0);
        targetGc.stroke();

        drawTireBarrierArc(targetGc, pts);

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#232834"));
        targetGc.setLineWidth(ROAD_WIDTH);
        targetGc.stroke();

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#d32f2f"));
        targetGc.setLineWidth(ROAD_WIDTH - 12.0);
        targetGc.stroke();

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#232834"));
        targetGc.setLineWidth(ROAD_WIDTH - 18.0);
        targetGc.stroke();

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#1e3a8a"));
        targetGc.setLineWidth(2.0);
        targetGc.stroke();

        drawNeonSideWalls(targetGc, pts);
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

    private void drawNeonSideWalls(GraphicsContext targetGc, List<double[]> pts) {
        int n = pts.size();
        double wallOffset = GameManager.ROAD_HALF_WIDTH + 4.0;

        for (int side = -1; side <= 1; side += 2) {
            for (int pass = 0; pass < 2; pass++) {
                targetGc.setLineWidth(pass == 0 ? 10.0 : 3.5);

                for (int i = 0; i < n; i++) {
                    double[] p1 = pts.get(i);
                    double[] w1 = offsetPoint(pts, i, side * wallOffset);
                    double[] w2 = offsetPoint(pts, (i + 1) % n, side * wallOffset);

                    boolean leftHalf = p1[0] < 640.0;
                    if (pass == 0) {
                        targetGc.setStroke(leftHalf
                                ? Color.web("#0d47a1", 0.55)
                                : Color.web("#ff1744", 0.32));
                    } else {
                        targetGc.setStroke(leftHalf
                                ? Color.web("#1d4ed8")
                                : Color.web("#ff5252"));
                    }
                    targetGc.strokeLine(w1[0], w1[1], w2[0], w2[1]);
                }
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

    private void drawStreetLamp(GraphicsContext targetGc, double x, double y) {
        boolean leftSide = x < 640.0;
        Color coreColor = leftSide ? Color.web("#1565c0", 0.65) : Color.web("#ff1744", 0.50);
        Color midColor = leftSide ? Color.web("#0d47a1", 0.28) : Color.web("#ff5252", 0.18);
        Color bulbColor = leftSide ? Color.web("#93c5fd") : Color.web("#ffebee");

        RadialGradient light = new RadialGradient(
                0, 0, x, y, 36, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, coreColor),
                new Stop(0.5, midColor),
                new Stop(1.0, Color.TRANSPARENT)
        );
        targetGc.setFill(light);
        targetGc.fillOval(x - 36, y - 36, 72, 72);

        targetGc.setFill(bulbColor);
        targetGc.fillOval(x - 4, y - 4, 8, 8);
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

        targetGc.setFill(Color.web("#0d47a1", 0.35));
        targetGc.fillRect(gx - 22, topY - 12, 44, (botY - topY) + 24);

        targetGc.setFill(Color.web("#455a64"));
        targetGc.fillRect(gx - 10, topY - 18, 20, (botY - topY) + 36);
        targetGc.setStroke(Color.web("#90a4ae"));
        targetGc.setLineWidth(2.0);
        targetGc.strokeRect(gx - 10, topY - 18, 20, (botY - topY) + 36);

        for (double ly = topY - 8; ly <= botY + 8; ly += 16) {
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

                gc.setFill(Color.web("#0d47a1", 0.45));
                gc.fillRoundRect(-r - 6, -r * 0.85 - 4, (r + 6) * 2, (r * 0.85 + 4) * 2, 12, 12);

                gc.setStroke(Color.web("#1d4ed8"));
                gc.setLineWidth(3.0);
                gc.strokeRoundRect(-r, -r * 0.78, r * 2, r * 1.56, 8, 8);

                gc.setStroke(Color.web("#60a5fa"));
                gc.setLineWidth(3.0);
                gc.strokePolyline(
                        new double[]{-8, 1, -8},
                        new double[]{-7, 0, 7},
                        3
                );
                gc.strokePolyline(
                        new double[]{2, 11, 2},
                        new double[]{-7, 0, 7},
                        3
                );

                gc.restore();
            } else if (obj instanceof Obstacle) {
                gc.save();
                gc.translate(x, y);
                gc.rotate(angle + 90.0);

                double halfW = r + 7.0;
                gc.setFill(Color.web("#ff1744", 0.35));
                gc.fillRoundRect(-halfW - 3.0, -8.0, (halfW + 3.0) * 2.0, 16.0, 8.0, 8.0);

                gc.setFill(Color.web("#ff5252"));
                gc.fillRoundRect(-halfW, -5.0, halfW * 2.0, 10.0, 4.0, 4.0);

                gc.setFill(Color.web("#1c242e"));
                for (double sx = -halfW + 6.0; sx <= halfW - 10.0; sx += 11.0) {
                    gc.fillRect(sx, -5.0, 5.0, 10.0);
                }
                gc.restore();
            } else if (obj instanceof OilSpill) {
                gc.setFill(Color.web("#090b10"));
                gc.fillOval(x - r, y - r * 0.85, r * 2, r * 1.7);
                gc.fillOval(x - r * 0.6, y - r, r * 1.4, r * 1.5);
                gc.setStroke(Color.web("#1e3a8a", 0.85));
                gc.setLineWidth(2.0);
                gc.strokeOval(x - r * 0.85, y - r * 0.7, r * 1.7, r * 1.4);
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
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.42)),
                new Stop(0.65, bodyColor.deriveColor(0, 1, 1, 0.22)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(underglow);
        gc.fillOval(-34, -22, 68, 44);

        LinearGradient beam = new LinearGradient(
                18, 0, 86, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.62)),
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
            drawSuperBike(bodyColor, steerAngle, isBraking);
        } else if (v instanceof Truck) {
            drawRacingTruck(bodyColor, steerAngle, isBraking);
        } else {
            drawSportsCar(bodyColor, steerAngle, isBraking);
        }

        if (!v.hasControl()) {
            gc.setStroke(Color.web("#ff5252"));
            gc.setLineWidth(2.5);
            gc.setLineDashes(6, 6);
            gc.strokeOval(-25, -25, 50, 50);
            gc.setLineDashes(0);
        }

        gc.restore();

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(tag, x, y - 22);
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

    private void drawSportsCar(Color bodyColor, double steerAngle, boolean isBraking) {
        gc.setFill(Color.web("#000000", 0.52));
        gc.fillRoundRect(-23, -10.5, 46, 23, 10, 10);

        gc.setStroke(Color.web("#455a64"));
        gc.setLineWidth(1.6);
        gc.strokeLine(-12, -5.5, -12, -11.5);
        gc.strokeLine(-12, 5.5, -12, 11.5);
        gc.strokeLine(9, -4.0, 11, -11.0);
        gc.strokeLine(9, 4.0, 11, 11.0);
        gc.strokeLine(12, -3.5, 11, -11.0);
        gc.strokeLine(12, 3.5, 11, 11.0);

        drawSteeredWheel(-12.8, -12.0, 9.5, 4.4, 0.0, bodyColor.brighter());
        drawSteeredWheel(-12.8, 12.0, 9.5, 4.4, 0.0, bodyColor.brighter());
        drawSteeredWheel(11.1, -11.6, 8.2, 4.0, steerAngle, bodyColor.brighter());
        drawSteeredWheel(11.1, 11.6, 8.2, 4.0, steerAngle, bodyColor.brighter());

        gc.setFill(Color.web("#1c242e"));
        gc.fillPolygon(
                new double[]{17.0, 23.5, 23.5, 17.0},
                new double[]{-13.0, -9.5, 9.5, 13.0},
                4
        );
        gc.setFill(bodyColor.brighter());
        gc.fillPolygon(
                new double[]{18.5, 22.8, 22.8, 18.5},
                new double[]{-12.2, -9.2, 9.2, 12.2},
                4
        );
        gc.setFill(Color.WHITE);
        gc.fillRect(16.8, -13.6, 7.0, 1.4);
        gc.fillRect(16.8, 12.2, 7.0, 1.4);

        LinearGradient bodyGrad = new LinearGradient(
                0, -10, 0, 10, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.45, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(bodyGrad);
        gc.fillPolygon(
                new double[]{-18.5, -7.0, 3.0, 6.0, 6.0, 3.0, -7.0, -18.5},
                new double[]{-3.2, -9.8, -9.2, -5.2, 5.2, 9.2, 9.8, 3.2},
                8
        );
        gc.fillPolygon(
                new double[]{3.0, 21.5, 21.5, 3.0},
                new double[]{-5.2, -2.0, 2.0, 5.2},
                4
        );

        gc.setStroke(Color.web("#0a0e17", 0.55));
        gc.setLineWidth(0.9);
        gc.strokeLine(-6.5, -9.4, -6.5, 9.4);
        gc.strokeLine(3.2, -5.0, 3.2, 5.0);

        gc.setFill(Color.web("#0b0f17"));
        gc.fillOval(2.2, -8.8, 2.8, 3.4);
        gc.fillOval(2.2, 5.4, 2.8, 3.4);

        gc.setFill(Color.web("#ffffff", 0.92));
        gc.fillPolygon(
                new double[]{-16.0, 20.5, 20.5, -16.0},
                new double[]{-1.1, -0.7, 0.7, 1.1},
                4
        );
        gc.fillRect(-5.0, -8.2, 6.5, 1.3);
        gc.fillRect(-5.0, 6.9, 6.5, 1.3);

        gc.setFill(Color.web("#0d1117"));
        gc.fillOval(-5.5, -3.8, 9.5, 7.6);

        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(1.6);
        gc.strokeArc(-3.5, -3.5, 8.0, 7.0, -75, 150, ArcType.OPEN);
        gc.strokeLine(1.0, 0.0, 4.5, 0.0);

        gc.setFill(Color.WHITE);
        gc.fillOval(-3.8, -2.8, 5.6, 5.6);
        gc.setFill(bodyColor);
        gc.fillRect(-3.2, -0.8, 4.4, 1.6);
        gc.setFill(Color.web("#0d1b2a"));
        gc.fillArc(-1.2, -2.4, 3.6, 4.8, -60, 120, ArcType.CHORD);
        gc.setFill(Color.web("#ffffff", 0.65));
        gc.fillOval(-0.2, -1.5, 1.5, 1.0);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-8.5, -2.2, 3.5, 4.4, 2, 2);
        gc.setFill(Color.web("#11161d"));
        gc.fillRect(-6.0, -1.5, 1.5, 3.0);

        gc.setFill(Color.web("#1c242e"));
        gc.fillRoundRect(-24.2, -11.2, 4.8, 22.4, 2, 2);
        gc.setFill(bodyColor.brighter());
        gc.fillRect(-23.2, -10.5, 2.2, 21.0);
        gc.setFill(Color.WHITE);
        gc.fillRect(-24.6, -11.6, 5.6, 1.3);
        gc.fillRect(-24.6, 10.3, 5.6, 1.3);

        if (isBraking) {
            gc.setFill(Color.web("#ff1744", 0.45));
            gc.fillOval(-31.0, -5.0, 10.0, 10.0);
            gc.setFill(Color.web("#ff5252"));
            gc.fillRect(-25.4, -2.4, 2.4, 4.8);
        } else {
            gc.setFill(Color.web("#ff1744"));
            gc.fillRect(-24.8, -1.6, 1.8, 3.2);
        }
    }

    private void drawRacingTruck(Color bodyColor, double steerAngle, boolean isBraking) {
        gc.setFill(Color.web("#000000", 0.52));
        gc.fillRoundRect(-28.5, -10.0, 54.0, 23.5, 7, 7);

        drawSteeredWheel(-22.4, -12.0, 6.2, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(-22.4, 12.0, 6.2, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(-14.9, -12.0, 6.2, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(-14.9, 12.0, 6.2, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(-1.2, -12.0, 6.5, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(-1.2, 12.0, 6.5, 3.6, 0.0, Color.web("#90a4ae"));
        drawSteeredWheel(16.0, -12.0, 7.0, 3.6, steerAngle, Color.web("#cfd8dc"));
        drawSteeredWheel(16.0, 12.0, 7.0, 3.6, steerAngle, Color.web("#cfd8dc"));

        gc.setFill(Color.web("#1c242e"));
        gc.fillRect(-6.5, -8.5, 6.0, 17.0);
        gc.setStroke(Color.web("#78909c"));
        gc.setLineWidth(1.2);
        gc.strokeLine(-5.5, -4.0, -1.0, -2.5);
        gc.strokeLine(-5.5, 4.0, -1.0, 2.5);

        LinearGradient trailerGrad = new LinearGradient(
                0, -11, 0, 11, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#ffffff")),
                new Stop(0.5, Color.web("#cfd8dc")),
                new Stop(1.0, Color.web("#78909c"))
        );
        gc.setFill(trailerGrad);
        gc.fillRoundRect(-28.0, -11.0, 23.0, 22.0, 3, 3);

        gc.setStroke(Color.web("#546e7a", 0.65));
        gc.setLineWidth(1.0);
        for (double rx = -25.0; rx <= -7.0; rx += 3.6) {
            gc.strokeLine(rx, -10.5, rx, 10.5);
        }

        gc.setFill(bodyColor);
        gc.fillRect(-27.5, -9.2, 22.0, 2.4);
        gc.fillRect(-27.5, 6.8, 22.0, 2.4);

        gc.setFill(Color.web("#455a64"));
        gc.fillRect(-28.4, -10.8, 1.4, 21.6);

        if (isBraking) {
            gc.setFill(Color.web("#ff1744", 0.45));
            gc.fillOval(-33.5, -11.5, 9.0, 7.5);
            gc.fillOval(-33.5, 4.0, 9.0, 7.5);
            gc.setFill(Color.web("#ff5252"));
            gc.fillRect(-29.2, -9.8, 2.0, 4.2);
            gc.fillRect(-29.2, 5.6, 2.0, 4.2);
        } else {
            gc.setFill(Color.web("#ff1744"));
            gc.fillRect(-28.8, -9.5, 1.6, 3.5);
            gc.fillRect(-28.8, 6.0, 1.6, 3.5);
        }

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillOval(-2.2, -12.6, 3.2, 3.2);
        gc.fillOval(-2.2, 9.4, 3.2, 3.2);
        gc.setFill(Color.web("#263238"));
        gc.fillOval(-1.4, -11.8, 1.6, 1.6);
        gc.fillOval(-1.4, 10.2, 1.6, 1.6);

        LinearGradient cabGrad = new LinearGradient(
                0, -11.2, 0, 11.2, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(cabGrad);
        gc.fillRoundRect(-1.5, -11.2, 23.5, 22.4, 6, 6);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(0.0, -9.6, 9.0, 19.2, 4, 4);
        gc.setFill(Color.web("#ffffff", 0.85));
        gc.fillRect(10.0, -2.6, 11.5, 1.6);
        gc.fillRect(10.0, 1.0, 11.5, 1.6);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillPolygon(
                new double[]{9.5, 14.5, 14.5, 9.5},
                new double[]{-9.2, -8.2, 8.2, 9.2},
                4
        );
        gc.setFill(Color.web("#ffffff", 0.35));
        gc.fillPolygon(
                new double[]{10.5, 13.5, 13.5, 10.5},
                new double[]{-7.5, -6.8, -1.5, -2.0},
                4
        );

        gc.setFill(Color.web("#60a5fa"));
        for (double ly = -7.0; ly <= 7.0; ly += 3.5) {
            gc.fillOval(8.0, ly - 0.9, 1.8, 1.8);
        }

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(11.5, -14.2, 3.4, 2.6, 1.5, 1.5);
        gc.fillRoundRect(11.5, 11.6, 3.4, 2.6, 1.5, 1.5);

        gc.setFill(Color.web("#eceff1"));
        gc.fillRoundRect(20.5, -10.2, 3.0, 20.4, 2, 2);
        gc.setFill(Color.web("#37474f"));
        gc.fillRect(21.2, -5.5, 1.8, 11.0);

        gc.setFill(Color.WHITE);
        gc.fillOval(20.8, -9.2, 3.2, 3.0);
        gc.fillOval(20.8, 6.2, 3.2, 3.0);
    }

    private void drawSuperBike(Color bodyColor, double steerAngle, boolean isBraking) {
        gc.setFill(Color.web("#000000", 0.48));
        gc.fillOval(-19.5, -6.0, 39.0, 15.0);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19.0, -4.6, 11.0, 9.2, 4, 4);

        gc.save();
        gc.translate(13.0, 0.0);
        gc.rotate(steerAngle * 0.75);
        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-4.0, -4.0, 11.0, 8.0, 4, 4);
        gc.setStroke(Color.web("#ffd54f"));
        gc.setLineWidth(2.0);
        gc.strokeLine(-3.5, -3.8, 2.5, 0.0);
        gc.strokeLine(-3.5, 3.8, 2.5, 0.0);
        gc.restore();

        gc.setStroke(Color.web("#78909c"));
        gc.setLineWidth(2.0);
        gc.strokeLine(-14.0, -4.8, -6.0, -3.5);
        gc.strokeLine(-14.0, 4.8, -6.0, 3.5);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillPolygon(
                new double[]{-8.0, -16.5, -15.5, -7.0},
                new double[]{4.5, 7.2, 9.0, 6.2},
                4
        );
        gc.setFill(Color.web("#2563eb"));
        gc.fillOval(-17.0, 7.0, 2.2, 2.2);

        gc.save();
        gc.translate(7.5, 0.0);
        gc.rotate(steerAngle * 0.45);
        gc.setStroke(Color.web("#cfd8dc"));
        gc.setLineWidth(2.2);
        gc.strokeLine(-0.7, -9.8, 1.0, -5.0);
        gc.strokeLine(-0.7, 9.8, 1.0, 5.0);
        gc.restore();

        gc.setFill(bodyColor.darker());
        gc.fillPolygon(
                new double[]{-18.0, -7.5, -7.5, -18.0},
                new double[]{-2.2, -5.2, 5.2, 2.2},
                4
        );

        LinearGradient fairingGrad = new LinearGradient(
                0, -7, 0, 7, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(fairingGrad);
        gc.fillRoundRect(-8.0, -6.4, 19.0, 12.8, 8, 8);
        gc.fillPolygon(
                new double[]{6.0, 17.5, 6.0},
                new double[]{-6.8, 0.0, 6.8},
                3
        );

        gc.setFill(Color.web("#1c242e"));
        gc.fillPolygon(
                new double[]{9.0, 12.5, 11.0},
                new double[]{-6.2, -8.5, -5.5},
                3
        );
        gc.fillPolygon(
                new double[]{9.0, 12.5, 11.0},
                new double[]{6.2, 8.5, 5.5},
                3
        );

        gc.setFill(Color.web("#93c5fd", 0.78));
        gc.fillPolygon(
                new double[]{8.5, 14.5, 8.5},
                new double[]{-3.8, 0.0, 3.8},
                3
        );

        gc.setFill(Color.web("#1e2530"));
        gc.fillRoundRect(-8.5, -5.8, 11.5, 11.6, 6, 6);
        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(-7.5, -2.5, 7.0, 5.0, 3, 3);

        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(2.6);
        gc.strokeLine(0.0, -5.2, 6.8, -8.5);
        gc.strokeLine(0.0, 5.2, 6.8, 8.5);
        gc.setFill(Color.WHITE);
        gc.fillOval(5.6, -9.6, 2.6, 2.6);
        gc.fillOval(5.6, 7.0, 2.6, 2.6);

        gc.setFill(Color.WHITE);
        gc.fillOval(-4.0, -6.8, 3.2, 2.2);
        gc.fillOval(-4.0, 4.6, 3.2, 2.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(0.2, -4.6, 9.2, 9.2);
        gc.setFill(bodyColor);
        gc.fillRect(0.8, -1.1, 7.5, 2.2);
        gc.setFill(Color.web("#0d1b2a"));
        gc.fillArc(3.2, -3.8, 6.2, 7.6, -58, 116, ArcType.CHORD);
        gc.setFill(Color.web("#ffffff", 0.65));
        gc.fillOval(5.0, -2.2, 2.0, 1.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(15.5, -1.5, 2.8, 3.0);

        if (isBraking) {
            gc.setFill(Color.web("#ff1744", 0.48));
            gc.fillOval(-24.0, -4.5, 9.0, 9.0);
            gc.setFill(Color.web("#ff5252"));
            gc.fillRect(-19.2, -2.2, 2.4, 4.4);
        } else {
            gc.setFill(Color.web("#ff1744"));
            gc.fillRect(-18.5, -1.6, 1.8, 3.2);
        }
    }

    private void drawCountdownOverlay() {
        if (!gameManager.isRaceStarted()) {
            int remaining = (int) Math.ceil(gameManager.getCountdownRemaining());
            if (remaining > 0) {
                String text = String.valueOf(remaining);

                gc.setFill(Color.web("#000000", 0.65));
                gc.fillRoundRect(WIDTH / 2.0 - 70, HEIGHT / 2.0 - 55, 140, 100, 20, 20);
                gc.setStroke(Color.web("#0d47a1"));
                gc.setLineWidth(2.0);
                gc.strokeRoundRect(WIDTH / 2.0 - 70, HEIGHT / 2.0 - 55, 140, 100, 20, 20);

                gc.setFill(Color.web("#1565c0"));
                gc.setStroke(Color.web("#60a5fa"));
                gc.setLineWidth(1.5);
                gc.setFont(Font.font("System", FontWeight.BOLD, 64));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.fillText(text, WIDTH / 2.0, HEIGHT / 2.0 + 18);
                gc.strokeText(text, WIDTH / 2.0, HEIGHT / 2.0 + 18);
            }
        } else if (goDisplayTimer > 0.0) {
            double alpha = Math.min(1.0, goDisplayTimer / 0.25);
            gc.save();
            gc.setGlobalAlpha(alpha);

            gc.setFill(Color.web("#000000", 0.70));
            gc.fillRoundRect(WIDTH / 2.0 - 95, HEIGHT / 2.0 - 55, 190, 100, 20, 20);
            gc.setStroke(Color.web("#ff1744"));
            gc.setLineWidth(2.5);
            gc.strokeRoundRect(WIDTH / 2.0 - 95, HEIGHT / 2.0 - 55, 190, 100, 20, 20);

            gc.setFill(Color.web("#ff1744"));
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5);
            gc.setFont(Font.font("System", FontWeight.BOLD, 64));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("GO!", WIDTH / 2.0, HEIGHT / 2.0 + 18);
            gc.strokeText("GO!", WIDTH / 2.0, HEIGHT / 2.0 + 18);

            gc.restore();
        }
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
                    for (int i = 0; i < chunkSamples; i++) {
                        int mixed = 0;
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

        SkidMark(double x, double y) {
            this.x = x;
            this.y = y;
            this.age = 0.0;
            this.maxAge = 1.6;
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