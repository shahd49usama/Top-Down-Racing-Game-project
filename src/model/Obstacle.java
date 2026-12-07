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


    public Obstacle(double x, double y, double radius) {
        super(x, y, radius);
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!isActive() || v == null) {
            return;
        }

        double dx = v.getX() - x;
        double dy = v.getY() - y;
        double distance = Math.hypot(dx, dy);
        double minDistance = radius + VEHICLE_COLLISION_RADIUS;

        if (distance < minDistance) {
            if (v.getSpeed() == 0.0 && distance > 0.0) {
                v.setPosition(x + dx / distance * minDistance, y + dy / distance * minDistance);
            } else {
                // Back up along the incoming path so holding the throttle cannot push the vehicle sideways.
                double angle = Math.toRadians(v.getAngle());
                double direction = Math.copySign(1.0, v.getSpeed());
                double ux = Math.cos(angle) * direction;
                double uy = Math.sin(angle) * direction;
                double along = dx * ux + dy * uy;
                double across = dx * uy - dy * ux;
                double entry = -Math.sqrt(Math.max(0.0, minDistance * minDistance - across * across));
                double rewind = along - entry;
                v.setPosition(v.getX() - ux * rewind, v.getY() - uy * rewind);
            }
        }
        v.onCollision();
    }
}
