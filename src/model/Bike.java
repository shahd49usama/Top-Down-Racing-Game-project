/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 310.0, 270.0, 230.0);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.35);
    }
}