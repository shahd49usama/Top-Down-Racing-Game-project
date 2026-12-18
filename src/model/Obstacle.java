/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */


public class Obstacle extends TrackObject {
    private double remaining;

    public Obstacle(double x, double y, double radius) {
        super(x, y, radius);
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!isActive() || v == null) return;
        v.onCollision();
        setActive(false);
        remaining = 1.0;
    }

    private boolean nearby(Vehicle v) {
        return v != null && Math.hypot(v.getX() - getX(), v.getY() - getY())
                < getRadius() + 30.0;
    }

    @Override
    public void update(double dt, Vehicle first, Vehicle second) {
        if (isActive()) return;
        remaining = Math.max(0, remaining - dt);
        if (nearby(first) || nearby(second)) {
            remaining = Math.max(remaining, 0.35);
        }
        if (remaining == 0) setActive(true);
    }

    public double getRemaining() {
        return isActive() ? 0 : remaining;
    }
}