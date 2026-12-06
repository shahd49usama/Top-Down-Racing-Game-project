package app;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.GameManager;
import model.Vehicle;
import view.MenuScene;
import view.RaceScene;

public class MainApp extends Application {

    private static final double BASE_WIDTH = 1280.0;
    private static final double BASE_HEIGHT = 720.0;

    private Stage primaryStage;
    private RaceScene currentRaceScene;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Top-Down Racing");
        primaryStage.setMaximized(true);

        showMenu();
        primaryStage.show();
    }

    public void showMenu() {
        if (currentRaceScene != null) {
            currentRaceScene.stop();
            currentRaceScene = null;
        }
        MenuScene menuScene = new MenuScene(this);
        setResponsiveScene(menuScene.getScene());
    }

    public void startRace(Vehicle v1, Vehicle v2, int laps) {
        if (currentRaceScene != null) {
            currentRaceScene.stop();
        }
        GameManager gameManager = new GameManager(v1, v2, laps);
        currentRaceScene = new RaceScene(this, gameManager);
        setResponsiveScene(currentRaceScene.getScene());
        currentRaceScene.start();
    }

    private void setResponsiveScene(Scene originalScene) {
        Parent content = originalScene.getRoot();
        originalScene.setRoot(new StackPane());

        if (content instanceof Region) {
            Region region = (Region) content;
            region.setMinSize(BASE_WIDTH, BASE_HEIGHT);
            region.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
            region.setMaxSize(BASE_WIDTH, BASE_HEIGHT);
        }

        StackPane wrapper = new StackPane(content);
        wrapper.setStyle("-fx-background-color: #090d16;");

        Scene fullScene = new Scene(wrapper, BASE_WIDTH, BASE_HEIGHT);
        fullScene.setOnKeyPressed(originalScene.getOnKeyPressed());
        fullScene.setOnKeyReleased(originalScene.getOnKeyReleased());

        NumberBinding scaleBinding = Bindings.createDoubleBinding(
            () -> Math.max(0.1, Math.min(wrapper.getWidth() / BASE_WIDTH, wrapper.getHeight() / BASE_HEIGHT)),
            wrapper.widthProperty(),
            wrapper.heightProperty()
        );
        content.scaleXProperty().bind(scaleBinding);
        content.scaleYProperty().bind(scaleBinding);

        boolean wasMaximized = primaryStage.isMaximized();
        primaryStage.setScene(fullScene);
        if (wasMaximized) {
            primaryStage.setMaximized(true);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}