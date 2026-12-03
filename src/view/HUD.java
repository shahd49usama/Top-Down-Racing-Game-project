/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author shahd
 */
    

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import model.Player;
import model.GameManager;

public class HUD {

    private VBox root;

    private Label playerOneName;
    private Label playerOneVehicle;
    private Label playerOneLap;
    private Label playerOneSpeed;

    private Label playerTwoName;
    private Label playerTwoVehicle;
    private Label playerTwoLap;
    private Label playerTwoSpeed;

    private Label raceTimer;
    private Label countdownLabel;

    // Constructor
    public HUD() {

        root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);

        root.setStyle(
            "-fx-background-color: rgba(0,0,0,0.8);" +
            "-fx-background-radius: 12;"
        );

        // Player 1 information
        playerOneName = new Label("Player 1");
        playerOneVehicle = new Label("Vehicle: -");
        playerOneLap = new Label("Lap: 0");
        playerOneSpeed = new Label("Speed: 0");

        // Player 2 information
        playerTwoName = new Label("Player 2");
        playerTwoVehicle = new Label("Vehicle: -");
        playerTwoLap = new Label("Lap: 0");
        playerTwoSpeed = new Label("Speed: 0");

        // Race information
        raceTimer = new Label("Time: 00:00");
        countdownLabel = new Label("Get Ready!");

        // Style labels
        playerOneName.setStyle("-fx-text-fill: #4da6ff; -fx-font-size: 16px; -fx-font-weight: bold;");
        playerTwoName.setStyle("-fx-text-fill: #4da6ff; -fx-font-size: 16px; -fx-font-weight: bold;");

        playerOneVehicle.setStyle("-fx-text-fill: white;");
        playerOneLap.setStyle("-fx-text-fill: white;");
        playerOneSpeed.setStyle("-fx-text-fill: white;");

        playerTwoVehicle.setStyle("-fx-text-fill: white;");
        playerTwoLap.setStyle("-fx-text-fill: white;");
        playerTwoSpeed.setStyle("-fx-text-fill: white;");

        raceTimer.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        countdownLabel.setStyle("-fx-text-fill: orange; -fx-font-size: 20px; -fx-font-weight: bold;");

        // Player 1 box
        VBox playerOneBox = new VBox(5);
        playerOneBox.getChildren().addAll(
            playerOneName,
            playerOneVehicle,
            playerOneLap,
            playerOneSpeed
        );

        // Player 2 box
        VBox playerTwoBox = new VBox(5);
        playerTwoBox.getChildren().addAll(
            playerTwoName,
            playerTwoVehicle,
            playerTwoLap,
            playerTwoSpeed
        );

        // Put both players side by side
        HBox playersBox = new HBox(40);
        playersBox.setAlignment(Pos.CENTER);

        playersBox.getChildren().addAll(
            playerOneBox,
            playerTwoBox
        );

        // Add everything to the main HUD
        root.getChildren().addAll(
            playersBox,
            raceTimer,
            countdownLabel
        );
    }

    // Return the HUD to be displayed on the screen
    public Node getNode() {
        return root;
    }

    // Update HUD information during the race
    public void update(GameManager gameManager) {

        if (gameManager == null) {
            return;
        }

        Player p1 = gameManager.getPlayerOne();
        Player p2 = gameManager.getPlayerTwo();

        // Update Player 1
        updatePlayerInfo(
            p1,
            playerOneName,
            playerOneVehicle,
            playerOneLap,
            playerOneSpeed
        );

        // Update Player 2
        updatePlayerInfo(
            p2,
            playerTwoName,
            playerTwoVehicle,
            playerTwoLap,
            playerTwoSpeed
        );

        // Update race timer
        int totalSeconds = (int) gameManager.getElapsedTime();

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        raceTimer.setText(
            String.format("Time: %02d:%02d", minutes, seconds)
        );

        // Update countdown
        if (!gameManager.isRaceStarted()) {

            int remaining = (int) Math.ceil(
                gameManager.getCountdownRemaining()
            );

            if (remaining > 0) {
                countdownLabel.setText(
                    "Starting in: " + remaining
                );
            } else {
                countdownLabel.setText("Get Ready!");
            }

        } else {
            countdownLabel.setText("GO!");
        }
    }

    // Update one player's information
    private void updatePlayerInfo(
        Player player,
        Label nameLabel,
        Label vehicleLabel,
        Label lapLabel,
        Label speedLabel
    ) {

        if (player == null || player.getVehicle() == null) {
            return;
        }

        nameLabel.setText(player.getPlayerName());

        vehicleLabel.setText(
            "Vehicle: " + player.getVehicle().getName()
        );

        lapLabel.setText(
            "Lap: " + player.getCurrentLap()
        );

        speedLabel.setText(
            "Speed: " + String.format("%.1f", player.getVehicle().getSpeed())
        );
    }
}

    

