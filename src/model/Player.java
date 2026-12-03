package model;
public class Player {
private String name;
private Vehicle vehicle;
private final int totalLaps;
private int currentLap;
private int nextCheckpointIndex;
private boolean finished;
private double finishTime;

public Player(String name, Vehicle vehicle, int totalLaps) {
    if (vehicle == null) {
        throw new IllegalArgumentException("Vehicle cannot be null.");
    }
    if (totalLaps < 1) {
        throw new IllegalArgumentException("A race needs at least 1 lap.");
    }
    this.name = name;
    this.vehicle = vehicle;
    this.totalLaps = totalLaps;
    resetProgress();
}

public String getName() {
    return name;
}

public Vehicle getVehicle() {
    return vehicle;
}

public int getTotalLaps() {
    return totalLaps;
}

public int getCurrentLap() {
    return currentLap;
}

public int getNextCheckpointIndex() {
    return nextCheckpointIndex;
}

public boolean isFinished() {
    return finished;
}

public double getFinishTime() {
    return finishTime;
}

public void setName(String name) {
    this.name = name;
}

public void setVehicle(Vehicle vehicle) {
    if (vehicle == null) {
        throw new IllegalArgumentException("Vehicle cannot be null.");
    }
    this.vehicle = vehicle;
}

public boolean updateProgress(Track track, double raceTimeSeconds) {
    if (track == null) {
        throw new IllegalArgumentException("Track cannot be null.");
    }
    if (raceTimeSeconds < 0 || Double.isNaN(raceTimeSeconds) || Double.isInfinite(raceTimeSeconds)) {
        throw new IllegalArgumentException("Race time must be a valid non-negative number.");
    }
    if (finished || !track.isValid()) {
        return false;
    }

    if (!allCheckpointsPassed(track)) {
        checkNextCheckpoint(track);
        return false;
    }

    return checkFinishLine(track, raceTimeSeconds);
}

private void checkNextCheckpoint(Track track) {
    Checkpoint next = track.getCheckpoint(nextCheckpointIndex);

    if (next.isVehicleInside(vehicle)) {
        nextCheckpointIndex++;
    }
}

private boolean checkFinishLine(Track track, double raceTimeSeconds) {
    Checkpoint finishLine = track.getFinishLine();

    if (finishLine != null && finishLine.isVehicleInside(vehicle)) {
        completeLap(raceTimeSeconds);
        return true;
    }

    return false;
}

private void completeLap(double raceTimeSeconds) {
    if (currentLap >= totalLaps) {
        finished = true;
        finishTime = raceTimeSeconds;
    } else {
        currentLap++;
        nextCheckpointIndex = 0;
    }
}

public boolean allCheckpointsPassed(Track track) {
    return nextCheckpointIndex >= track.getCheckpointCount();
}

public String getLapText() {
    return "Lap " + currentLap + "/" + totalLaps;
}

public final void resetProgress() {
    currentLap = 1;
    nextCheckpointIndex = 0;
    finished = false;
    finishTime = 0.0;
}
}
