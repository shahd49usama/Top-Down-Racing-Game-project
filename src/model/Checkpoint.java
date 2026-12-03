package model;
public class Checkpoint {
private final int id;
private final double x;
private final double y;
private final double width;
private final double height;

public Checkpoint(int id, double x, double y, double width, double height) {
    if (width <= 0 || height <= 0) {
        throw new IllegalArgumentException("Invalid dimensions");
    }
    this.id = id;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
}

public int getId() {
    return id;
}

public double getX() {
    return x;
}

public double getY() {
    return y;
}

public double getWidth() {
    return width;
}

public double getHeight() {
    return height;
}

public boolean contains(double px, double py) {
    return px >= x && px <= x + width
        && py >= y && py <= y + height;
}

public boolean isVehicleInside(Vehicle vehicle) {
    return contains(vehicle.getX(), vehicle.getY());
}

public boolean intersects(Vehicle vehicle, double vehicleWidth, double vehicleHeight) {
    double left = vehicle.getX() - vehicleWidth / 2;
    double top = vehicle.getY() - vehicleHeight / 2;
    double right = left + vehicleWidth;
    double bottom = top + vehicleHeight;

    boolean separated = right < x || left > x + width
                     || bottom < y || top > y + height;

    return !separated;
}

@Override
public String toString() {
    return "Checkpoint " + id + " [x=" + x + ", y=" + y + ", w=" + width + ", h=" + height + "]";
}
}
