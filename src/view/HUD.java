package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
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

    private final Label p1Telemetry = new Label(), p2Telemetry = new Label();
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
        playerOneSpeedBar = createSpeedBar("#62b7ff");

        VBox p1Card = buildPlayerCard(
            playerOneName,
            playerOneVehicle,
            playerOneLap,
            playerOneSpeedBar,
            playerOneSpeed,
            "#62b7ff",
            true
        );

        playerTwoName = new Label("PLAYER 2");
        playerTwoVehicle = new Label("Truck");
        playerTwoLap = new Label("0 / 3");
        playerTwoSpeed = new Label("0");
        playerTwoSpeedBar = createSpeedBar("#ff626b");

        VBox p2Card = buildPlayerCard(
            playerTwoName,
            playerTwoVehicle,
            playerTwoLap,
            playerTwoSpeedBar,
            playerTwoSpeed,
            "#ff626b",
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
            "-fx-font-size: 15px;" +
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

        Label telemetry = leftPlayer ? p1Telemetry : p2Telemetry;
        telemetry.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        VBox info = new VBox(3, headerRow, lapRow, speedRow, telemetry);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox body = new HBox(10);
        Node avatar = createDriverAvatar(accentHex, leftPlayer);
        if (leftPlayer) {
            body.getChildren().addAll(avatar, info);
        } else {
            body.getChildren().addAll(info, avatar);
        }
        body.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(body);
        card.setPrefWidth(286);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(7, 13, 7, 13));
        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #263341, #101721);" +
            "-fx-background-radius: 5;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 5;" +
            "-fx-border-width: 1.5;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web(accentHex, 0.45));
        shadow.setRadius(6);
        card.setEffect(shadow);

        return card;
    }

    private Node createDriverAvatar(String accentHex, boolean leftPlayer) {
        Canvas canvas = new Canvas(58, 58);
        GraphicsContext g = canvas.getGraphicsContext2D();
        Color accent = Color.web(accentHex);

        g.setFill(new RadialGradient(0, 0, 24, 22, 28, false, CycleMethod.NO_CYCLE,
                new Stop(0, accent.deriveColor(0, 1.0, 1.0, 0.40)),
                new Stop(1, Color.rgb(0, 0, 0, 0.0))));
        g.fillOval(0, 0, 58, 58);

        g.setFill(new LinearGradient(0, 0, 0, 58, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2e3c4d")),
                new Stop(1, Color.web("#111922"))));
        g.fillRoundRect(4, 4, 50, 50, 14, 14);
        g.setStroke(accent.deriveColor(0,1,1,0.9));
        g.setLineWidth(2);
        g.strokeRoundRect(4, 4, 50, 50, 14, 14);

        // shoulders and suit
        g.setFill(Color.web("#151d26"));
        g.fillRoundRect(15, 34, 28, 14, 8, 8);
        g.setFill(accent.deriveColor(0,1,1,0.85));
        g.fillRect(leftPlayer ? 30 : 20, 36, 10, 6);
        g.fillRect(leftPlayer ? 18 : 28, 42, 12, 4);

        // helmet
        g.setFill(new LinearGradient(0, 12, 0, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f0f4f8")),
                new Stop(1, Color.web("#a9b6c5"))));
        g.fillOval(16, 11, 26, 24);
        g.setFill(Color.web("#c1cfdb"));
        g.fillOval(18, 13, 22, 20);
        g.setFill(new LinearGradient(0, 0, 18, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0c1420")),
                new Stop(1, accent.deriveColor(0,1,1,0.75))));
        g.fillRoundRect(leftPlayer ? 21 : 18, 18, 18, 8, 4, 4);
        g.setStroke(Color.web("#ffffff", 0.45));
        g.strokeRoundRect(leftPlayer ? 21 : 18, 18, 18, 8, 4, 4);
        g.setStroke(accent.deriveColor(0,1,1,0.85));
        g.strokeLine(22, 14, 37, 14);
        g.strokeLine(15, 31, 43, 31);

        StackPane wrapper = new StackPane(canvas);
        wrapper.setPrefSize(58, 58);
        return wrapper;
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
            "-fx-font-size: 24px;" +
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
        capsule.setPrefWidth(178);
        capsule.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        capsule.setPadding(new Insets(6, 18, 6, 18));
        capsule.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #283441, #101721);" +
            "-fx-background-radius: 5;" +
            "-fx-border-color: linear-gradient(to right, #0d47a1, #ff1744);" +
            "-fx-border-radius: 5;" +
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
        bar.setPrefWidth(136);
        bar.setPrefHeight(9);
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
        vehicleLabel.setText(VehicleSkin.label(v));
        lapLabel.setText(completedLaps + " / " + totalLaps);

        double absSpeed = Math.abs(v.getSpeed());
        double ratio = (v.getMaxSpeed() > 0) ? Math.min(1.0, absSpeed / v.getMaxSpeed()) : 0.0;
        speedBar.setProgress(ratio);
        speedLabel.setText(String.format("%.0f", absSpeed));
        double[] limits = v instanceof model.Truck ? new double[]{.18,.39,.67,1.50} : v instanceof model.Bike ? new double[]{.15,.31,.49,.69,.91,1.50} : new double[]{.19,.36,.54,.75,1.05,1.50}; int gear=0;
        double engineRatio=v.getMaxSpeed()>0?absSpeed/v.getMaxSpeed():0;
        while(gear<limits.length-1 && engineRatio>limits[gear]) gear++;
        double floor=gear==0?0:limits[gear-1];
        int rpm=(int)(1000+6500*Math.min(1,Math.max(0,(engineRatio-floor)/(limits[gear]-floor))));
        Label telemetry=nameLabel==playerOneName?p1Telemetry:p2Telemetry;
        telemetry.setText(String.format("GEAR %s  |  RPM %04d  |  %s", v.getSpeed()<0?"R":String.valueOf(gear+1),rpm,v.isBoosted()?"NITRO ON":"NITRO STBY"));
    }
}
