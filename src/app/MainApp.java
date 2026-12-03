package app;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

import model.Vehicle;
import model.GameManager;
import view.MenuScene;
import view.RaceScene;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {

        primaryStage = stage;

        primaryStage.setTitle("Top-Down Racing Game");

        showMenu();
    }

    public void showMenu() {

        MenuScene menu = new MenuScene(this);

        Scene scene = menu.getScene();

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void startRace(Vehicle v1, Vehicle v2, int laps) {

        GameManager gameManager = new GameManager(v1, v2, laps);

        RaceScene race = new RaceScene(this, gameManager);

        primaryStage.setScene(race.getScene());
    }

    public static void main(String[] args) {

        launch(args);
    }
}