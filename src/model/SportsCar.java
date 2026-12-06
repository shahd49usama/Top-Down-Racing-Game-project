/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author DELL
 */
public class SportsCar extends Vehicle {

    public SportsCar() {
        super("SportsCar", 340.0, 275.0, 165.0);
    }

    @Override
    public void onCollision() {
        setSpeed(getSpeed() * 0.65);
        loseControl(0.45);
    }
}