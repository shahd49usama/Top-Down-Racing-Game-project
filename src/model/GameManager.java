/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.ArrayList;
import java.util.List;

public class GameManager {

    public static final double COUNTDOWN_SECONDS = 3.0;
    public static final double ROAD_HALF_WIDTH = 60.0;
    private static final double WALL_BOUNCE_SPEED_FACTOR = 0.85;
    private static final double VEHICLE_HALF_SIZE = 16.0;

    private static final double[][] CONTROL_POINTS = {
        {240.0, 620.0},
        {420.0, 620.0},
        {620.0, 620.0},
        {820.0, 620.0},
        {980.0, 615.0},
        {1110.0, 565.0},
        {1165.0, 455.0},
        {1165.0, 325.0},
        {1125.0, 200.0},
        {1010.0, 150.0},
        {880.0, 165.0},
        {795.0, 255.0},
        {725.0, 365.0},
        {640.0, 405.0},
        {555.0, 365.0},
        {485.0, 255.0},
        {400.0, 165.0},
        {260.0, 155.0},
        {145.0, 225.0},
        {115.0, 365.0},
        {145.0, 515.0}
    };

    private static final List<double[]> TRACK_CENTERLINE = buildSmoothCenterline();

    private Player playerOne;
    private Player playerTwo;
    private Track track;
    private int totalLaps;
    private boolean raceStarted;
    private boolean raceFinished;
    private double countdownRemaining;
    private double elapsedTime;
    private Player winner;

    public GameManager(Vehicle v1, Vehicle v2, int totalLaps) {
        this(v1, v2, createDefaultTrack(), totalLaps);
    }

    public GameManager(Vehicle v1, Vehicle v2, Track track, int totalLaps) {
        if (v1 == null || v2 == null) {
            throw new IllegalArgumentException("Vehicles v1 and v2 must not be null.");
        }
        if (track == null) {
            throw new IllegalArgumentException("Track must not be null.");
        }
        if (totalLaps < 1) {
            throw new IllegalArgumentException("totalLaps must be at least 1.");
        }

        this.playerOne = new Player("Player 1", v1, totalLaps);
        this.playerTwo = new Player("Player 2", v2, totalLaps);
        this.track = track;
        this.totalLaps = totalLaps;

        resetRaceState();
    }

    private static List<double[]> buildSmoothCenterline() {
        List<double[]> points = new ArrayList<>();
        int n = CONTROL_POINTS.length;
        int samplesPerSegment = 18;

        for (int i = 0; i < n; i++) {
            double[] p0 = CONTROL_POINTS[(i - 1 + n) % n];
            double[] p1 = CONTROL_POINTS[i];
            double[] p2 = CONTROL_POINTS[(i + 1) % n];
            double[] p3 = CONTROL_POINTS[(i + 2) % n];

            for (int s = 0; s < samplesPerSegment; s++) {
                double t = (double) s / samplesPerSegment;
                double t2 = t * t;
                double t3 = t2 * t;

                double x = 0.5 * ((2.0 * p1[0])
                        + (-p0[0] + p2[0]) * t
                        + (2.0 * p0[0] - 5.0 * p1[0] + 4.0 * p2[0] - p3[0]) * t2
                        + (-p0[0] + 3.0 * p1[0] - 3.0 * p2[0] + p3[0]) * t3);

                double y = 0.5 * ((2.0 * p1[1])
                        + (-p0[1] + p2[1]) * t
                        + (2.0 * p0[1] - 5.0 * p1[1] + 4.0 * p2[1] - p3[1]) * t2
                        + (-p0[1] + 3.0 * p1[1] - 3.0 * p2[1] + p3[1]) * t3);

                points.add(new double[]{x, y});
            }
        }
        return points;
    }

    public static List<double[]> getTrackCenterline() {
        return TRACK_CENTERLINE;
    }

    private static Track createDefaultTrack() {
        Track defaultTrack = new Track("Neon Night Circuit", 1280.0, 720.0);
        defaultTrack.setStartPosition(0, 315.0, 598.0, 0.0);
        defaultTrack.setStartPosition(1, 315.0, 642.0, 0.0);
        defaultTrack.setFinishLine(385.0, 555.0, 25.0, 130.0);

        defaultTrack.addCheckpoint(1095.0, 360.0, 140.0, 40.0);
        defaultTrack.addCheckpoint(960.0, 82.0, 40.0, 140.0);
        defaultTrack.addCheckpoint(620.0, 335.0, 40.0, 140.0);
        defaultTrack.addCheckpoint(240.0, 85.0, 40.0, 140.0);

        defaultTrack.addTrackObject(new Boost(680.0, 620.0, 22.0, 2.0));
        defaultTrack.addTrackObject(new OilSpill(1199.0, 325.0, 21.0, 1.0));
        defaultTrack.addTrackObject(new Boost(1010.0, 150.0, 22.0, 2.0));
        defaultTrack.addTrackObject(new Obstacle(773.0, 318.0, 30.0));
        defaultTrack.addTrackObject(new OilSpill(548.0, 292.0, 21.0, 1.0));
        defaultTrack.addTrackObject(new Boost(260.0, 155.0, 22.0, 2.0));
        defaultTrack.addTrackObject(new Obstacle(109.0, 443.0, 30.0));
        return defaultTrack;
    }

