package view;
import java.util.Map;
import java.util.WeakHashMap;
import model.Vehicle;
import model.SportsCar;
import model.Bike;
import model.Truck;

final class VehicleSkin {
    private static final Map<Vehicle, String> SKINS = new WeakHashMap<>();
    static final String[] OPTIONS = {"GT / Arctic Blue", "GT / Crimson Red", "Prototype / Violet", "Prototype / Silver", "Formula / Lime", "Formula / Gold", "GT / Pink", "MotoGP / Blue", "MotoGP / Red", "Superbike / Violet", "Superbike / Lime", "Superbike / Silver", "Race Truck / Blue", "Race Truck / Red", "Race Truck / Gold", "Race Truck / Violet"};
    private static final String[] FILES = {"car_blue","car_red","car_purple","car_silver","car_lime","car_gold","car_pink","bike_blue","bike_red","bike_purple","bike_lime","bike_silver","truck_blue","truck_red","truck_gold","truck_purple"};
    static Vehicle create(String selection) {
        for (int i=0;i<OPTIONS.length;i++) if (OPTIONS[i].equals(selection)) {
            Vehicle v = i<7 ? new SportsCar() : i<12 ? new Bike() : new Truck();
            SKINS.put(v, FILES[i]); return v;
        }
        return null;
    }
    static String file(Vehicle v, String fallback) { return SKINS.getOrDefault(v, fallback); }
    static String label(Vehicle v) {
        String file=SKINS.get(v);
        for(int i=0;i<FILES.length;i++) if(FILES[i].equals(file)) return OPTIONS[i].split(" / ")[0];
        return v.getName();
    }
}
