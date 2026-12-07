/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public abstract class TrackObject implements Collidable {

    protected double x;
    protected double y;
    protected double radius;
    protected boolean active;

    protected static final double VEHICLE_COLLISION_RADIUS = 18.0;

    public TrackObject(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.active = true;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getRadius() {
        return radius;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public boolean isCollidingWith(Vehicle v) {
        if (!active || v == null) {
            return false;
        }
        double dx = v.getX() - x;
        double dy = v.getY() - y;
        double distance = Math.hypot(dx, dy);
        return distance <= (radius + VEHICLE_COLLISION_RADIUS);
    }

    @Override
    public abstract void applyEffect(Vehicle v);
}
