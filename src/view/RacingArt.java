package view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import model.Vehicle;

final class RacingArt {
    private static final Map<String, Image> IMAGES = new HashMap<>();
    private RacingArt() { }

    static Image image(String file) {
        return IMAGES.computeIfAbsent(file, name -> new Image(Objects.requireNonNull(
                RacingArt.class.getResourceAsStream("assets/" + name + ".png"), name)));
    }

    static ImagePattern texture(String name, double tile) {
        return new ImagePattern(image(name), 0, 0, tile, tile, false);
    }

    static void vehicle(GraphicsContext gc, String kind, Color team, boolean braking, Vehicle vehicle) {
        boolean red = team.getRed() > team.getBlue();
        double width = kind.equals("truck") ? 65 : kind.equals("bike") ? 51 : 58;
        double height = width * .6;
        gc.setFill(Color.rgb(0, 0, 0, .44));
        gc.fillOval(-width * .44 + 2, -height * .35 + 3, width * .88, height * .7);
        gc.drawImage(image(VehicleSkin.file(vehicle, kind + (red ? "_red" : "_blue"))), -width / 2, -height / 2, width, height);
        if (braking) {
            gc.setFill(Color.rgb(255, 42, 48, .38));
            gc.fillOval(-width * .53, -height * .28, 12, height * .56);
            gc.setFill(Color.web("#ffb4a9"));
            gc.fillRoundRect(-width * .43, -height * .19, 2.2, 3.2, 1, 1);
            gc.fillRoundRect(-width * .43, height * .12, 2.2, 3.2, 1, 1);
        }
    }
}
