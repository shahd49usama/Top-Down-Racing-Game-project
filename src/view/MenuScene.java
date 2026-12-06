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
        DropShadow titleGlow = new DropShadow();
        titleGlow.setColor(Color.web("#00e5ff", 0.75));
        titleGlow.setRadius(22);
        title.setEffect(titleGlow);

        Label subtitle = new Label("NEON NIGHT CIRCUIT  •  SELECT YOUR VEHICLE");
        subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #84ffff;" +
            "-fx-letter-spacing: 2px;"
        );

        VBox headerBox = new VBox(5, title, subtitle);
        headerBox.setAlignment(Pos.CENTER);

        playerOneVehicle = createStyledVehicleCombo("Sports Car");
        playerOnePreview = new Canvas(360, 110);
        p1SpeedBar = createStatBar("#00e5ff");
        p1AccelBar = createStatBar("#00e5ff");
        p1HandlingBar = createStatBar("#00e5ff");
        p1SpeedVal = createStatValueLabel();
        p1AccelVal = createStatValueLabel();
        p1HandlingVal = createStatValueLabel();

        VBox playerOneCard = buildPlayerCard(
            "PLAYER 1",
            "W A S D",
            "#00e5ff",
            playerOnePreview,
            playerOneVehicle,
            p1SpeedBar, p1SpeedVal,
            p1AccelBar, p1AccelVal,
            p1HandlingBar, p1HandlingVal
        );

        playerTwoVehicle = createStyledVehicleCombo("Truck");
        playerTwoPreview = new Canvas(360, 110);
        p2SpeedBar = createStatBar("#76ff03");
        p2AccelBar = createStatBar("#76ff03");
        p2HandlingBar = createStatBar("#76ff03");
        p2SpeedVal = createStatValueLabel();
        p2AccelVal = createStatValueLabel();
        p2HandlingVal = createStatValueLabel();

        VBox playerTwoCard = buildPlayerCard(
            "PLAYER 2",
            "ARROWS",
            "#76ff03",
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
            "-fx-text-fill: #ffd54f;" +
            "-fx-letter-spacing: 1.5px;"
        );

        lapSelection = new ComboBox<>();
        lapSelection.getItems().addAll(1, 2, 3, 4, 5);
        lapSelection.setValue(3);
        lapSelection.setPrefWidth(100);
        styleDarkComboBox(lapSelection, "#ffd54f");

        HBox lapBox = new HBox(14, lapLabel, lapSelection);
        lapBox.setAlignment(Pos.CENTER);
        lapBox.setPadding(new Insets(9, 24, 9, 24));
        lapBox.setMaxWidth(Region.USE_PREF_SIZE);
        lapBox.setStyle(
            "-fx-background-color: rgba(20, 28, 42, 0.9);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: rgba(255, 213, 79, 0.45);" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1.5;"
        );

        Button startButton = new Button("START RACE");
        startButton.setPrefWidth(260);
        startButton.setPrefHeight(50);
        String baseBtnStyle =
            "-fx-background-color: linear-gradient(to right, #00b0ff, #2979ff);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px;" +
            "-fx-background-radius: 12;" +
            "-fx-cursor: hand;";
        String hoverBtnStyle =
            "-fx-background-color: linear-gradient(to right, #00e5ff, #448aff);" +
            "-fx-text-fill: #071019;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px;" +
            "-fx-background-radius: 12;" +
            "-fx-cursor: hand;";
        startButton.setStyle(baseBtnStyle);

        DropShadow btnGlow = new DropShadow();
        btnGlow.setColor(Color.web("#00e5ff", 0.6));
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
            "-fx-background-color: radial-gradient(center 50% 45%, radius 75%, #162238, #090d16);"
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
            "-fx-background-color: rgba(17, 24, 38, 0.92);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + accentHex + ";" +
            "-fx-border-radius: 18;" +
            "-fx-border-width: 2;"
        );

        DropShadow cardShadow = new DropShadow();
        cardShadow.setColor(Color.web(accentHex, 0.28));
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
            drawVehiclePreview(playerOnePreview, v1, Color.web("#2979ff"), Color.web("#82b1ff"), Color.web("#00e5ff"));
        }

        if (v2 != null) {
            updateStatsUI(v2, p2SpeedBar, p2SpeedVal, p2AccelBar, p2AccelVal, p2HandlingBar, p2HandlingVal);
            drawVehiclePreview(playerTwoPreview, v2, Color.web("#64dd17"), Color.web("#ccff90"), Color.web("#76ff03"));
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

        gc.setStroke(neonAccent.deriveColor(0, 1, 1, 0.35));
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

        LinearGradient beam = new LinearGradient(
                18, 0, 76, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, lightColor.deriveColor(0, 1, 1, 0.55)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(beam);
        gc.fillPolygon(
                new double[]{18, 76, 76, 18},
                new double[]{-8, -20, 20, 8},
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
        gc.setFill(Color.web("#000000", 0.45));
        gc.fillRoundRect(-23, -10, 46, 23, 12, 12);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-16, -13, 9, 4, 2, 2);
        gc.fillRoundRect(-16, 9, 9, 4, 2, 2);
        gc.fillRoundRect(8, -13, 9, 4, 2, 2);
        gc.fillRoundRect(8, 9, 9, 4, 2, 2);

        LinearGradient bodyGrad = new LinearGradient(
                0, -11, 0, 11, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(bodyGrad);
        gc.fillRoundRect(-22, -10.5, 43, 21, 13, 13);
        gc.fillPolygon(
                new double[]{10, 23, 23, 10},
                new double[]{-10.5, -7, 7, 10.5},
                4
        );

        gc.fillOval(-16, -11.5, 10, 4);
        gc.fillOval(-16, 7.5, 10, 4);
        gc.fillOval(8, -11.5, 10, 4);
        gc.fillOval(8, 7.5, 10, 4);

        gc.setFill(Color.web("#ffffff", 0.85));
        gc.fillRect(-19, -3.4, 40, 2.0);
        gc.fillRect(-19, 1.4, 40, 2.0);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillPolygon(
                new double[]{1, 10, 10, 1},
                new double[]{-7.5, -5.5, 5.5, 7.5},
                4
        );
        gc.fillPolygon(
                new double[]{-15, -8, -8, -15},
                new double[]{-5.2, -6.8, 6.8, 5.2},
                4
        );

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-8, -6.8, 10, 13.6, 4, 4);

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(3, -13.2, 4, 3, 2, 2);
        gc.fillRoundRect(3, 10.2, 4, 3, 2, 2);

        gc.setFill(Color.web("#1c2530"));
        gc.fillRoundRect(-23.5, -11, 4.5, 22, 3, 3);
        gc.setFill(bodyColor.brighter());
        gc.fillRect(-24, -11.5, 5.5, 2);
        gc.fillRect(-24, 9.5, 5.5, 2);

        gc.setFill(Color.WHITE);
        gc.fillOval(19, -8, 4, 3.2);
        gc.fillOval(19, 4.8, 4, 3.2);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-22.5, -8.5, 2.5, 4.5);
        gc.fillRect(-22.5, 4.0, 2.5, 4.5);
    }

    private void drawRacingTruck(GraphicsContext gc, Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.48));
        gc.fillRoundRect(-24, -11, 48, 25, 8, 8);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19, -14.5, 7, 4, 2, 2);
        gc.fillRoundRect(-19, 10.5, 7, 4, 2, 2);
        gc.fillRoundRect(-10, -14.5, 7, 4, 2, 2);
        gc.fillRoundRect(-10, 10.5, 7, 4, 2, 2);
        gc.fillRoundRect(10, -14.5, 8, 4, 2, 2);
        gc.fillRoundRect(10, 10.5, 8, 4, 2, 2);

        gc.setFill(bodyColor.darker());
        gc.fillRoundRect(-23, -12, 25, 24, 5, 5);

        gc.setFill(Color.web("#1c242e"));
        gc.fillRoundRect(-20, -9, 19, 18, 3, 3);

        gc.setFill(bodyColor.brighter());
        gc.fillRect(-19, -3.2, 17, 2.2);
        gc.fillRect(-19, 1.0, 17, 2.2);

        LinearGradient cabGrad = new LinearGradient(
                0, -12, 0, 12, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyColor.brighter()),
                new Stop(0.5, bodyColor),
                new Stop(1.0, bodyColor.darker())
        );
        gc.setFill(cabGrad);
        gc.fillRoundRect(0, -12, 22, 24, 7, 7);

        gc.setFill(Color.web("#cfd8dc"));
        gc.fillRoundRect(20, -10, 3, 20, 2, 2);

        gc.setFill(Color.web("#0d1b2a"));
        gc.fillRoundRect(11, -9.5, 7, 19, 4, 4);

        gc.setFill(Color.web("#ffd54f"));
        gc.fillOval(6.5, -7, 2.5, 2.5);
        gc.fillOval(6.5, -2.5, 2.5, 2.5);
        gc.fillOval(6.5, 1.5, 2.5, 2.5);
        gc.fillOval(6.5, 5.5, 2.5, 2.5);

        gc.setFill(Color.web("#b0bec5"));
        gc.fillOval(-1, -13.8, 4, 4);
        gc.fillOval(-1, 9.8, 4, 4);

        gc.setFill(bodyColor.brighter());
        gc.fillRoundRect(12, -14.8, 4, 3, 2, 2);
        gc.fillRoundRect(12, 11.8, 4, 3, 2, 2);

        gc.setFill(Color.WHITE);
        gc.fillOval(20, -9, 3.5, 3.5);
        gc.fillOval(20, 5.5, 3.5, 3.5);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-23.5, -9.5, 2.5, 4.5);
        gc.fillRect(-23.5, 5.0, 2.5, 4.5);
    }

    private void drawSuperBike(GraphicsContext gc, Color bodyColor) {
        gc.setFill(Color.web("#000000", 0.45));
        gc.fillOval(-19, -6, 38, 15);

        gc.setFill(Color.web("#11161d"));
        gc.fillRoundRect(-19, -4.5, 11, 9, 4, 4);
        gc.fillRoundRect(9, -4.5, 11, 9, 4, 4);

        gc.setStroke(Color.web("#b0bec5"));
        gc.setLineWidth(2.2);
        gc.strokeLine(10, -4, 17, 0);
        gc.strokeLine(10, 4, 17, 0);

        gc.setStroke(Color.web("#cfd8dc"));
        gc.setLineWidth(2.5);
        gc.strokeLine(5, -10.5, 5, 10.5);

        gc.setFill(bodyColor.darker());
        gc.fillPolygon(
                new double[]{-18, -6, -6, -18},
                new double[]{-2.8, -5.8, 5.8, 2.8},
                4
        );

        gc.setFill(bodyColor);
        gc.fillRoundRect(-8, -6.5, 18, 13, 8, 8);
        gc.fillPolygon(
                new double[]{4, 17, 4},
                new double[]{-7.2, 0, 7.2},
                3
        );

        gc.setFill(Color.web("#263238"));
        gc.fillRoundRect(-6, -8, 10, 16, 6, 6);

        gc.setFill(Color.WHITE);
        gc.fillOval(-5, -5.5, 11, 11);

        gc.setFill(bodyColor);
        gc.fillRect(-4, -1.2, 8, 2.4);

        gc.setFill(Color.web("#00e5ff"));
        gc.fillArc(-2, -4.5, 8, 9, -55, 110, ArcType.CHORD);

        gc.setFill(Color.web("#90a4ae"));
        gc.fillRect(-19, -6.2, 6, 2.2);
        gc.fillRect(-19, 4.0, 6, 2.2);

        gc.setFill(Color.WHITE);
        gc.fillOval(15, -1.8, 3.5, 3.6);

        gc.setFill(Color.web("#ff1744"));
        gc.fillRect(-18.5, -2.0, 2.0, 4.0);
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