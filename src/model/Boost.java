/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Boost extends TrackObject {

    private double boostDuration;

    public Boost(double x, double y, double radius, double boostDuration) {
        super(x, y, radius);
        this.boostDuration = boostDuration;
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!active || v == null) {
            return;
        }
        v.activateBoost(boostDuration);
    }

    public double getBoostDuration() {
        return boostDuration;
    }
}