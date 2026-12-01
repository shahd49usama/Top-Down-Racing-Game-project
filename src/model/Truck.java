/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 250.0, 150.0, 120.0);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.80);
    }
}