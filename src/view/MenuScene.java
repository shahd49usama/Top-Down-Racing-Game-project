/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author DELL
 */

import app.MainApp;
import model.Vehicle;
import model.SportsCar;
import model.Truck;
import model.Bike;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

public class MenuScene {

    private Scene scene;

    private ComboBox<String> playerOneVehicle;
    private ComboBox<String> playerTwoVehicle;
    private ComboBox<Integer> lapSelection;

    private Button startButton;

    private Label playerOneStats;
    private Label playerTwoStats;

    private MainApp app;

    public MenuScene(MainApp app) {

        this.app = app;

        // Main title
        Label title = new Label("TOP-DOWN RACING GAME");
        title.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label subtitle = new Label("Choose your vehicles and get ready to race!");
        subtitle.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-text-fill: lightgray;"
        );

        // Player 1 selection
        Label playerOneLabel = new Label("PLAYER 1");
        playerOneLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        playerOneVehicle = new ComboBox<>();
        playerOneVehicle.getItems().addAll(
            "Sports Car", "Truck", "Bike"
        );
        playerOneVehicle.setValue("Sports Car");
        playerOneVehicle.setPrefWidth(180);

        playerOneStats = new Label();
        playerOneStats.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: lightgray;"
        );

        VBox playerOneBox = new VBox(15);
        playerOneBox.setAlignment(Pos.CENTER);
        playerOneBox.setPadding(new Insets(25));
        playerOneBox.setPrefWidth(300);
        playerOneBox.setStyle(
            "-fx-background-color: #303030;" +
            "-fx-background-radius: 15;"
        );

        playerOneBox.getChildren().addAll(
            playerOneLabel,
            new Label("Select your vehicle:"),
            playerOneVehicle,
            playerOneStats
        );

        // Player 2 selection
        Label playerTwoLabel = new Label("PLAYER 2");
        playerTwoLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        playerTwoVehicle = new ComboBox<>();
        playerTwoVehicle.getItems().addAll(
            "Sports Car", "Truck", "Bike"
        );
        playerTwoVehicle.setValue("Truck");
        playerTwoVehicle.setPrefWidth(180);

        playerTwoStats = new Label();
        playerTwoStats.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: lightgray;"
        );

        VBox playerTwoBox = new VBox(15);
        playerTwoBox.setAlignment(Pos.CENTER);
        playerTwoBox.setPadding(new Insets(25));
        playerTwoBox.setPrefWidth(300);
        playerTwoBox.setStyle(
            "-fx-background-color: #303030;" +
            "-fx-background-radius: 15;"
        );

        playerTwoBox.getChildren().addAll(
            playerTwoLabel,
            new Label("Select your vehicle:"),
            playerTwoVehicle,
            playerTwoStats
        );

        // Display vehicle information
        updateVehicleStats();

        playerOneVehicle.setOnAction(e -> updateVehicleStats());
        playerTwoVehicle.setOnAction(e -> updateVehicleStats());

        // Lap selection
        Label lapLabel = new Label("Number of Laps:");
        lapLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-text-fill: white;"
        );

        lapSelection = new ComboBox<>();
        lapSelection.getItems().addAll(1, 2, 3, 4, 5);
        lapSelection.setValue(3);
        lapSelection.setPrefWidth(100);

        HBox lapBox = new HBox(15);
        lapBox.setAlignment(Pos.CENTER);
        lapBox.getChildren().addAll(lapLabel, lapSelection);

        // Start button
        startButton = new Button("START RACE");
        startButton.setPrefWidth(200);
        startButton.setPrefHeight(45);
        startButton.setStyle(
            "-fx-background-color: #e63946;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;"
        );

        startButton.setOnAction(e -> handleStartRace());

        // Main layout
        HBox playersBox = new HBox(30);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.getChildren().addAll(playerOneBox, playerTwoBox);

        VBox mainLayout = new VBox(30);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30));
        mainLayout.getChildren().addAll(
            title,
            subtitle,
            playersBox,
            lapBox,
            startButton
        );

        mainLayout.setStyle("-fx-background-color: #181818;");

        scene = new Scene(mainLayout, 900, 600);
    }

    // Create the selected vehicle
    private Vehicle createVehicle(String type) {

        if (type.equals("Sports Car")) {
            return new SportsCar();
        }
        else if (type.equals("Truck")) {
            return new Truck();
        }
        else if (type.equals("Bike")) {
            return new Bike();
        }

        return null;
    }

    // Update the information when a player changes their vehicle
    private void updateVehicleStats() {

        String vehicleOne = playerOneVehicle.getValue();
        String vehicleTwo = playerTwoVehicle.getValue();

        playerOneStats.setText(getVehicleStats(vehicleOne));
        playerTwoStats.setText(getVehicleStats(vehicleTwo));
    }

    // Show the vehicle performance levels
   private String getVehicleStats(String type) {

    Vehicle vehicle = createVehicle(type);

    if (vehicle == null) {
        return "";
    }

    return "Max Speed: " + vehicle.getMaxSpeed() +
           "\nAcceleration: " + vehicle.getAcceleration() +
           "\nHandling: " + vehicle.getHandling();
}

    // Start the race using the selected options
    private void handleStartRace() {

        Vehicle v1 = createVehicle(playerOneVehicle.getValue());
        Vehicle v2 = createVehicle(playerTwoVehicle.getValue());

        int laps = lapSelection.getValue();

        if (v1 != null && v2 != null) {
            app.startRace(v1, v2, laps);
        }
    }

    public Scene getScene() {
        return scene;
    }
}
    

