/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.List;

/**
 * Manages overall race state, pre-race countdown, elapsed race timer,
 * vehicle updates, collision checks, checkpoint/lap progression, and winner determination.
 */
public class GameManager {

    public static final double COUNTDOWN_SECONDS = 3.0;
    private static final double OFF_TRACK_SPEED_FACTOR = 0.92;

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

    private static Track createDefaultTrack() {
        Track defaultTrack = new Track("Circuit 1", 1000.0, 650.0);
        defaultTrack.setStartPosition(0, 140.0, 235.0, 0.0);
        defaultTrack.setStartPosition(1, 140.0, 285.0, 0.0);
        defaultTrack.setFinishLine(210.0, 200.0, 20.0, 120.0);
        defaultTrack.addCheckpoint(750.0, 200.0, 40.0, 120.0);
        defaultTrack.addCheckpoint(750.0, 460.0, 120.0, 40.0);
        defaultTrack.addCheckpoint(250.0, 460.0, 120.0, 40.0);
        defaultTrack.addCheckpoint(120.0, 320.0, 40.0, 120.0);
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

        placeVehicleAtStart(playerOne, 0, 140.0, 235.0, 0.0);
        placeVehicleAtStart(playerTwo, 1, 140.0, 285.0, 0.0);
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
            // Uses fallback starting grid coordinates when not explicitly set on Track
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

        if (!track.isInsideBounds(vehicle.getX(), vehicle.getY())
                || !track.isInsideBounds(vehicle.getX(), vehicle.getY())) {
            vehicle.setSpeed(vehicle.getSpeed() * OFF_TRACK_SPEED_FACTOR);
        }

        checkCollisions(player);
        checkProgress(player);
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