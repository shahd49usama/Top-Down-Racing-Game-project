/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import app.MainApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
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
import javafx.scene.shape.ArcType;
import model.Bike;
import model.SportsCar;
import model.Truck;
import model.Vehicle;

public class MenuScene {

    private static final double WIDTH = 1280.0;
    private static final double HEIGHT = 720.0;

    private final MainApp app;
    private final Scene scene;

    private ComboBox<String> playerOneVehicle;
    private ComboBox<String> playerTwoVehicle;
    private ComboBox<Integer> lapSelection;

    private Canvas playerOnePreview;
    private Canvas playerTwoPreview;

    private ProgressBar p1SpeedBar;
    private ProgressBar p1AccelBar;
    private ProgressBar p1HandlingBar;
    private Label p1SpeedVal;
    private Label p1AccelVal;
    private Label p1HandlingVal;

    private ProgressBar p2SpeedBar;
    private ProgressBar p2AccelBar;
    private ProgressBar p2HandlingBar;
    private Label p2SpeedVal;
    private Label p2AccelVal;
    private Label p2HandlingVal;

    public MenuScene(MainApp app) {
        this.app = app;

        Label title = new Label("TOP-DOWN RACING");
        title.setStyle(
            "-fx-font-size: 40px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;" +
            "-fx-letter-spacing: 3px;"
        );

        DropShadow outerGlow = new DropShadow();
        outerGlow.setColor(Color.web("#1565c0", 0.95));
        outerGlow.setRadius(45);
        outerGlow.setSpread(0.28);

        DropShadow innerGlow = new DropShadow();
        innerGlow.setColor(Color.web("#2563eb", 1.0));
        innerGlow.setRadius(15);
        innerGlow.setSpread(0.45);
        innerGlow.setInput(outerGlow);

        title.setEffect(innerGlow);

        Label subtitle = new Label("NEON NIGHT CIRCUIT  •  SELECT YOUR VEHICLE");
        subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ff5252;" +
            "-fx-letter-spacing: 2px;"
        );

        VBox headerBox = new VBox(5, title, subtitle);
        headerBox.setAlignment(Pos.CENTER);

        playerOneVehicle = createStyledVehicleCombo("Sports Car");
        playerOnePreview = new Canvas(360, 110);
        p1SpeedBar = createStatBar("#1565c0");
        p1AccelBar = createStatBar("#1565c0");
        p1HandlingBar = createStatBar("#1565c0");
        p1SpeedVal = createStatValueLabel();
        p1AccelVal = createStatValueLabel();
        p1HandlingVal = createStatValueLabel();

        VBox playerOneCard = buildPlayerCard(
            "PLAYER 1",
            "W A S D",
            "#1565c0",
            playerOnePreview,
            playerOneVehicle,
            p1SpeedBar, p1SpeedVal,
            p1AccelBar, p1AccelVal,
            p1HandlingBar, p1HandlingVal
        );

        playerTwoVehicle = createStyledVehicleCombo("Truck");
        playerTwoPreview = new Canvas(360, 110);
        p2SpeedBar = createStatBar("#ff1744");
        p2AccelBar = createStatBar("#ff1744");
        p2HandlingBar = createStatBar("#ff1744");
        p2SpeedVal = createStatValueLabel();
        p2AccelVal = createStatValueLabel();
        p2HandlingVal = createStatValueLabel();

        VBox playerTwoCard = buildPlayerCard(
            "PLAYER 2",
            "ARROWS",
            "#ff1744",
            playerTwoPreview,
            playerTwoVehicle,
            p2SpeedBar, p2SpeedVal,
            p2AccelBar, p2AccelVal,
            p2HandlingBar, p2HandlingVal
        );

        HBox cardsRow = new HBox(48, playerOneCard, playerTwoCard);
        cardsRow.setAlignment(Pos.CENTER);

