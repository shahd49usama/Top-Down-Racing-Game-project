/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import model.Player;

public class WinnerScreen {

    private VBox root;

    private Label badgeLabel;
    private final Canvas podium = new Canvas(300,132);
    private Label titleLabel;
    private Label winnerLabel;
    private Label finishTimeLabel;

    private Button restartButton;
    private Button backToMenuButton;

    private Runnable onRestart;
    private Runnable onBackToMenu;

    public WinnerScreen(Runnable onRestart, Runnable onBackToMenu) {
        this.onRestart = onRestart;
        this.onBackToMenu = onBackToMenu;

        root = new VBox(18);
        root.setPadding(new Insets(32, 46, 32, 46));
        root.setAlignment(Pos.CENTER);

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #253340, #101820);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: linear-gradient(to right, #0d47a1, #ff1744);" +
            "-fx-border-width: 2.5;" +
            "-fx-border-radius: 18;"
        );

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#0d47a1", 0.85));
        glow.setRadius(12);
        root.setEffect(glow);

        badgeLabel = new Label("CHAMPIONSHIP  /  RESULTS");
        badgeLabel.setStyle(
            "-fx-text-fill: #e7c16d;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-letter-spacing: 2px;"
        );

        titleLabel = new Label("RACE FINISHED!");
        titleLabel.setStyle(
            "-fx-text-fill: #f1f4f7;" +
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;"
        );

        winnerLabel = new Label("Winner: ");
        winnerLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        finishTimeLabel = new Label("Finish Time: 00:00");
        finishTimeLabel.setStyle(
            "-fx-text-fill: #b0bec5;" +
            "-fx-font-size: 18px;"
        );

        restartButton = new Button("Restart");
        restartButton.setPrefWidth(155);
        restartButton.setPrefHeight(40);
        restartButton.setStyle(
            "-fx-background-color: #a62d3d;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );

        backToMenuButton = new Button("Back to Menu");
        backToMenuButton.setPrefWidth(155);
        backToMenuButton.setPrefHeight(40);
        backToMenuButton.setStyle(
            "-fx-background-color: #245989;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );

        restartButton.setOnAction(e -> {
            if (this.onRestart != null) {
                this.onRestart.run();
            }
        });

        backToMenuButton.setOnAction(e -> {
            if (this.onBackToMenu != null) {
                this.onBackToMenu.run();
            }
        });

        HBox buttonsBox = new HBox(16, restartButton, backToMenuButton);
        buttonsBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
            badgeLabel,
            titleLabel,
            podium,
            winnerLabel,
            finishTimeLabel,
            buttonsBox
        );
    }

    public Node getNode() {
        return root;
    }

    public void showWinner(Player winner) {
        if (winner == null) {
            winnerLabel.setText("Winner: Not Available");
            finishTimeLabel.setText("Finish Time: --:--");
        } else {
            winnerLabel.setText(winner.getName() + " Wins!");

            int totalSeconds = (int) winner.getFinishTime();
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;

            finishTimeLabel.setText(
                String.format("Finish Time: %02d:%02d", minutes, seconds)
            );
        }

        drawPodium(winner);
        playPopInAnimation();
        playVictoryFanfare();
    }

    private void drawPodium(Player winner) {
        GraphicsContext g=podium.getGraphicsContext2D();g.clearRect(0,0,300,132);
        g.setFill(new LinearGradient(0,0,0,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.web("#d9c27e")),new Stop(1,Color.web("#8a662e"))));
        g.fillRoundRect(102,88,96,42,5,5);
        g.setFill(Color.web("#485764"));g.fillRoundRect(15,105,82,25,4,4);g.fillRoundRect(203,114,82,16,4,4);
        g.setFill(Color.web("#e3b858"));g.fillOval(120,11,60,55);g.fillRect(144,54,12,24);g.fillRoundRect(128,76,44,9,4,4);
        g.setStroke(Color.web("#e3b858"));g.setLineWidth(5);g.strokeOval(105,17,34,30);g.strokeOval(161,17,34,30);
        g.setFill(Color.web("#fff4bf"));g.fillOval(130,18,12,27);
        g.setFill(Color.web("#15202a"));g.setTextAlign(TextAlignment.CENTER);g.setFont(Font.font("System",FontWeight.BOLD,24));g.fillText("1",150,117);
        if(winner!=null && winner.getVehicle()!=null){g.save();g.translate(150,88);g.scale(.85,.85);model.Vehicle v=winner.getVehicle();String kind=v instanceof model.Bike?"bike":v instanceof model.Truck?"truck":"car";RacingArt.vehicle(g,kind,Color.web("#1766be"),false,v);g.restore();}
    }

    private void playPopInAnimation() {
        root.setScaleX(0.65);
        root.setScaleY(0.65);
        root.setOpacity(0.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(420), root);
        scale.setFromX(0.65);
        scale.setFromY(0.65);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);

        FadeTransition fade = new FadeTransition(Duration.millis(320), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        new ParallelTransition(scale, fade).play();
    }

    private void playVictoryFanfare() {
        Thread audioThread = new Thread(() -> {
            try {
                float sampleRate = 44100f;
                AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                    line.open(format);
                    line.start();

                    writeChord(line, 90, sampleRate, 261.63, 523.25);
                    writeChord(line, 90, sampleRate, 261.63, 523.25);
                    writeChord(line, 90, sampleRate, 261.63, 523.25);
                    writeChord(line, 230, sampleRate, 207.65, 311.13, 415.30);
                    writeChord(line, 230, sampleRate, 233.08, 349.23, 466.16);
                    writeChord(line, 160, sampleRate, 130.81, 329.63, 392.00, 523.25);
                    writeChord(line, 110, sampleRate, 196.00, 293.66, 493.88);
                    writeChord(line, 680, sampleRate, 130.81, 261.63, 329.63, 392.00, 523.25);

                    line.drain();
                }
            } catch (Exception ignored) {
            }
        });
        audioThread.setDaemon(true);
        audioThread.start();
    }

    private void writeChord(SourceDataLine line, int durationMs, float sampleRate, double... freqs) {
        int numSamples = (int) ((durationMs / 1000.0) * sampleRate);
        byte[] buffer = new byte[numSamples * 2];
        int attackSamples = (int) (0.018 * sampleRate);
        int releaseSamples = (int) (0.045 * sampleRate);
        double norm = (freqs.length > 0) ? Math.sqrt(freqs.length) : 1.0;

        for (int i = 0; i < numSamples; i++) {
            short sample = 0;
            if (freqs.length > 0) {
                double t = i / sampleRate;
                double env = 1.0 - (0.25 * i / numSamples);
                if (i < attackSamples) {
                    env *= (double) i / attackSamples;
                } else if (i > numSamples - releaseSamples) {
                    env *= (double) (numSamples - i) / releaseSamples;
                }

                double sum = 0.0;
                for (double freq : freqs) {
                    if (freq > 0.0) {
                        double w = 2.0 * Math.PI * freq * t;
                        sum += 0.55 * Math.sin(w)
                             + 0.25 * Math.sin(2.0 * w)
                             + 0.12 * Math.sin(3.0 * w)
                             + 0.08 * Math.sin(4.0 * w);
                    }
                }

                double wave = (sum / norm) * env;
                sample = (short) Math.max(-32767, Math.min(32767, wave * 15500));
            }
            buffer[2 * i] = (byte) (sample & 0xFF);
            buffer[2 * i + 1] = (byte) ((sample >> 8) & 0xFF);
        }

        line.write(buffer, 0, buffer.length);
    }
}