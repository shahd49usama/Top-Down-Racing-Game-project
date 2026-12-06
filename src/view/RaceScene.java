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

/**
 *
 * @author DELL
 */

public class RaceScene {

    private static final double WIDTH = 1000.0;
    private static final double HEIGHT = 650.0;
    private static final double ROAD_WIDTH = GameManager.ROAD_HALF_WIDTH * 2.0;
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat AUDIO_FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private static final Color[] CELEBRATION_COLORS = {
        Color.web("#00e5ff"),
        Color.web("#ffd54f"),
        Color.web("#ff4081"),
        Color.web("#64dd17"),
        Color.web("#ff9100"),
        Color.web("#e040fb")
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
    private final Random random;

    private final byte[] beepBuffer;
    private final byte[] goBuffer;

    private AnimationTimer gameLoop;
    private long lastFrameTime;
    private boolean winnerDisplayed;
    private double fireworkSpawnTimer;
    private int lastCountdownStep;

    public RaceScene(MainApp app, GameManager gameManager) {
        this.app = app;
        this.gameManager = gameManager;
        this.activeKeys = new HashSet<>();
        this.confetti = new ArrayList<>();
        this.fireworks = new ArrayList<>();
        this.random = new Random();
        this.lastFrameTime = 0L;
        this.winnerDisplayed = false;
        this.fireworkSpawnTimer = 0.0;
        this.lastCountdownStep = -1;

        this.beepBuffer = buildToneBuffer(440.0, 175);
        this.goBuffer = buildToneBuffer(880.0, 420);
        warmUpAudio();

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

    private byte[] buildToneBuffer(double freq, int durationMs) {
        int numSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[numSamples * 2];
        int attackSamples = (int) (0.012 * SAMPLE_RATE);

        for (int i = 0; i < numSamples; i++) {
            double t = i / SAMPLE_RATE;
            double env = 1.0 - (0.45 * i / numSamples);
            if (i < attackSamples) {
                env *= (double) i / attackSamples;
            }
            double wave = 0.72 * Math.sin(2.0 * Math.PI * freq * t)
                        + 0.18 * Math.sin(2.0 * Math.PI * freq * 2.0 * t);
            short sample = (short) (wave * env * 17000);
            buffer[2 * i] = (byte) (sample & 0xFF);
            buffer[2 * i + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return buffer;
    }

    private void warmUpAudio() {
        Thread warmThread = new Thread(() -> {
            try (SourceDataLine line = AudioSystem.getSourceDataLine(AUDIO_FORMAT)) {
                line.open(AUDIO_FORMAT);
                line.start();
                byte[] silence = new byte[440];
                line.write(silence, 0, silence.length);
                line.drain();
            } catch (Exception ignored) {
            }
        });
        warmThread.setDaemon(true);
        warmThread.start();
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
        gameLoop.start();
    }

    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    private void update(double dt) {
        if (gameManager.isRaceStarted() && !gameManager.isRaceFinished()) {
            processPlayerOneInput(dt);
            processPlayerTwoInput(dt);
        }

        gameManager.update(dt);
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

    private void updateCountdownAudio() {
        if (!gameManager.isRaceStarted()) {
            int step = (int) Math.ceil(gameManager.getCountdownRemaining());
            if (step > 0 && step != lastCountdownStep) {
                lastCountdownStep = step;
                playBuffer(beepBuffer);
            }
        } else if (lastCountdownStep != 0) {
            lastCountdownStep = 0;
            playBuffer(goBuffer);
        }
    }

    private void playBuffer(byte[] buffer) {
        Thread audioThread = new Thread(() -> {
            try (SourceDataLine line = AudioSystem.getSourceDataLine(AUDIO_FORMAT)) {
                line.open(AUDIO_FORMAT);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            } catch (Exception ignored) {
            }
        });
        audioThread.setDaemon(true);
        audioThread.start();
    }

    private void startVictoryCelebration() {
        confetti.clear();
        fireworks.clear();
        fireworkSpawnTimer = 0.0;

        for (int i = 0; i < 110; i++) {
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

        spawnFireworkBurst(220, 175);
        spawnFireworkBurst(780, 175);
        spawnFireworkBurst(500, 145);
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
            double fx = 140.0 + random.nextDouble() * (WIDTH - 280.0);
            double fy = 110.0 + random.nextDouble() * 220.0;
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
        gc.drawImage(trackSnapshot, 0, 0);
        drawTrackObjects();
        drawVehicles();
        drawVictoryCelebration();
        drawCountdownOverlay();
    }

    private void drawEnvironment(GraphicsContext targetGc) {
        RadialGradient grassGrad = new RadialGradient(
                0, 0, 500, 325, 620, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#274d2c")),
                new Stop(0.65, Color.web("#1c3a22")),
                new Stop(1.0, Color.web("#0f2114"))
        );
        targetGc.setFill(grassGrad);
        targetGc.fillRect(0, 0, WIDTH, HEIGHT);

        targetGc.setFill(Color.web("#2b323d"));
        targetGc.fillRect(465, 0, 70, 95);
        targetGc.fillRect(435, 585, 130, 65);

        drawGrandstands(targetGc);

        targetGc.setFill(Color.web("#152c19"));
        targetGc.fillRect(0, 618, 435, 32);
        targetGc.fillRect(565, 618, 435, 32);

        drawCenterTriangleHedge(targetGc);

        drawNightTree(targetGc, 45, 70, 26);
        drawNightTree(targetGc, 90, 42, 22);
        drawNightTree(targetGc, 35, 220, 24);
        drawNightTree(targetGc, 32, 420, 26);
        drawNightTree(targetGc, 55, 575, 25);
        drawNightTree(targetGc, 955, 210, 24);
        drawNightTree(targetGc, 962, 430, 26);
        drawNightTree(targetGc, 940, 575, 24);
        drawNightTree(targetGc, 438, 52, 16);
        drawNightTree(targetGc, 562, 52, 16);
        drawNightTree(targetGc, 410, 608, 17);
        drawNightTree(targetGc, 590, 608, 17);
    }

    private void drawGrandstands(GraphicsContext targetGc) {
        targetGc.save();
        targetGc.translate(895, 68);
        targetGc.rotate(26);

        targetGc.setFill(Color.web("#3b424e"));
        targetGc.fillRoundRect(-95, -42, 190, 84, 8, 8);
        targetGc.setStroke(Color.web("#667080"));
        targetGc.setLineWidth(2.0);
        targetGc.strokeRoundRect(-95, -42, 190, 84, 8, 8);

        for (int row = -26; row <= 26; row += 17) {
            targetGc.setStroke(Color.web("#1f242b"));
            targetGc.setLineWidth(4.0);
            targetGc.strokeLine(-88, row, 88, row);
        }

        targetGc.setStroke(Color.web("#525b68"));
        targetGc.setLineWidth(3.0);
        targetGc.strokeLine(0, -42, 0, 42);
        targetGc.restore();
    }

    private void drawCenterTriangleHedge(GraphicsContext targetGc) {
        double[] xs = {442, 558, 500};
        double[] ys = {152, 152, 252};

        targetGc.setStroke(Color.web("#142b17"));
        targetGc.setLineWidth(22);
        targetGc.setLineJoin(StrokeLineJoin.ROUND);
        targetGc.strokePolygon(xs, ys, 3);

        targetGc.setStroke(Color.web("#2e5a31"));
        targetGc.setLineWidth(14);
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
        targetGc.setStroke(Color.web("#d4a238"));
        targetGc.setLineWidth(ROAD_WIDTH - 12.0);
        targetGc.stroke();

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#232834"));
        targetGc.setLineWidth(ROAD_WIDTH - 18.0);
        targetGc.stroke();

        tracePath(targetGc, pts);
        targetGc.setStroke(Color.web("#385666"));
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
            if (p[0] > 690.0 && p[1] < 490.0) {
                double[] prev = pts.get((i - 1 + n) % n);
                double[] next = pts.get((i + 1) % n);
                double tx = next[0] - prev[0];
                double ty = next[1] - prev[1];
                double len = Math.hypot(tx, ty);
                if (len == 0) {
                    continue;
                }
                double nx = ty / len;
                double ny = -tx / len;

                double wx = p[0] + nx * outerOffset;
                double wy = p[1] + ny * outerOffset;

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
                targetGc.setLineWidth(pass == 0 ? 9.0 : 3.0);

                for (int i = 0; i < n; i++) {
                    double[] p1 = pts.get(i);
                    double[] w1 = offsetPoint(pts, i, side * wallOffset);
                    double[] w2 = offsetPoint(pts, (i + 1) % n, side * wallOffset);

                    boolean leftHalf = p1[0] < 500.0;
                    if (pass == 0) {
                        targetGc.setStroke(leftHalf
                                ? Color.web("#00e5ff", 0.28)
                                : Color.web("#ffca28", 0.25));
                    } else {
                        targetGc.setStroke(leftHalf
                                ? Color.web("#4ef2ff")
                                : Color.web("#ffd54f"));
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
        drawIslandBarrier(targetGc, 275, 255, -28, true);
        drawIslandBarrier(targetGc, 265, 385, 18, false);
        drawIslandBarrier(targetGc, 730, 265, 28, true);
        drawIslandBarrier(targetGc, 720, 385, 24, true);

        drawTrafficCone(targetGc, 695, 255);
        drawTrafficCone(targetGc, 685, 365);
        drawTrafficCone(targetGc, 762, 395);

        drawRoadChevronStrip(targetGc, 135, 325, 102, Color.web("#ff9100"));
        drawRoadChevronStrip(targetGc, 865, 325, -102, Color.web("#ff9100"));

        drawStreetLamp(targetGc, 145, 130);
        drawStreetLamp(targetGc, 452, 82);
        drawStreetLamp(targetGc, 548, 82);
        drawStreetLamp(targetGc, 865, 135);
        drawStreetLamp(targetGc, 95, 255);
        drawStreetLamp(targetGc, 945, 345);
        drawStreetLamp(targetGc, 425, 588);
        drawStreetLamp(targetGc, 575, 588);
    }

    private void drawIslandBarrier(GraphicsContext targetGc, double cx, double cy, double angleDeg, boolean hazardOrange) {
        targetGc.save();
        targetGc.translate(cx, cy);
        targetGc.rotate(angleDeg);

        Color glow = hazardOrange ? Color.web("#ffa000", 0.35) : Color.web("#00e5ff", 0.35);
        Color main = hazardOrange ? Color.web("#ffb300") : Color.web("#00e5ff");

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
        targetGc.setFill(Color.web("#ff6d00"));
        targetGc.fillOval(x - 7, y - 7, 14, 14);
        targetGc.setFill(Color.WHITE);
        targetGc.fillOval(x - 4, y - 4, 8, 8);
        targetGc.setFill(Color.web("#ff6d00"));
        targetGc.fillOval(x - 2, y - 2, 4, 4);
    }

    private void drawRoadChevronStrip(GraphicsContext targetGc, double x, double y, double angleDeg, Color color) {
        targetGc.save();
        targetGc.translate(x, y);
        targetGc.rotate(angleDeg);

        for (int i = -1; i <= 1; i++) {
            double ox = i * 14.0;
            targetGc.setStroke(color.deriveColor(0, 1, 1, 0.35));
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
        RadialGradient light = new RadialGradient(
                0, 0, x, y, 36, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#ffd54f", 0.55)),
                new Stop(0.5, Color.web("#ffb300", 0.18)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        targetGc.setFill(light);
        targetGc.fillOval(x - 36, y - 36, 72, 72);

        targetGc.setFill(Color.web("#fff8e1"));
        targetGc.fillOval(x - 4, y - 4, 8, 8);
    }

    private void drawStartGridAndGantry(GraphicsContext targetGc) {
        double[] boxYs = {483.0, 527.0};
        targetGc.setStroke(Color.web("#cfd8dc", 0.85));
        targetGc.setLineWidth(2.5);
        for (double by : boxYs) {
            targetGc.strokePolyline(
                    new double[]{318, 282, 282, 318},
                    new double[]{by - 14, by - 14, by + 14, by + 14},
                    4
            );
        }

        double gx = 365.0;
        double topY = 445.0;
        double botY = 565.0;

        int rows = 12;
        double cellH = (botY - topY) / rows;
        for (int r = 0; r < rows; r++) {
            targetGc.setFill(r % 2 == 0 ? Color.web("#eceff1") : Color.web("#263238"));
            targetGc.fillRect(gx - 6, topY + r * cellH, 6, cellH);
            targetGc.setFill(r % 2 == 0 ? Color.web("#263238") : Color.web("#eceff1"));
            targetGc.fillRect(gx, topY + r * cellH, 6, cellH);
        }

        targetGc.setFill(Color.web("#00e5ff", 0.25));
        targetGc.fillRect(gx - 22, topY - 12, 44, (botY - topY) + 24);

        targetGc.setFill(Color.web("#455a64"));
        targetGc.fillRect(gx - 10, topY - 18, 20, (botY - topY) + 36);
        targetGc.setStroke(Color.web("#90a4ae"));
        targetGc.setLineWidth(2.0);
        targetGc.strokeRect(gx - 10, topY - 18, 20, (botY - topY) + 36);

        for (double ly = topY - 8; ly <= botY + 8; ly += 16) {
            targetGc.setFill(Color.web("#84ffff"));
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

                gc.setFill(Color.web("#00e5ff", 0.28));
                gc.fillRoundRect(-r - 6, -r * 0.85 - 4, (r + 6) * 2, (r * 0.85 + 4) * 2, 12, 12);

                gc.setStroke(Color.web("#00e5ff"));
                gc.setLineWidth(3.0);
                gc.strokeRoundRect(-r, -r * 0.78, r * 2, r * 1.56, 8, 8);

                gc.setStroke(Color.web("#84ffff"));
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
                gc.setFill(Color.web("#ff9100", 0.35));
                gc.fillRoundRect(-halfW - 3.0, -8.0, (halfW + 3.0) * 2.0, 16.0, 8.0, 8.0);

                gc.setFill(Color.web("#ffab00"));
                gc.fillRoundRect(-halfW, -5.0, halfW * 2.0, 10.0, 4.0, 4.0);

                gc.setFill(Color.web("#212121"));
                for (double sx = -halfW + 6.0; sx <= halfW - 10.0; sx += 11.0) {
                    gc.fillRect(sx, -5.0, 5.0, 10.0);
                }
                gc.restore();
            } else if (obj instanceof OilSpill) {
                gc.setFill(Color.web("#090b10"));
                gc.fillOval(x - r, y - r * 0.85, r * 2, r * 1.7);
                gc.fillOval(x - r * 0.6, y - r, r * 1.4, r * 1.5);
                gc.setStroke(Color.web("#7c4dff", 0.6));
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
            drawVehicle(p1.getVehicle(), Color.web("#2979ff"), Color.web("#82b1ff"), "P1");
        }
        if (p2 != null && p2.getVehicle() != null) {
            drawVehicle(p2.getVehicle(), Color.web("#64dd17"), Color.web("#ccff90"), "P2");
        }
    }

    private void drawVehicle(Vehicle v, Color bodyColor, Color lightColor, String tag) {
        double x = v.getX();
        double y = v.getY();

        gc.save();
        gc.translate(x, y);
        gc.rotate(v.getAngle());

        LinearGradient beam = new LinearGradient(
                18, 0, 82, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.55)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(beam);
        gc.fillPolygon(
                new double[]{18, 82, 82, 18},
                new double[]{-8, -22, 22, 8},
                4
        );

        if (v.isBoosted()) {
            gc.setFill(Color.web("#00e5ff"));
            gc.fillPolygon(
                    new double[]{-21, -38, -21},
                    new double[]{-6, 0, 6},
                    3
            );
            gc.setFill(Color.WHITE);
            gc.fillPolygon(
                    new double[]{-21, -31, -21},
                    new double[]{-3, 0, 3},
                    3
            );
        }

        if (v instanceof Bike) {
            drawSuperBike(bodyColor);
        } else if (v instanceof Truck) {
            drawRacingTruck(bodyColor);
        } else {
            drawSportsCar(bodyColor);
        }

        if (!v.hasControl()) {
            gc.setStroke(Color.web("#ffeb3b"));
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

    private void drawSportsCar(Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.45));
        gc.fillRoundRect(-23, -10, 46, 23, 12, 12);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-16, -13, 9, 4, 2, 2);
        gc.fillRoundRect(-16, 9, 9, 4, 2, 2);
        gc.fillRoundRect(8, -13, 9, 4, 2, 2);
        gc.fillRoundRect(8, 9, 9, 4, 2, 2);

        LinearGradient bodyGrad = new LinearGradient(
                0, -11, 0, 11, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(bodyGrad);
        gc.fillRoundRect(-22, -10.5, 43, 21, 13, 13);
        gc.fillPolygon(
                new double[]{10, 23, 23, 10},
                new double[]{-10.5, -7, 7, 10.5},
                4
        );

        gc.fillOval(-16, -11.5, 10, 4);
        gc.fillOval(-16, 7.5, 10, 4);
        gc.fillOval(8, -11.5, 10, 4);
        gc.fillOval(8, 7.5, 10, 4);

        gc.setFill(Color.web("#ffffff", 0.85));
        gc.fillRect(-19, -3.4, 40, 2.0);
        gc.fillRect(-19, 1.4, 40, 2.0);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillPolygon(
                new double[]{1, 10, 10, 1},
                new double[]{-7.5, -5.5, 5.5, 7.5},
                4
        );
        gc.fillPolygon(
                new double[]{-15, -8, -8, -15},
                new double[]{-5.2, -6.8, 6.8, 5.2},
                4
        );

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-8, -6.8, 10, 13.6, 4, 4);

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(3, -13.2, 4, 3, 2, 2);
        gc.fillRoundRect(3, 10.2, 4, 3, 2, 2);

        gc.setFill(Color.web("#1c2530"));
        gc.fillRoundRect(-23.5, -11, 4.5, 22, 3, 3);
        gc.setFill(bodyColor.brighter());
        gc.fillRect(-24, -11.5, 5.5, 2);
        gc.fillRect(-24, 9.5, 5.5, 2);

        gc.setFill(Color.WHITE);
        gc.fillOval(19, -8, 4, 3.2);
        gc.fillOval(19, 4.8, 4, 3.2);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-22.5, -8.5, 2.5, 4.5);
        gc.fillRect(-22.5, 4.0, 2.5, 4.5);
    }

    private void drawRacingTruck(Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.48));
        gc.fillRoundRect(-24, -11, 48, 25, 8, 8);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19, -14.5, 7, 4, 2, 2);
        gc.fillRoundRect(-19, 10.5, 7, 4, 2, 2);
        gc.fillRoundRect(-10, -14.5, 7, 4, 2, 2);
        gc.fillRoundRect(-10, 10.5, 7, 4, 2, 2);
        gc.fillRoundRect(10, -14.5, 8, 4, 2, 2);
        gc.fillRoundRect(10, 10.5, 8, 4, 2, 2);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-23, -12, 25, 24, 5, 5);

        gc.setFill(Color.web("#1c242e"));
        gc.fillRoundRect(-20, -9, 19, 18, 3, 3);

        gc.setFill(bodyColor.brighter());
        gc.fillRect(-19, -3.2, 17, 2.2);
        gc.fillRect(-19, 1.0, 17, 2.2);

        LinearGradient cabGrad = new LinearGradient(
                0, -12, 0, 12, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(cabGrad);
        gc.fillRoundRect(0, -12, 22, 24, 7, 7);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillRoundRect(20, -10, 3, 20, 2, 2);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillRoundRect(11, -9.5, 7, 19, 4, 4);

        gc.setFill(Color.web("#ffd54f"));
        gc.fillOval(6.5, -7, 2.5, 2.5);
        gc.fillOval(6.5, -2.5, 2.5, 2.5);
        gc.fillOval(6.5, 1.5, 2.5, 2.5);
        gc.fillOval(6.5, 5.5, 2.5, 2.5);

        gc.setFill(Color.web("#b0bec5"));
        gc.fillOval(-1, -13.8, 4, 4);
        gc.fillOval(-1, 9.8, 4, 4);

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(12, -14.8, 4, 3, 2, 2);
        gc.fillRoundRect(12, 11.8, 4, 3, 2, 2);

        gc.setFill(Color.WHITE);
        gc.fillOval(20, -9, 3.5, 3.5);
        gc.fillOval(20, 5.5, 3.5, 3.5);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-23.5, -9.5, 2.5, 4.5);
        gc.fillRect(-23.5, 5.0, 2.5, 4.5);
    }

    private void drawSuperBike(Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.45));
        gc.fillOval(-19, -6, 38, 15);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19, -4.5, 11, 9, 4, 4);
        gc.fillRoundRect(9, -4.5, 11, 9, 4, 4);

        gc.setStroke(Color.web("#b0bec5"));
        gc.setLineWidth(2.2);
        gc.strokeLine(10, -4, 17, 0);
        gc.strokeLine(10, 4, 17, 0);

        gc.setStroke(Color.web("#cfd8dc"));
        gc.setLineWidth(2.5);
        gc.strokeLine(5, -10.5, 5, 10.5);

        gc.setFill(bodyColor.darker());
        gc.fillPolygon(
                new double[]{-18, -6, -6, -18},
                new double[]{-2.8, -5.8, 5.8, 2.8},
                4
        );

        gc.setFill(bodyColor);
        gc.fillRoundRect(-8, -6.5, 18, 13, 8, 8);
        gc.fillPolygon(
                new double[]{4, 17, 4},
                new double[]{-7.2, 0, 7.2},
                3
        );

        gc.setFill(Color.web("#263238"));
        gc.fillRoundRect(-6, -8, 10, 16, 6, 6);

        gc.setFill(Color.WHITE);
        gc.fillOval(-5, -5.5, 11, 11);

        gc.setFill(bodyColor);
        gc.fillRect(-4, -1.2, 8, 2.4);

        gc.setFill(Color.web("#00e5ff"));
        gc.fillArc(-2, -4.5, 8, 9, -55, 110, ArcType.CHORD);

        gc.setFill(Color.web("#90a4ae"));
        gc.fillRect(-19, -6.2, 6, 2.2);
        gc.fillRect(-19, 4.0, 6, 2.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(15, -1.8, 3.5, 3.6);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-18.5, -2.0, 2.0, 4.0);
    }

    private void drawCountdownOverlay() {
        if (!gameManager.isRaceStarted()) {
            int remaining = (int) Math.ceil(gameManager.getCountdownRemaining());
            String text = remaining > 0 ? String.valueOf(remaining) : "GO!";

            gc.setFill(Color.web("#000000", 0.55));
            gc.fillRoundRect(WIDTH / 2.0 - 70, HEIGHT / 2.0 - 55, 140, 100, 20, 20);

            gc.setFill(Color.web("#00e5ff"));
            gc.setFont(Font.font("System", FontWeight.BOLD, 64));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(text, WIDTH / 2.0, HEIGHT / 2.0 + 18);
        }
    }

    private void handleRestart() {
        activeKeys.clear();
        confetti.clear();
        fireworks.clear();
        winnerDisplayed = false;
        lastCountdownStep = -1;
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
        if (app != null) {
            app.showMenu();
        }
    }

    public Scene getScene() {
        return scene;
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

        Spark(double x, double y, double vx, double vy, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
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