package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Track {

    public static final int MIN_CHECKPOINTS = 4;
    public static final int MAX_CHECKPOINTS = 6;
    public static final int MAX_PLAYERS = 2;

    private final String name;
    private final double width;
    private final double height;
    private final List<Checkpoint> checkpoints;
    private Checkpoint finishLine;
    private final List<TrackObject> trackObjects;

    private final double[] startX = new double[MAX_PLAYERS];
    private final double[] startY = new double[MAX_PLAYERS];
    private final double[] startAngle = new double[MAX_PLAYERS];
    private final boolean[] startPositionSet = new boolean[MAX_PLAYERS];

    public Track(String name, double width, double height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Track size must be positive.");
        }
        this.name = name;
        this.width = width;
        this.height = height;
        this.checkpoints = new ArrayList<>();
        this.trackObjects = new ArrayList<>();
    }

    public Checkpoint addCheckpoint(double x, double y, double w, double h) {
        if (checkpoints.size() >= MAX_CHECKPOINTS) {
            throw new IllegalStateException("A track can have at most " + MAX_CHECKPOINTS + " checkpoints.");
        }
        Checkpoint cp = new Checkpoint(checkpoints.size(), x, y, w, h);
        checkpoints.add(cp);
        return cp;
    }

    public Checkpoint getCheckpoint(int index) {
        return checkpoints.get(index);
    }

    public int getCheckpointCount() {
        return checkpoints.size();
    }

    public List<Checkpoint> getCheckpoints() {
        return Collections.unmodifiableList(checkpoints);
    }

    public void addTrackObject(TrackObject object) {
        if (object == null) {
            throw new IllegalArgumentException("Track object cannot be null.");
        }
        trackObjects.add(object);
    }

    public List<TrackObject> getTrackObjects() {
        return Collections.unmodifiableList(trackObjects);
    }

    public void setFinishLine(double x, double y, double w, double h) {
        this.finishLine = new Checkpoint(-1, x, y, w, h);
    }

    public Checkpoint getFinishLine() {
        return finishLine;
    }

    public void setStartPosition(int playerIndex, double x, double y, double angle) {
        checkPlayerIndex(playerIndex);
        startX[playerIndex] = x;
        startY[playerIndex] = y;
        startAngle[playerIndex] = angle;
        startPositionSet[playerIndex] = true;
    }

    public double getStartX(int playerIndex) {
        checkPlayerIndex(playerIndex);
        return startX[playerIndex];
    }

    public double getStartY(int playerIndex) {
        checkPlayerIndex(playerIndex);
        return startY[playerIndex];
    }

    public double getStartAngle(int playerIndex) {
        checkPlayerIndex(playerIndex);
        return startAngle[playerIndex];
    }

    private void checkPlayerIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= MAX_PLAYERS) {
            throw new IllegalArgumentException("Player index must be 0 or 1.");
        }
    }

    public boolean isInsideBounds(double px, double py) {
        return px >= 0 && px <= width && py >= 0 && py <= height;
    }

    public boolean isInsideBounds(double px, double py, double w, double h) {
        return px - w / 2 >= 0 && px + w / 2 <= width
            && py - h / 2 >= 0 && py + h / 2 <= height;
    }
    public boolean isValid() {
        int n = checkpoints.size();
        if (n < MIN_CHECKPOINTS || n > MAX_CHECKPOINTS || finishLine == null) {
            return false;
        }
        if (!isRectangleInsideTrack(finishLine)) {
            return false;
        }
        for (Checkpoint cp : checkpoints) {
            if (!isRectangleInsideTrack(cp)) {
                return false;
            }
        }
        for (TrackObject object : trackObjects) {
            if (!isInsideBounds(object.getX(), object.getY(), object.getRadius() * 2, object.getRadius() * 2)) {
                return false;
            }
        }
        for (int i = 0; i < MAX_PLAYERS; i++) {
            if (!startPositionSet[i] || !isInsideBounds(startX[i], startY[i])) {
                return false;
            }
        }
        return true;
    }

    private boolean isRectangleInsideTrack(Checkpoint cp) {
        return cp.getX() >= 0 && cp.getY() >= 0
            && cp.getX() + cp.getWidth() <= width
            && cp.getY() + cp.getHeight() <= height;
    }

    public String getName() {
        return name;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }
}
