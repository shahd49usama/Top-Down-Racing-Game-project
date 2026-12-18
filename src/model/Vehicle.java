/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public abstract class Vehicle {

    private String name;
    private double x;
    private double y;
    private double speed;
    private double maxSpeed;
    private double acceleration;
    private double handling;
    private double angle;
    private double boostTimer;
    private double controlLossTimer;

    public Vehicle(String name, double maxSpeed, double acceleration, double handling) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.x = 0.0;
        this.y = 0.0;
        this.speed = 0.0;
        this.angle = 0.0;
        this.boostTimer = 0.0;
        this.controlLossTimer = 0.0;
    }

    private double getEffectiveMaxSpeed() {
        if (isBoosted()) {
            return maxSpeed * 1.4;
        }
        if (!hasControl()) {
            return maxSpeed * 0.55;
        }
        return maxSpeed;
    }

    public void accelerate(double dt) {
        double currentMax = getEffectiveMaxSpeed();
        speed += acceleration * dt;
        if (speed > currentMax) {
            speed = currentMax;
        }
    }

    public void brakeOrReverse(double dt) {
        speed -= acceleration * 1.3 * dt;
        double maxReverse = -maxSpeed * 0.35;
        if (speed < maxReverse) {
            speed = maxReverse;
        }
    }

    public void applyFriction(double dt) {
        double friction = 70.0 * dt;
        if (speed > 0) {
            speed = Math.max(0.0, speed - friction);
        } else if (speed < 0) {
            speed = Math.min(0.0, speed + friction);
        }
    }

    public void steerLeft(double dt) {
        if (!hasControl() || Math.abs(speed) < 5.0) {
            return;
        }
        double direction = (speed >= 0) ? -1.0 : 1.0;
        angle = (angle + direction * handling * dt) % 360.0;
    }

    public void steerRight(double dt) {
        if (!hasControl() || Math.abs(speed) < 5.0) {
            return;
        }
        double direction = (speed >= 0) ? 1.0 : -1.0;
        angle = (angle + direction * handling * dt) % 360.0;
    }

    public void update(double dt) {
        if (boostTimer > 0) {
            boostTimer = Math.max(0.0, boostTimer - dt);
        }

        if (controlLossTimer > 0) {
            controlLossTimer = Math.max(0.0, controlLossTimer - dt);
        }

        double currentMax = getEffectiveMaxSpeed();
        if (speed > currentMax) {
            speed = Math.max(currentMax, speed - acceleration * 2.5 * dt);
        }

        double radians = Math.toRadians(angle);
        x += Math.cos(radians) * speed * dt;
        y += Math.sin(radians) * speed * dt;
    }

    public void activateBoost(double duration) {
        this.controlLossTimer = 0.0;
        this.boostTimer = Math.max(this.boostTimer, duration);
        this.speed = Math.min(maxSpeed * 1.4, this.speed + acceleration * 0.35);
    }

    public void loseControl(double duration) {
        this.boostTimer = 0.0;
        this.controlLossTimer = Math.max(this.controlLossTimer, duration);
    }

    public void resetForRace(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.speed = 0.0;
        this.boostTimer = 0.0;
        this.controlLossTimer = 0.0;
    }

    public abstract void onCollision();

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getSpeed() {
        return speed;
    }

    public double getAngle() {
        return angle;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public boolean isBoosted() {
        return boostTimer > 0;
    }

    public boolean hasControl() {
        return controlLossTimer <= 0;
    }

    public void setPosition(double x, double y) {
    if (!Double.isFinite(x) || !Double.isFinite(y)) {
        throw new IllegalArgumentException(
            "Position coordinates must be finite numbers."
        );
    }

    this.x = x;
    this.y = y;
}

   public void setSpeed(double speed) {
    if (!Double.isFinite(speed)) {
        throw new IllegalArgumentException(
            "Speed must be a finite number."
        );
    }

    this.speed = Math.max(
        -maxSpeed * 0.5,
        Math.min(speed, maxSpeed * 1.4)
    );
}
}