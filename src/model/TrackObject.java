/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */

import java.util.HashSet;
import java.util.Set;

public abstract class TrackObject implements Collidable {

    private final double x;
    private final double y;
    private final double radius;
    private boolean active;

    private static final double VEHICLE_COLLISION_RADIUS = 18.0;

    private final Set<Vehicle> contacts = new HashSet<>();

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
        contacts.clear();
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

    final boolean beginsContact(Vehicle v) {
        if (!isCollidingWith(v)) {
            contacts.remove(v);
            return false;
        }

        return contacts.add(v);
    }
    public void update(double dt, Vehicle first, Vehicle second) {
        // Objects without a timer have nothing to update.
    }
    @Override
    public abstract void applyEffect(Vehicle v);
}