        Label lapLabel = new Label("NUMBER OF LAPS");
        lapLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #3b82f6;" +
            "-fx-letter-spacing: 1.5px;"
        );

        lapSelection = new ComboBox<>();
        lapSelection.getItems().addAll(1, 2, 3, 4, 5);
        lapSelection.setValue(3);
        lapSelection.setPrefWidth(100);
        styleDarkComboBox(lapSelection, "#0d47a1");

        HBox lapBox = new HBox(14, lapLabel, lapSelection);
        lapBox.setAlignment(Pos.CENTER);
        lapBox.setPadding(new Insets(9, 24, 9, 24));
        lapBox.setMaxWidth(Region.USE_PREF_SIZE);
        lapBox.setStyle(
            "-fx-background-color: rgba(20, 28, 42, 0.9);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: linear-gradient(to right, #0d47a1, #ff1744);" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1.5;"
        );

        Button startButton = new Button("START RACE");
        startButton.setPrefWidth(260);
        startButton.setPrefHeight(50);
        String baseBtnStyle =
            "-fx-background-color: linear-gradient(to right, #0d47a1, #d50000);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px;" +
            "-fx-background-radius: 12;" +
            "-fx-cursor: hand;";
        String hoverBtnStyle =
            "-fx-background-color: linear-gradient(to right, #1565c0, #ff1744);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px;" +
            "-fx-background-radius: 12;" +
            "-fx-cursor: hand;";
        startButton.setStyle(baseBtnStyle);

        DropShadow btnGlow = new DropShadow();
        btnGlow.setColor(Color.web("#0d47a1", 0.70));
        btnGlow.setRadius(18);
        startButton.setEffect(btnGlow);

        startButton.setOnMouseEntered(e -> startButton.setStyle(hoverBtnStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(baseBtnStyle));
        startButton.setOnAction(e -> handleStartRace());

        updateAllSelections();
        playerOneVehicle.setOnAction(e -> updateAllSelections());
        playerTwoVehicle.setOnAction(e -> updateAllSelections());

        VBox mainLayout = new VBox(22);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(24, 40, 24, 40));
        mainLayout.setStyle(
            "-fx-background-color: radial-gradient(center 50% 45%, radius 75%, #111b30, #070a12);"
        );
        mainLayout.getChildren().addAll(
            headerBox,
            cardsRow,
            lapBox,
            startButton
        );

        this.scene = new Scene(mainLayout, WIDTH, HEIGHT);
    }

    private VBox buildPlayerCard(
        String playerTitle,
        String keysText,
        String accentHex,
        Canvas previewCanvas,
        ComboBox<String> vehicleCombo,
        ProgressBar speedBar, Label speedVal,
        ProgressBar accelBar, Label accelVal,
        ProgressBar handlingBar, Label handlingVal
    ) {
        Label nameLabel = new Label(playerTitle);
        nameLabel.setStyle(
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + accentHex + ";" +
            "-fx-letter-spacing: 1.5px;"
        );

        Label keysBadge = new Label(keysText);
        keysBadge.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.08);" +
            "-fx-text-fill: #cfd8dc;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 4 10 4 10;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(10, nameLabel, spacer, keysBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        StackPane previewFrame = new StackPane(previewCanvas);
        previewFrame.setStyle(
            "-fx-background-color: #161c28;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1.5;"
        );

        VBox statsBox = new VBox(9,
            createStatRow("TOP SPEED", speedBar, speedVal),
            createStatRow("ACCELERATION", accelBar, accelVal),
            createStatRow("HANDLING", handlingBar, handlingVal)
        );

        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 26, 20, 26));
        card.setPrefWidth(420);
        card.setStyle(
            "-fx-background-color: rgba(14, 20, 34, 0.94);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 2;"
        );

        DropShadow cardShadow = new DropShadow();
        cardShadow.setColor(Color.web(accentHex, 0.35));
        cardShadow.setRadius(20);
        card.setEffect(cardShadow);

        card.getChildren().addAll(
            topRow,
            previewFrame,
            vehicleCombo,
            statsBox
        );

        return card;
    }

    private HBox createStatRow(String labelText, ProgressBar bar, Label valueLabel) {
        Label title = new Label(labelText);
        title.setPrefWidth(115);
        title.setStyle(
            "-fx-text-fill: #b0bec5;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        HBox row = new HBox(12, title, bar, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private ProgressBar createStatBar(String accentHex) {
        ProgressBar bar = new ProgressBar(0.5);
        bar.setPrefWidth(185);
        bar.setPrefHeight(10);
        bar.setStyle(
            "-fx-accent: " + accentHex + ";" +
            "-fx-control-inner-background: #232d42;" +
            "-fx-background-radius: 6;"
        );
        return bar;
    }

    private Label createStatValueLabel() {
        Label val = new Label("0");
        val.setPrefWidth(40);
        val.setAlignment(Pos.CENTER_RIGHT);
        val.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );
        return val;
    }

    private ComboBox<String> createStyledVehicleCombo(String defaultValue) {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("Sports Car", "Truck", "Bike");
        combo.setValue(defaultValue);
        combo.setPrefWidth(364);
        styleDarkComboBox(combo, "#455a64");
        return combo;
    }

    private <T> void styleDarkComboBox(ComboBox<T> combo, String borderHex) {
        combo.setStyle(
            "-fx-background-color: #1e2738;" +
            "-fx-border-color: " + borderHex + ";" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        combo.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: white; -fx-background-color: transparent; -fx-font-weight: bold;");
                }
            }
        });

        combo.setCellFactory(lv -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: white; -fx-background-color: #1e2738; -fx-padding: 6 12 6 12;");
                }
            }
        });
    }

    private void updateAllSelections() {
        Vehicle v1 = createVehicle(playerOneVehicle.getValue());
        Vehicle v2 = createVehicle(playerTwoVehicle.getValue());

        if (v1 != null) {
            updateStatsUI(v1, p1SpeedBar, p1SpeedVal, p1AccelBar, p1AccelVal, p1HandlingBar, p1HandlingVal);
            drawVehiclePreview(playerOnePreview, v1, Color.web("#0d47a1"), Color.web("#3b82f6"), Color.web("#1565c0"));
        }

        if (v2 != null) {
            updateStatsUI(v2, p2SpeedBar, p2SpeedVal, p2AccelBar, p2AccelVal, p2HandlingBar, p2HandlingVal);
            drawVehiclePreview(playerTwoPreview, v2, Color.web("#ff1744"), Color.web("#ff8a80"), Color.web("#ff1744"));
        }
    }

    private void updateStatsUI(
        Vehicle v,
        ProgressBar speedBar, Label speedVal,
        ProgressBar accelBar, Label accelVal,
        ProgressBar handlingBar, Label handlingVal
    ) {
        speedBar.setProgress(Math.min(1.0, v.getMaxSpeed() / 380.0));
        accelBar.setProgress(Math.min(1.0, v.getAcceleration() / 320.0));
        handlingBar.setProgress(Math.min(1.0, v.getHandling() / 240.0));

        speedVal.setText(String.format("%.0f", v.getMaxSpeed()));
        accelVal.setText(String.format("%.0f", v.getAcceleration()));
        handlingVal.setText(String.format("%.0f", v.getHandling()));
    }

    private void drawVehiclePreview(Canvas canvas, Vehicle v, Color bodyColor, Color lightColor, Color neonAccent) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        gc.clearRect(0, 0, w, h);

        gc.setFill(Color.web("#1d2432"));
        gc.fillRoundRect(0, 0, w, h, 18, 18);

        gc.setStroke(neonAccent.deriveColor(0, 1, 1, 0.45));
        gc.setLineWidth(5.0);
        gc.strokeLine(12, 10, w - 12, 10);
        gc.strokeLine(12, h - 10, w - 12, h - 10);

        gc.setStroke(neonAccent);
        gc.setLineWidth(2.0);
        gc.strokeLine(12, 10, w - 12, 10);
        gc.strokeLine(12, h - 10, w - 12, h - 10);

        gc.setStroke(Color.web("#455a64"));
        gc.setLineWidth(2.0);
        gc.setLineDashes(14, 12);
        gc.strokeLine(16, h / 2.0, w - 16, h / 2.0);
        gc.setLineDashes(0);

        gc.save();
        gc.translate(w * 0.42, h * 0.5);
        gc.scale(2.25, 2.25);

        RadialGradient underglow = new RadialGradient(
                0, 0, 0, 0, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.45)),
                new Stop(0.65, bodyColor.deriveColor(0, 1, 1, 0.24)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(underglow);
        gc.fillOval(-34, -22, 68, 44);

        LinearGradient beam = new LinearGradient(
                18, 0, 82, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.60)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(beam);
        gc.fillPolygon(
                new double[]{18, 82, 82, 18},
                new double[]{-8, -22, 22, 8},
                4
        );

        if (v instanceof Bike) {
            drawSuperBike(gc, bodyColor);
        } else if (v instanceof Truck) {
            drawRacingTruck(gc, bodyColor);
        } else {
            drawSportsCar(gc, bodyColor);
        }

        gc.restore();
    }

    private void drawSportsCar(GraphicsContext gc, Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.52));
        gc.fillRoundRect(-23, -10.5, 46, 23, 10, 10);

        gc.setStroke(Color.web("#455a64"));
        gc.setLineWidth(1.6);
        gc.strokeLine(-12, -5.5, -12, -11.5);
        gc.strokeLine(-12, 5.5, -12, 11.5);
        gc.strokeLine(9, -4.0, 11, -11.0);
        gc.strokeLine(9, 4.0, 11, 11.0);
        gc.strokeLine(12, -3.5, 11, -11.0);
        gc.strokeLine(12, 3.5, 11, 11.0);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-17.5, -14.2, 9.5, 4.4, 2, 2);
        gc.fillRoundRect(-17.5, 9.8, 9.5, 4.4, 2, 2);
        gc.fillRoundRect(7.0, -13.6, 8.2, 4.0, 2, 2);
        gc.fillRoundRect(7.0, 9.6, 8.2, 4.0, 2, 2);

        gc.setStroke(bodyColor.brighter());
        gc.setLineWidth(1.0);
        gc.strokeLine(-15.5, -12.0, -10.0, -12.0);
        gc.strokeLine(-15.5, 12.0, -10.0, 12.0);
        gc.strokeLine(8.8, -11.6, 13.4, -11.6);
        gc.strokeLine(8.8, 11.6, 13.4, 11.6);

        gc.setFill(Color.web("#1c242e"));
        gc.fillPolygon(
                new double[]{17.0, 23.5, 23.5, 17.0},
                new double[]{-13.0, -9.5, 9.5, 13.0},
                4
        );
        gc.setFill(bodyColor.brighter());
        gc.fillPolygon(
                new double[]{18.5, 22.8, 22.8, 18.5},
                new double[]{-12.2, -9.2, 9.2, 12.2},
                4
        );
        gc.setFill(Color.WHITE);
        gc.fillRect(16.8, -13.6, 7.0, 1.4);
        gc.fillRect(16.8, 12.2, 7.0, 1.4);

        LinearGradient bodyGrad = new LinearGradient(
                0, -10, 0, 10, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.45, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(bodyGrad);
        gc.fillPolygon(
                new double[]{-18.5, -7.0, 3.0, 6.0, 6.0, 3.0, -7.0, -18.5},
                new double[]{-3.2, -9.8, -9.2, -5.2, 5.2, 9.2, 9.8, 3.2},
                8
        );
        gc.fillPolygon(
                new double[]{3.0, 21.5, 21.5, 3.0},
                new double[]{-5.2, -2.0, 2.0, 5.2},
                4
        );

        gc.setStroke(Color.web("#0a0e17", 0.55));
        gc.setLineWidth(0.9);
        gc.strokeLine(-6.5, -9.4, -6.5, 9.4);
        gc.strokeLine(3.2, -5.0, 3.2, 5.0);

        gc.setFill(Color.web("#0b0f17"));
        gc.fillOval(2.2, -8.8, 2.8, 3.4);
        gc.fillOval(2.2, 5.4, 2.8, 3.4);

        gc.setFill(Color.web("#ffffff", 0.92));
        gc.fillPolygon(
                new double[]{-16.0, 20.5, 20.5, -16.0},
                new double[]{-1.1, -0.7, 0.7, 1.1},
                4
        );
        gc.fillRect(-5.0, -8.2, 6.5, 1.3);
        gc.fillRect(-5.0, 6.9, 6.5, 1.3);

        gc.setFill(Color.web("#0d1117"));
        gc.fillOval(-5.5, -3.8, 9.5, 7.6);

        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(1.6);
        gc.strokeArc(-3.5, -3.5, 8.0, 7.0, -75, 150, ArcType.OPEN);
        gc.strokeLine(1.0, 0.0, 4.5, 0.0);

        gc.setFill(Color.WHITE);
        gc.fillOval(-3.8, -2.8, 5.6, 5.6);
        gc.setFill(bodyColor);
        gc.fillRect(-3.2, -0.8, 4.4, 1.6);
        gc.setFill(Color.web("#0d1b2a"));
        gc.fillArc(-1.2, -2.4, 3.6, 4.8, -60, 120, ArcType.CHORD);
        gc.setFill(Color.web("#ffffff", 0.65));
        gc.fillOval(-0.2, -1.5, 1.5, 1.0);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-8.5, -2.2, 3.5, 4.4, 2, 2);
        gc.setFill(Color.web("#11161d"));
        gc.fillRect(-6.0, -1.5, 1.5, 3.0);

        gc.setFill(Color.web("#1c242e"));
        gc.fillRoundRect(-24.2, -11.2, 4.8, 22.4, 2, 2);
        gc.setFill(bodyColor.brighter());
        gc.fillRect(-23.2, -10.5, 2.2, 21.0);
        gc.setFill(Color.WHITE);
        gc.fillRect(-24.6, -11.6, 5.6, 1.3);
        gc.fillRect(-24.6, 10.3, 5.6, 1.3);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-24.8, -1.6, 1.8, 3.2);
    }

    private void drawRacingTruck(GraphicsContext gc, Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.52));
        gc.fillRoundRect(-28.5, -10.0, 54.0, 23.5, 7, 7);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-25.5, -13.8, 6.2, 3.6, 2, 2);
        gc.fillRoundRect(-25.5, 10.2, 6.2, 3.6, 2, 2);
        gc.fillRoundRect(-18.0, -13.8, 6.2, 3.6, 2, 2);
        gc.fillRoundRect(-18.0, 10.2, 6.2, 3.6, 2, 2);
        gc.fillRoundRect(-4.5, -13.8, 6.5, 3.6, 2, 2);
        gc.fillRoundRect(-4.5, 10.2, 6.5, 3.6, 2, 2);
        gc.fillRoundRect(12.5, -13.8, 7.0, 3.6, 2, 2);
        gc.fillRoundRect(12.5, 10.2, 7.0, 3.6, 2, 2);

        gc.setFill(Color.web("#1c242e"));
        gc.fillRect(-6.5, -8.5, 6.0, 17.0);
        gc.setStroke(Color.web("#78909c"));
        gc.setLineWidth(1.2);
        gc.strokeLine(-5.5, -4.0, -1.0, -2.5);
        gc.strokeLine(-5.5, 4.0, -1.0, 2.5);

        LinearGradient trailerGrad = new LinearGradient(
                0, -11, 0, 11, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#ffffff")),
                new Stop(0.5, Color.web("#cfd8dc")),
                new Stop(1.0, Color.web("#78909c"))
        );
        gc.setFill(trailerGrad);
        gc.fillRoundRect(-28.0, -11.0, 23.0, 22.0, 3, 3);

        gc.setStroke(Color.web("#546e7a", 0.65));
        gc.setLineWidth(1.0);
        for (double rx = -25.0; rx <= -7.0; rx += 3.6) {
            gc.strokeLine(rx, -10.5, rx, 10.5);
        }

        gc.setFill(bodyColor);
        gc.fillRect(-27.5, -9.2, 22.0, 2.4);
        gc.fillRect(-27.5, 6.8, 22.0, 2.4);

        gc.setFill(Color.web("#455a64"));
        gc.fillRect(-28.4, -10.8, 1.4, 21.6);
        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-28.8, -9.5, 1.6, 3.5);
        gc.fillRect(-28.8, 6.0, 1.6, 3.5);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillOval(-2.2, -12.6, 3.2, 3.2);
        gc.fillOval(-2.2, 9.4, 3.2, 3.2);
        gc.setFill(Color.web("#263238"));
        gc.fillOval(-1.4, -11.8, 1.6, 1.6);
        gc.fillOval(-1.4, 10.2, 1.6, 1.6);

        LinearGradient cabGrad = new LinearGradient(
                0, -11.2, 0, 11.2, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(cabGrad);
        gc.fillRoundRect(-1.5, -11.2, 23.5, 22.4, 6, 6);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(0.0, -9.6, 9.0, 19.2, 4, 4);
        gc.setFill(Color.web("#ffffff", 0.85));
        gc.fillRect(10.0, -2.6, 11.5, 1.6);
        gc.fillRect(10.0, 1.0, 11.5, 1.6);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillPolygon(
                new double[]{9.5, 14.5, 14.5, 9.5},
                new double[]{-9.2, -8.2, 8.2, 9.2},
                4
        );
        gc.setFill(Color.web("#ffffff", 0.35));
        gc.fillPolygon(
                new double[]{10.5, 13.5, 13.5, 10.5},
                new double[]{-7.5, -6.8, -1.5, -2.0},
                4
        );

        gc.setFill(Color.web("#60a5fa"));
        for (double ly = -7.0; ly <= 7.0; ly += 3.5) {
            gc.fillOval(8.0, ly - 0.9, 1.8, 1.8);
        }

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(11.5, -14.2, 3.4, 2.6, 1.5, 1.5);
        gc.fillRoundRect(11.5, 11.6, 3.4, 2.6, 1.5, 1.5);

        gc.setFill(Color.web("#eceff1"));
        gc.fillRoundRect(20.5, -10.2, 3.0, 20.4, 2, 2);
        gc.setFill(Color.web("#37474f"));
        gc.fillRect(21.2, -5.5, 1.8, 11.0);

        gc.setFill(Color.WHITE);
        gc.fillOval(20.8, -9.2, 3.2, 3.0);
        gc.fillOval(20.8, 6.2, 3.2, 3.0);
    }

    private void drawSuperBike(GraphicsContext gc, Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.48));
        gc.fillOval(-19.5, -6.0, 39.0, 15.0);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19.0, -4.6, 11.0, 9.2, 4, 4);
        gc.fillRoundRect(9.0, -4.0, 11.0, 8.0, 4, 4);

        gc.setStroke(Color.web("#78909c"));
        gc.setLineWidth(2.0);
        gc.strokeLine(-14.0, -4.8, -6.0, -3.5);
        gc.strokeLine(-14.0, 4.8, -6.0, 3.5);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillPolygon(
                new double[]{-8.0, -16.5, -15.5, -7.0},
                new double[]{4.5, 7.2, 9.0, 6.2},
                4
        );
        gc.setFill(Color.web("#2563eb"));
        gc.fillOval(-17.0, 7.0, 2.2, 2.2);

        gc.setStroke(Color.web("#ffd54f"));
        gc.setLineWidth(2.0);
        gc.strokeLine(9.5, -3.8, 15.5, 0.0);
        gc.strokeLine(9.5, 3.8, 15.5, 0.0);

        gc.setStroke(Color.web("#cfd8dc"));
        gc.setLineWidth(2.2);
        gc.strokeLine(6.8, -9.8, 8.5, -5.0);
        gc.strokeLine(6.8, 9.8, 8.5, 5.0);

        gc.setFill(bodyColor.darker());
        gc.fillPolygon(
                new double[]{-18.0, -7.5, -7.5, -18.0},
                new double[]{-2.2, -5.2, 5.2, 2.2},
                4
        );

        LinearGradient fairingGrad = new LinearGradient(
                0, -7, 0, 7, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(fairingGrad);
        gc.fillRoundRect(-8.0, -6.4, 19.0, 12.8, 8, 8);
        gc.fillPolygon(
                new double[]{6.0, 17.5, 6.0},
                new double[]{-6.8, 0.0, 6.8},
                3
        );

        gc.setFill(Color.web("#1c242e"));
        gc.fillPolygon(
                new double[]{9.0, 12.5, 11.0},
                new double[]{-6.2, -8.5, -5.5},
                3
        );
        gc.fillPolygon(
                new double[]{9.0, 12.5, 11.0},
                new double[]{6.2, 8.5, 5.5},
                3
        );

        gc.setFill(Color.web("#93c5fd", 0.78));
        gc.fillPolygon(
                new double[]{8.5, 14.5, 8.5},
                new double[]{-3.8, 0.0, 3.8},
                3
        );

        gc.setFill(Color.web("#1e2530"));
        gc.fillRoundRect(-8.5, -5.8, 11.5, 11.6, 6, 6);
        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(-7.5, -2.5, 7.0, 5.0, 3, 3);

        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(2.6);
        gc.strokeLine(0.0, -5.2, 6.8, -8.5);
        gc.strokeLine(0.0, 5.2, 6.8, 8.5);
        gc.setFill(Color.WHITE);
        gc.fillOval(5.6, -9.6, 2.6, 2.6);
        gc.fillOval(5.6, 7.0, 2.6, 2.6);

        gc.setFill(Color.WHITE);
        gc.fillOval(-4.0, -6.8, 3.2, 2.2);
        gc.fillOval(-4.0, 4.6, 3.2, 2.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(0.2, -4.6, 9.2, 9.2);
        gc.setFill(bodyColor);
        gc.fillRect(0.8, -1.1, 7.5, 2.2);
        gc.setFill(Color.web("#0d1b2a"));
        gc.fillArc(3.2, -3.8, 6.2, 7.6, -58, 116, ArcType.CHORD);
        gc.setFill(Color.web("#ffffff", 0.65));
        gc.fillOval(5.0, -2.2, 2.0, 1.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(15.5, -1.5, 2.8, 3.0);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-18.5, -1.6, 1.8, 3.2);
    }

    private Vehicle createVehicle(String type) {
        if ("Sports Car".equals(type)) {
            return new SportsCar();
        } else if ("Truck".equals(type)) {
            return new Truck();
        } else if ("Bike".equals(type)) {
            return new Bike();
        }
        return null;
    }

    private void handleStartRace() {
        Vehicle v1 = createVehicle(playerOneVehicle.getValue());
        Vehicle v2 = createVehicle(playerTwoVehicle.getValue());
        int laps = lapSelection.getValue();

        if (v1 != null && v2 != null && app != null) {
            app.startRace(v1, v2, laps);
        }
    }

    public Scene getScene() {
        return scene;
    }
}