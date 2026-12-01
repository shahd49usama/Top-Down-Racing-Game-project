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

        v.onCollision();

        double dx = v.getX() - x;
        double dy = v.getY() - y;
        double distance = Math.hypot(dx, dy);
        double minDistance = radius + 18.0;

        if (distance == 0) {
            double rad = Math.toRadians(v.getAngle());
            v.setPosition(x - Math.cos(rad) * minDistance, y - Math.sin(rad) * minDistance);
        } else if (distance < minDistance) {
            double nx = dx / distance;
            double ny = dy / distance;
            v.setPosition(x + nx * minDistance, y + ny * minDistance);
        }
    }
}