    private void resetRaceState() {
        this.raceStarted = false;
        this.raceFinished = false;
        this.countdownRemaining = COUNTDOWN_SECONDS;
        this.elapsedTime = 0.0;
        this.winner = null;

        resetTrackObjects();

        playerOne.resetProgress();
        playerTwo.resetProgress();

        placeVehicleAtStart(playerOne, 0, 315.0, 598.0, 0.0);
        placeVehicleAtStart(playerTwo, 1, 315.0, 642.0, 0.0);
    }

    private void placeVehicleAtStart(Player player, int index,
                                     double fallbackX, double fallbackY, double fallbackAngle) {
        if (player == null || player.getVehicle() == null) {
            return;
        }
        double x = fallbackX;
        double y = fallbackY;
        double angle = fallbackAngle;

        try {
            x = track.getStartX(index);
            y = track.getStartY(index);
            angle = track.getStartAngle(index);
        } catch (IllegalArgumentException ignored) {
        }

        player.getVehicle().resetForRace(x, y, angle);
    }

    private void resetTrackObjects() {
        List<TrackObject> objects = track.getTrackObjects();
        if (objects == null) {
            return;
        }
        for (TrackObject obj : objects) {
            if (obj != null) {
                obj.setActive(true);
            }
        }
    }

    public void update(double dt) {
        if (dt <= 0.0 || raceFinished) {
            return;
        }

        if (!raceStarted) {
            countdownRemaining -= dt;
            if (countdownRemaining <= 0.0) {
                countdownRemaining = 0.0;
                raceStarted = true;
            }
            return;
        }

        elapsedTime += dt;

        stepPlayer(playerOne, dt);
        if (!raceFinished) {
            stepPlayer(playerTwo, dt);
        }
    }

    private void stepPlayer(Player player, double dt) {
        if (player == null || raceFinished) {
            return;
        }

        Vehicle vehicle = player.getVehicle();
        if (vehicle == null) {
            return;
        }

        vehicle.update(dt);
        constrainToTrackWalls(vehicle);

        checkCollisions(player);
        checkProgress(player);
    }

    private void constrainToTrackWalls(Vehicle vehicle) {
        double vx = vehicle.getX();
        double vy = vehicle.getY();

        double bestDistSq = Double.MAX_VALUE;
        double closestX = vx;
        double closestY = vy;

        int size = TRACK_CENTERLINE.size();
        for (int i = 0; i < size; i++) {
            double[] a = TRACK_CENTERLINE.get(i);
            double[] b = TRACK_CENTERLINE.get((i + 1) % size);

            double abx = b[0] - a[0];
            double aby = b[1] - a[1];
            double lenSq = abx * abx + aby * aby;
            double t = (lenSq == 0.0) ? 0.0 : ((vx - a[0]) * abx + (vy - a[1]) * aby) / lenSq;
            t = Math.max(0.0, Math.min(1.0, t));

            double projX = a[0] + t * abx;
            double projY = a[1] + t * aby;
            double dx = vx - projX;
            double dy = vy - projY;
            double distSq = dx * dx + dy * dy;

            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                closestX = projX;
                closestY = projY;
            }
        }

        double maxAllowedOffset = ROAD_HALF_WIDTH - VEHICLE_HALF_SIZE;
        double dist = Math.sqrt(bestDistSq);

        if (dist > maxAllowedOffset && dist > 0.0001) {
            double ratio = maxAllowedOffset / dist;
            double clampedX = closestX + (vx - closestX) * ratio;
            double clampedY = closestY + (vy - closestY) * ratio;
            vehicle.setPosition(clampedX, clampedY);
            vehicle.setSpeed(vehicle.getSpeed() * WALL_BOUNCE_SPEED_FACTOR);
        }
    }

    public void checkCollisions(Player player) {
        if (player == null || player.getVehicle() == null) {
            return;
        }

        Vehicle vehicle = player.getVehicle();
        List<TrackObject> objects = track.getTrackObjects();
        if (objects == null) {
            return;
        }

        for (TrackObject obj : objects) {
            if (obj != null && obj.isActive() && obj.isCollidingWith(vehicle)) {
                obj.applyEffect(vehicle);
            }
        }
    }

    public void checkProgress(Player player) {
        if (player == null || raceFinished) {
            return;
        }

        player.updateProgress(track, elapsedTime);

        if (player.isFinished() && winner == null) {
            this.winner = player;
            this.raceFinished = true;
        }
    }

    public void restartRace() {
        resetRaceState();
    }

    public Player getPlayerOne() {
        return playerOne;
    }

    public Player getPlayerTwo() {
        return playerTwo;
    }

    public Track getTrack() {
        return track;
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    public Player getWinner() {
        return winner;
    }

    public double getElapsedTime() {
        return elapsedTime;
    }

    public double getCountdownRemaining() {
        return countdownRemaining;
    }

    public boolean isRaceStarted() {
        return raceStarted;
    }

    public boolean isRaceFinished() {
        return raceFinished;
    }
}