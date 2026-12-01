/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public class Boost extends TrackObject {

    private double duration;

    public Boost(double x, double y, double radius, double duration) {
        super(x, y, radius);
        this.duration = duration;
    }

    @Override
    public void applyEffect(Vehicle v) {
        if (!isActive() || v == null) {
            return;
        }
        v.activateBoost(duration);
        setActive(false);
    }
}
