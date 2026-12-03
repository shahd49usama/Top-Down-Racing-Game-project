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
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import model.Player;

public class WinnerScreen {

    private VBox root;

    private Label titleLabel;
    private Label winnerLabel;
    private Label finishTimeLabel;

    private Button restartButton;
    private Button backToMenuButton;

    private Runnable onRestart;
    private Runnable onBackToMenu;

    // Constructor
    public WinnerScreen(Runnable onRestart, Runnable onBackToMenu) {

        this.onRestart = onRestart;
        this.onBackToMenu = onBackToMenu;

        root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.setStyle(
            "-fx-background-color: rgba(0,0,0,0.9);" +
            "-fx-background-radius: 15;"
        );

        // Winner title
        titleLabel = new Label("RACE FINISHED!");
        titleLabel.setStyle(
            "-fx-text-fill: gold;" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
        );

        // Winner information
        winnerLabel = new Label("Winner: ");
        winnerLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;"
        );

        finishTimeLabel = new Label("Finish Time: 00:00");
        finishTimeLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;"
        );

        // Restart button
        restartButton = new Button("Restart");
        restartButton.setPrefWidth(150);
        restartButton.setStyle(
            "-fx-background-color: #28a745;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;"
        );

        // Back to Menu button
        backToMenuButton = new Button("Back to Menu");
        backToMenuButton.setPrefWidth(150);
        backToMenuButton.setStyle(
            "-fx-background-color: #007bff;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;"
        );

        // Restart action
        restartButton.setOnAction(e -> {
            if (this.onRestart != null) {
                this.onRestart.run();
            }
        });

        // Back to Menu action
        backToMenuButton.setOnAction(e -> {
            if (this.onBackToMenu != null) {
                this.onBackToMenu.run();
            }
        });

        // Add all elements to the screen
        root.getChildren().addAll(
            titleLabel,
            winnerLabel,
            finishTimeLabel,
            restartButton,
            backToMenuButton
        );
    }

    // Return the winner screen
    public Node getNode() {
        return root;
    }

    // Display winner information
    public void showWinner(Player winner) {

        if (winner == null) {
            winnerLabel.setText("Winner: Not Available");
            finishTimeLabel.setText("Finish Time: --:--");
            return;
        }

        winnerLabel.setText(
            "Winner: " + winner.getPlayerName()
        );

        int totalSeconds = (int) winner.getFinishTime();

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        finishTimeLabel.setText(
            String.format("Finish Time: %02d:%02d", minutes, seconds)
        );
    }
}

