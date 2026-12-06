/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import model.GameManager;
import model.Player;
import model.Vehicle;

public class HUD {

    private final BorderPane root;

    private final Label playerOneName;
    private final Label playerOneVehicle;
    private final Label playerOneLap;
    private final Label playerOneSpeed;
    private final ProgressBar playerOneSpeedBar;

    private final Label playerTwoName;
    private final Label playerTwoVehicle;
    private final Label playerTwoLap;
    private final Label playerTwoSpeed;
    private final ProgressBar playerTwoSpeedBar;

    private final Label raceTimer;
    private final Label statusLabel;

    public HUD() {
        root = new BorderPane();
        root.setPrefWidth(1252.0);
        root.setPickOnBounds(false);

        playerOneName = new Label("PLAYER 1");
        playerOneVehicle = new Label("SportsCar");
        playerOneLap = new Label("0 / 3");
        playerOneSpeed = new Label("0");
        playerOneSpeedBar = createSpeedBar("#1565c0");

        VBox p1Card = buildPlayerCard(
            playerOneName,
            playerOneVehicle,
            playerOneLap,
            playerOneSpeedBar,
            playerOneSpeed,
            "#1565c0",
            true
        );

        playerTwoName = new Label("PLAYER 2");
        playerTwoVehicle = new Label("Truck");
        playerTwoLap = new Label("0 / 3");
        playerTwoSpeed = new Label("0");
        playerTwoSpeedBar = createSpeedBar("#ff1744");

        VBox p2Card = buildPlayerCard(
            playerTwoName,
            playerTwoVehicle,
            playerTwoLap,
            playerTwoSpeedBar,
            playerTwoSpeed,
            "#ff1744",
            false
        );

        raceTimer = new Label("00:00");
        statusLabel = new Label("GET READY");
        VBox centerCapsule = buildCenterCapsule();

        root.setLeft(p1Card);
        root.setCenter(centerCapsule);
        root.setRight(p2Card);

        BorderPane.setAlignment(p1Card, Pos.TOP_LEFT);
        BorderPane.setAlignment(centerCapsule, Pos.TOP_CENTER);
        BorderPane.setAlignment(p2Card, Pos.TOP_RIGHT);
    }

    private VBox buildPlayerCard(
        Label nameLabel,
        Label vehicleLabel,
        Label lapValueLabel,
        ProgressBar speedBar,
        Label speedValueLabel,
        String accentHex,
        boolean leftPlayer
    ) {
        nameLabel.setStyle(
            "-fx-text-fill: " + accentHex + ";" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 1px;"
        );

        vehicleLabel.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.08);" +
            "-fx-text-fill: #eceff1;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 2 7 2 7;" +
            "-fx-background-radius: 6;"
        );

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        HBox headerRow = leftPlayer
            ? new HBox(6, nameLabel, topSpacer, vehicleLabel)
            : new HBox(6, vehicleLabel, topSpacer, nameLabel);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label lapTitle = new Label("LAPS");
        lapTitle.setStyle(
            "-fx-text-fill: #90a4ae;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 1px;"
        );

        lapValueLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        Region lapSpacer = new Region();
        HBox.setHgrow(lapSpacer, Priority.ALWAYS);

        HBox lapRow = leftPlayer
            ? new HBox(6, lapTitle, lapSpacer, lapValueLabel)
            : new HBox(6, lapValueLabel, lapSpacer, lapTitle);
        lapRow.setAlignment(Pos.CENTER_LEFT);

        Label speedTitle = new Label("SPD");
        speedTitle.setStyle(
            "-fx-text-fill: #90a4ae;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        speedValueLabel.setPrefWidth(34);
        speedValueLabel.setAlignment(leftPlayer ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        speedValueLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        HBox speedRow = leftPlayer
            ? new HBox(6, speedTitle, speedBar, speedValueLabel)
            : new HBox(6, speedValueLabel, speedBar, speedTitle);
        speedRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(4, headerRow, lapRow, speedRow);
        card.setPrefWidth(218);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(7, 13, 7, 13));
        card.setStyle(
            "-fx-background-color: rgba(10, 15, 26, 0.90);" +
            "-fx-background-radius: 13;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 13;" +
            "-fx-border-width: 1.5;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web(accentHex, 0.45));
        shadow.setRadius(14);
        card.setEffect(shadow);

        return card;
    }

    private VBox buildCenterCapsule() {
        Label timeHeader = new Label("RACE TIME");
        timeHeader.setStyle(
            "-fx-text-fill: #3b82f6;" +
            "-fx-font-size: 9px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 1.5px;"
        );

        raceTimer.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        statusLabel.setStyle(
            "-fx-text-fill: #2563eb;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 1px;"
        );

        VBox capsule = new VBox(1, timeHeader, raceTimer, statusLabel);
        capsule.setAlignment(Pos.CENTER);
        capsule.setPrefWidth(148);
        capsule.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        capsule.setPadding(new Insets(6, 18, 6, 18));
        capsule.setStyle(
            "-fx-background-color: rgba(10, 15, 26, 0.92);" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: linear-gradient(to right, #0d47a1, #ff1744);" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1.5;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.55));
        shadow.setRadius(12);
        capsule.setEffect(shadow);

        return capsule;
    }

    private ProgressBar createSpeedBar(String accentHex) {
        ProgressBar bar = new ProgressBar(0.0);
        bar.setPrefWidth(108);
        bar.setPrefHeight(7);
        bar.setStyle(
            "-fx-accent: " + accentHex + ";" +
            "-fx-control-inner-background: #1e283b;" +
            "-fx-background-radius: 4;"
        );
        return bar;
    }

    public Node getNode() {
        return root;
    }

    public void update(GameManager gameManager) {
        if (gameManager == null) {
            return;
        }

        int totalLaps = gameManager.getTotalLaps();
        updatePlayerInfo(
            gameManager.getPlayerOne(),
            totalLaps,
            playerOneName,
            playerOneVehicle,
            playerOneLap,
            playerOneSpeedBar,
            playerOneSpeed
        );

        updatePlayerInfo(
            gameManager.getPlayerTwo(),
            totalLaps,
            playerTwoName,
            playerTwoVehicle,
            playerTwoLap,
            playerTwoSpeedBar,
            playerTwoSpeed
        );

        int totalSeconds = (int) gameManager.getElapsedTime();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        raceTimer.setText(String.format("%02d:%02d", minutes, seconds));

        if (gameManager.isRaceFinished()) {
            statusLabel.setText("FINISHED");
            statusLabel.setStyle("-fx-text-fill: #ff5252; -fx-font-size: 10px; -fx-font-weight: bold;");
        } else if (!gameManager.isRaceStarted()) {
            int remaining = (int) Math.ceil(gameManager.getCountdownRemaining());
            statusLabel.setText(remaining > 0 ? "STARTS IN " + remaining : "GET READY");
            statusLabel.setStyle("-fx-text-fill: #ff5252; -fx-font-size: 10px; -fx-font-weight: bold;");
        } else {
            statusLabel.setText("● LIVE RACE");
            statusLabel.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 10px; -fx-font-weight: bold;");
        }
    }

    private void updatePlayerInfo(
        Player player,
        int totalLaps,
        Label nameLabel,
        Label vehicleLabel,
        Label lapLabel,
        ProgressBar speedBar,
        Label speedLabel
    ) {
        if (player == null || player.getVehicle() == null) {
            return;
        }

        Vehicle v = player.getVehicle();
        int completedLaps = player.isFinished()
                ? totalLaps
                : Math.max(0, player.getCurrentLap() - 1);

        nameLabel.setText(player.getName().toUpperCase());
        vehicleLabel.setText(v.getName());
        lapLabel.setText(completedLaps + " / " + totalLaps);

        double absSpeed = Math.abs(v.getSpeed());
        double ratio = (v.getMaxSpeed() > 0) ? Math.min(1.0, absSpeed / v.getMaxSpeed()) : 0.0;
        speedBar.setProgress(ratio);
        speedLabel.setText(String.format("%.0f", absSpeed));
    }
}