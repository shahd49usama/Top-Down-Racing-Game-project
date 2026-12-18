# Project Conventions – Top-Down Racing Game

This document defines the coding conventions, package structure, shared APIs, and integration rules used throughout the project.

---

## 1. Project Information

| Property | Details |
|---|---|
| Project | Top-Down Racing Game |
| Programming Language | Java 25 |
| GUI Framework | JavaFX 25 |
| Audio Framework | Java Sound API |
| IDE | Apache NetBeans |
| Build Tool | Apache Ant |
| Version Control | Git & GitHub |
| Programming Paradigm | Object-Oriented Programming (OOP) |
| Entry Point | `app.MainApp` |
| Source Encoding | UTF-8 |
| Base Resolution | 1280 × 720 |
| Packages | 3 |
| Top-Level Classes | 20 |
| Interfaces | 1 |
| Java Source Files | 21 |

---

## 2. Naming Conventions

All project components follow consistent Java naming conventions.

| Component | Convention | Examples |
|---|---|---|
| Classes | PascalCase | `GameManager`, `RaceScene`, `VehicleSkin` |
| Interfaces | PascalCase | `Collidable` |
| Methods | camelCase | `startRace()`, `accelerate()`, `checkProgress()` |
| Attributes | camelCase | `maxSpeed`, `boostTimer`, `countdownRemaining` |
| Constants | UPPER_SNAKE_CASE | `COUNTDOWN_SECONDS`, `ROAD_HALF_WIDTH` |
| Packages | lowercase | `app`, `model`, `view` |
| Boolean Methods | Descriptive prefixes | `isActive()`, `isFinished()`, `hasControl()` |
| Asset Files | lowercase with underscores | `car_blue.png`, `menu_loop.wav` |

### General Coding Rules

- Use meaningful class, method, and variable names.
- Keep game state private.
- Use getters and controlled methods to share state with subclasses.
- Use `@Override` when implementing inherited methods.
- Use `final` for values and references that should remain unchanged.
- Use constants for shared configuration values.
- Maintain consistent indentation and readable formatting.
- Avoid unnecessary code duplication.
- Keep shared method signatures consistent across all packages.
- Discuss changes to shared APIs before implementation.

---

## 3. Package Structure

The project is organized into three packages containing **20 top-level classes and 1 interface**.

```text
src/
├── app/
│   └── MainApp.java
│
├── model/
│   ├── Collidable.java          (Interface)
│   ├── Vehicle.java             (Abstract Class)
│   ├── SportsCar.java
│   ├── Truck.java
│   ├── Bike.java
│   ├── TrackObject.java         (Abstract Class)
│   ├── Obstacle.java
│   ├── Boost.java
│   ├── OilSpill.java
│   ├── Checkpoint.java
│   ├── Track.java
│   ├── Player.java
│   └── GameManager.java
│
└── view/
    ├── assets/
    ├── MenuScene.java
    ├── RaceScene.java
    ├── HUD.java
    ├── WinnerScreen.java
    ├── VehicleSkin.java
    ├── RacingArt.java
    └── RacingAmbience.java
```

### Package Responsibilities

| Package | Responsibility | Java Files |
|---|---|---:|
| `app` | Application startup, stage management, responsive scaling, and scene navigation. | 1 |
| `model` | Game logic, vehicle physics, collision detection, track management, and player progression. | 13 |
| `view` | Graphical rendering, user interaction, animation, vehicle customization, and audio processing. | 7 |
| **Total** | | **21** |

### Package Isolation

- The `model` package contains pure Java game logic.
- Classes inside `model` must not import `javafx.*`.
- The `view` package manages graphical presentation, keyboard input, visual effects, and audio.
- The `app` package manages application initialization and scene transitions.
- Graphical and audio resources are stored inside `src/view/assets/`.

---

## 4. Class Structure & Shared APIs

The following sections document the main attributes, constructors, and method signatures used throughout the project.

### 4.1 App Package (`app`)

#### MainApp.java

Extends JavaFX `Application` and manages application startup and scene navigation.

**Main Attributes**

```java
private Stage primaryStage;
private RaceScene currentRaceScene;

private static final double BASE_WIDTH = 1280.0;
private static final double BASE_HEIGHT = 720.0;
```

**Methods**

- `void start(Stage primaryStage)`
- `void showMenu()`
- `void startRace(Vehicle v1, Vehicle v2, int laps)`
- `private void setResponsiveScene(Scene originalScene)`
- `static void main(String[] args)`

The application maintains responsive scene scaling while preserving the original aspect ratio.

---

### 4.2 Model Package (`model`)

#### Collidable.java

**Type:** Interface

Defines the shared collision contract for interactive track objects.

```java
public interface Collidable {
    boolean isCollidingWith(Vehicle v);
    void applyEffect(Vehicle v);
}
```

---

#### Vehicle.java

**Type:** Abstract Class

Defines shared vehicle attributes, movement mechanics, and temporary effects.

**Attributes**

```java
private String name;
private double x;
private double y;
private double speed;
private double maxSpeed;
private double acceleration;
private double handling;
private double angle;
private double boostTimer;
private double controlLossTimer;
```

**Constructor**

```java
Vehicle(String name, double maxSpeed, double acceleration, double handling)
```

**Movement Methods**

- `void accelerate(double dt)`
- `void brakeOrReverse(double dt)`
- `void applyFriction(double dt)`
- `void steerLeft(double dt)`
- `void steerRight(double dt)`
- `void update(double dt)`

**Effect and Collision Methods**

- `void activateBoost(double duration)`
- `void loseControl(double duration)`
- `void resetForRace(double x, double y, double angle)`
- `abstract void onCollision()`
- `private double getEffectiveMaxSpeed()`

**Getters and Setters**

- `String getName()`
- `double getX()`
- `double getY()`
- `double getSpeed()`
- `double getAngle()`
- `double getMaxSpeed()`
- `double getAcceleration()`
- `double getHandling()`
- `boolean isBoosted()`
- `boolean hasControl()`
- `void setPosition(double x, double y)`
- `void setSpeed(double speed)`

Both setters reject non-finite inputs. `setSpeed` clamps the requested value to the range from −50% to 140% of base maximum speed. Holding reverse alone limits speed to 35% of the base maximum.

Vehicle angles are stored in degrees and converted to radians during movement calculations.

---

#### SportsCar.java, Truck.java & Bike.java

**Type:** Concrete Classes

All three classes extend `Vehicle` and initialize their performance characteristics through `super(...)`.

| Class | Constructor | Maximum Speed | Acceleration | Handling |
|---|---|---:|---:|---:|
| `SportsCar` | `SportsCar()` | 340 | 275 | 165 |
| `Truck` | `Truck()` | 250 | 150 | 120 |
| `Bike` | `Bike()` | 310 | 235 | 230 |

**Overridden Method**

```java
@Override
public void onCollision() {
    setSpeed(getSpeed() * 0.35); // SportsCar
}
```

`SportsCar` retains 35% of its current speed (65% reduction), `Truck` retains 60% (40% reduction), and `Bike` retains 20% (80% reduction).

Vehicle-to-vehicle collision responses are calculated separately by `GameManager`.

---

#### TrackObject.java

**Type:** Abstract Class

Implements `Collidable` and provides shared collision detection functionality.

**Attributes**

```java
private final double x;
private final double y;
private final double radius;
private boolean active;

private static final double VEHICLE_COLLISION_RADIUS = 18.0;
private final Set<Vehicle> contacts = new HashSet<>();
```

**Constructor**

```java
TrackObject(double x, double y, double radius)
```

**Methods**

- `double getX()`
- `double getY()`
- `double getRadius()`
- `boolean isActive()`
- `void setActive(boolean active)`
- `boolean isCollidingWith(Vehicle v)`
- `final boolean beginsContact(Vehicle v)` (package-private)
- `void update(double dt, Vehicle first, Vehicle second)`
- `abstract void applyEffect(Vehicle v)`

`setActive(boolean active)` clears contact history.

---

#### Obstacle.java

Extends `TrackObject`.

**Attribute**

```java
private double remaining;
```

**Constructor**

```java
Obstacle(double x, double y, double radius)
```

**Methods**

- `void applyEffect(Vehicle v)`
- `void update(double dt, Vehicle first, Vehicle second)`
- `double getRemaining()`
- `private boolean nearby(Vehicle v)`

The obstacle calls `v.onCollision()` and deactivates itself. `beginsContact(Vehicle v)` applies each effect once per vehicle on entry. A barrier hit disables that barrier for both drivers. It returns after one second if the area is clear. While either vehicle is within 54 units of its center, the timer holds at a minimum of 0.35 seconds. Once the barrier returns, either driver can hit it again.

---

#### Boost.java

Extends `TrackObject`.

**Attribute**

```java
private double boostDuration;
```

**Constructor**

```java
Boost(double x, double y, double radius, double boostDuration)
```

**Methods**

- `void applyEffect(Vehicle v)`
- `double getBoostDuration()`

Activates a temporary speed boost through `v.activateBoost(boostDuration)`.

---

#### OilSpill.java

Extends `TrackObject`.

**Attribute**

```java
private double duration;
```

**Constructor**

```java
OilSpill(double x, double y, double radius, double duration)
```

**Overridden Method**

- `void applyEffect(Vehicle v)`

Temporarily disables steering control through `v.loseControl(duration)`.

---

#### Checkpoint.java

Represents an immutable rectangular checkpoint or finish-line zone.

**Attributes**

```java
private final int id;
private final double x;
private final double y;
private final double width;
private final double height;
```

**Constructor**

```java
Checkpoint(int id, double x, double y, double width, double height)
```

**Methods**

- `int getId()`
- `double getX()`
- `double getY()`
- `double getWidth()`
- `double getHeight()`
- `boolean contains(double px, double py)`
- `boolean isVehicleInside(Vehicle vehicle)`
- `boolean intersects(Vehicle vehicle, double vehicleWidth, double vehicleHeight)`
- `String toString()`

The finish line uses a separate checkpoint with an ID of `-1`.

---

#### Track.java

Stores track configuration, checkpoints, interactive objects, and player starting positions.

**Main Attributes**

```java
private final String name;
private final double width;
private final double height;

private final List<Checkpoint> checkpoints;
private final List<TrackObject> trackObjects;

private Checkpoint finishLine;

private final double[] startX = new double[MAX_PLAYERS];
private final double[] startY = new double[MAX_PLAYERS];
private final double[] startAngle = new double[MAX_PLAYERS];
private final boolean[] startPositionSet = new boolean[MAX_PLAYERS];
```

**Constructor**

```java
Track(String name, double width, double height)
```

**Checkpoint Methods**

- `Checkpoint addCheckpoint(double x, double y, double w, double h)`
- `Checkpoint getCheckpoint(int index)`
- `int getCheckpointCount()`
- `List<Checkpoint> getCheckpoints()`

**Track Object Methods**

- `void addTrackObject(TrackObject object)`
- `List<TrackObject> getTrackObjects()`

**Finish Line Methods**

- `void setFinishLine(double x, double y, double w, double h)`
- `Checkpoint getFinishLine()`

**Starting Position Methods**

- `void setStartPosition(int playerIndex, double x, double y, double angle)`
- `double getStartX(int playerIndex)`
- `double getStartY(int playerIndex)`
- `double getStartAngle(int playerIndex)`

**Validation Methods**

- `boolean isInsideBounds(double px, double py)`
- `boolean isInsideBounds(double px, double py, double w, double h)`
- `boolean isValid()`

**Getters**

- `String getName()`
- `double getWidth()`
- `double getHeight()`

Track collections are exposed through unmodifiable list views to protect their internal structure.

---

#### Player.java

Stores player information, vehicle association, and individual race progress.

**Attributes**

```java
private String name;
private Vehicle vehicle;
private final int totalLaps;
private int currentLap;
private int nextCheckpointIndex;
private boolean finished;
private double finishTime;
```

**Constructor**

```java
Player(String name, Vehicle vehicle, int totalLaps)
```

**Progress Methods**

- `boolean updateProgress(Track track, double raceTimeSeconds)`
- `boolean allCheckpointsPassed(Track track)`
- `String getLapText()`
- `void resetProgress()`

**Internal Progress Methods**

- `private void checkNextCheckpoint(Track track)`
- `private boolean checkFinishLine(Track track, double raceTimeSeconds)`
- `private void completeLap(double raceTimeSeconds)`

**Getters and Setters**

- `String getName()`
- `Vehicle getVehicle()`
- `int getTotalLaps()`
- `int getCurrentLap()`
- `int getNextCheckpointIndex()`
- `boolean isFinished()`
- `double getFinishTime()`
- `void setName(String name)`
- `void setVehicle(Vehicle vehicle)`

Player progression is managed internally to preserve checkpoint order and valid lap completion.

---

#### GameManager.java

Coordinates the race simulation, collision system, race state, and gameplay events.

**Main Attributes**

```java
private Player playerOne;
private Player playerTwo;
private Track track;
private int totalLaps;

private boolean raceStarted;
private boolean raceFinished;

private double countdownRemaining;
private double elapsedTime;

private Player winner;
```

**Constructors**

```java
GameManager(Vehicle v1, Vehicle v2, int totalLaps)

GameManager(Vehicle v1, Vehicle v2, Track track, int totalLaps)
```

**Race Management Methods**

- `void update(double dt)`
- `void checkCollisions(Player player)`
- `void checkProgress(Player player)`
- `void restartRace()`

**Track and Physics Methods**

- `static List<double[]> getTrackCenterline()`
- `private static List<double[]> buildSmoothCenterline()`
- `private static Track createDefaultTrack()`
- `private void constrainToTrackWalls(Vehicle vehicle)`
- `private void resolveVehicleCollision()`
- `private double getVehicleMass(Vehicle v)`
- `private void stepPlayer(Player player, double dt)`

**Reset Methods**

- `private void resetRaceState()`
- `private void resetTrackObjects()`

**Gameplay Event Methods**

| Method | Return Type |
|---|---|
| `consumeCollisionIntensity()` | `double` |
| `consumeBoostTriggered()` | `boolean` |
| `consumeOilSkidTriggered()` | `boolean` |
| `getLastCollisionX()` | `double` |
| `getLastCollisionY()` | `double` |
| `getLastBoostX()` | `double` |
| `getLastBoostY()` | `double` |
| `getLastSkidX()` | `double` |
| `getLastSkidY()` | `double` |

**Getters and State Methods**

- `Player getPlayerOne()`
- `Player getPlayerTwo()`
- `Track getTrack()`
- `int getTotalLaps()`
- `Player getWinner()`
- `double getElapsedTime()`
- `double getCountdownRemaining()`
- `boolean isRaceStarted()`
- `boolean isRaceFinished()`

---

### 4.3 View Package (`view`)

#### MenuScene.java

Manages the main menu, interactive garage, vehicle customization, and race selection.

**Main Attributes**

```java
private final MainApp app;
private final Scene scene;
private final StackPane root = new StackPane();

private final int[] selected = {0, 13};
private int laps = 3;

private final UiAudio uiAudio = new UiAudio();
```

**Constructor**

```java
MenuScene(MainApp app)
```

**Main Methods**

- `Scene getScene()`
- `private void showHome()`
- `private void showGarage()`
- `private void handleStartRace()`
- `private void refreshLapButtons(HBox row)`
- `private int category(int index)`
- `private Image skin(int index)`

**Nested Classes**

- `GarageBay` — Individual player vehicle selection and performance preview.
- `UiAudio` — Menu music and button sound effects.

Vehicle instances are created through `VehicleSkin.create()`.

---

#### RaceScene.java

Manages the real-time game loop, keyboard input, graphical rendering, visual effects, and audio integration.

**Main Attributes**

```java
private final MainApp app;
private final GameManager gameManager;
private final Scene scene;
private final Canvas canvas;
private final GraphicsContext gc;

private final Set<KeyCode> activeKeys;

private final HUD hud;
private final WinnerScreen winnerScreen;
private final SoundEngine soundEngine;

private AnimationTimer gameLoop;
private long lastFrameTime;
private boolean winnerDisplayed;
```

**Constructor**

```java
RaceScene(MainApp app, GameManager gameManager)
```

**Public Methods**

- `Scene getScene()`
- `void start()`
- `void stop()`

**Game Loop and Input Methods**

- `private void setupControls()`
- `private void setupGameLoop()`
- `private void update(double dt)`
- `private void render()`
- `private void processPlayerOneInput(double dt)`
- `private void processPlayerTwoInput(double dt)`

**Main Rendering Methods**

- `private WritableImage createStaticTrackSnapshot()`
- `private void drawEnvironment(GraphicsContext targetGc)`
- `private void drawCircuit(GraphicsContext targetGc)`
- `private void drawGrandstands(GraphicsContext targetGc)`
- `private void drawTrackObjects()`
- `private void drawVehicles()`
- `private void drawCountdownOverlay()`

**Visual Effect Methods**

- `private void spawnCollisionSparks(double cx, double cy, double intensity)`
- `private void spawnTurboSparks(double cx, double cy)`
- `private void spawnOilSplatter(double cx, double cy)`
- `private void updateSkidMarks(double dt)`
- `private void drawSkidMarks()`
- `private void startVictoryCelebration()`
- `private void updateVictoryCelebration(double dt)`
- `private void drawVictoryCelebration()`

**Navigation Methods**

- `private void handleRestart()`
- `private void handleBackToMenu()`

**Nested Classes**

- `SoundEngine`
- `SoundEngine.ActiveSound`
- `SkidMark`
- `ConfettiParticle`
- `Spark`
- `Firework`

The game loop uses an anonymous implementation of JavaFX `AnimationTimer` to update and render each frame.

---

#### HUD.java

Displays live race information using JavaFX components.

**Constructor**

```java
HUD()
```

**Public Methods**

- `Node getNode()`
- `void update(GameManager gameManager)`

**Displayed Information**

- Player names and vehicle labels.
- Current lap and total laps, starting at lap 1.
- Vehicle speed and progress indicators.
- Estimated gear and engine RPM.
- Nitro activation status.
- Elapsed race time.
- Countdown and race status.

The HUD receives race information from `GameManager` without modifying gameplay state.

---

#### WinnerScreen.java

Displays race results and provides post-race navigation actions.

**Constructor**

```java
WinnerScreen(Runnable onRestart, Runnable onBackToMenu)
```

**Public Methods**

- `Node getNode()`
- `void showWinner(Player winner)`

**Internal Methods**

- `private void drawPodium(Player winner)`
- `private void playPopInAnimation()`
- `private void playVictoryFanfare()`

Restart and Back to Menu actions are supplied through `Runnable` callbacks.

---

#### VehicleSkin.java

**Type:** Package-Private Final Class

Manages vehicle customization and sprite associations.

**Main Attributes**

```java
private static final Map<Vehicle, String> SKINS = new WeakHashMap<>();
```

- `OPTIONS` — Available vehicle and livery selections.
- `FILES` — Corresponding vehicle sprite filenames.

**Methods**

- `static Vehicle create(String selection)`
- `static String file(Vehicle v, String fallback)`
- `static String label(Vehicle v)`

**Vehicle Selection Mapping**

| Selection Index | Vehicle Class | Liveries |
|---|---|---:|
| 0–6 | `SportsCar` | 7 |
| 7–11 | `Bike` | 5 |
| 12–15 | `Truck` | 4 |
| **Total** | | **16** |

Vehicle customization preserves the original performance characteristics of each vehicle subclass.

---

#### RacingArt.java

**Type:** Package-Private Final Class

Provides shared graphical rendering and image management utilities.

**Main Attribute**

```java
private static final Map<String, Image> IMAGES = new HashMap<>();
```

**Methods**

- `static Image image(String file)`
- `static ImagePattern texture(String name, double tile)`
- `static void vehicle(GraphicsContext gc, String kind, Color team, boolean braking, Vehicle vehicle)`

Images are cached to avoid repeated resource loading during rendering.

---

#### RacingAmbience.java

**Type:** Package-Private Final Class

Manages dynamic vehicle engine sounds, crowd ambience, and prerecorded racing commentary.

**Main Methods**

```java
void update(
    Vehicle first,
    Vehicle second,
    boolean throttle1,
    boolean throttle2,
    boolean started,
    boolean finished
)
```

- `void reset(Vehicle first, Vehicle second)`
- `State snapshot()`
- `int nextSample(State s)`

**Nested Classes**

- `State` — Immutable audio state snapshot.
- `EngineVoice` — Individual engine sound generation and simulated gear changes.

Audio processing uses a dedicated mixing thread managed by `RaceScene.SoundEngine`.

---

## 5. Shared Design Decisions

### 5.1 Game Logic

- `Vehicle` manages movement physics and temporary effect timers.
- `Player` manages individual checkpoint progression and lap validation.
- `Track` stores checkpoints, starting positions, finish-line information, and interactive objects.
- `GameManager` coordinates the overall race state, collision physics, countdown, timer, and winner determination.
- `RaceScene` manages graphical rendering, input processing, and gameplay presentation.

### 5.2 Movement and Collision Rules

- Vehicle angles are stored in degrees.
- Movement calculations use radians through `Math.toRadians()`.
- Frame delta time is measured in seconds.
- Both players' inputs are processed during the same frame.
- Driving controls remain disabled until the countdown finishes.
- Track object collisions use circular distance calculations and per-vehicle contact entry tracking.
- Obstacle impacts apply subclass-specific speed reductions and temporary deactivation.
- After the countdown, `GameManager.update(dt)` advances the clock and steps the players in order. If the race is still in progress, it resolves vehicle contact once and updates track-object timers. Once a winner is recorded, the clock stops.
- `resetTrackObjects()` reactivates objects and clears contact history.
- Vehicle-to-vehicle collisions use relative velocity and mass-based calculations.
- Road boundaries are calculated using the racing circuit centerline.
- Boost and oil spill effects cancel each other when activated.

### 5.3 Checkpoint and Lap Rules

- Each player maintains independent race progress.
- The default track contains four ordered checkpoints.
- All checkpoints must be passed before crossing the finish line.

**Valid Lap Sequence**

`Checkpoint 0 → Checkpoint 1 → Checkpoint 2 → Checkpoint 3 → Finish Line`

- Completing a non-final lap resets the checkpoint index.
- Completing the final lap records the player's finish time.
- The first player to complete all required laps wins.
- Restarting the race resets player progress and temporary effects.

### 5.4 User Interface Integration

- `MainApp` manages scene transitions and application navigation.
- `MenuScene` passes selected vehicles and lap count to `MainApp.startRace()`.
- `RaceScene` creates and integrates `HUD` and `WinnerScreen`.
- The HUD is refreshed through `hud.update(gameManager)`.
- The winner is displayed through `winnerScreen.showWinner(gameManager.getWinner())`.
- Restart and Back to Menu actions use `Runnable` callbacks.
- `HUD` and `WinnerScreen` remain independent of the game loop.

### 5.5 Graphics and Audio Integration

- `VehicleSkin` manages vehicle customization and sprite associations.
- `RacingArt` handles shared image loading, caching, and graphical rendering.
- `RacingAmbience` generates dynamic racing audio.
- `RaceScene` coordinates visual and audio effects with gameplay events.
- Audio processing uses immutable race-state snapshots.
- Graphical and audio effects preserve the underlying vehicle physics.

---

## 6. Constants & Configuration

### 6.1 Game Management Constants

| Constant | Value | Defined In |
|---|---:|---|
| `COUNTDOWN_SECONDS` | 3.0 | `GameManager` |
| `ROAD_HALF_WIDTH` | 60.0 | `GameManager` |
| `OBSTACLE_RADIUS` | 24.0 | `GameManager` |
| `WALL_BOUNCE_SPEED_FACTOR` | 0.85 | `GameManager` |
| `VEHICLE_HALF_SIZE` | 16.0 | `GameManager` |
| `VEHICLE_COLLISION_RADIUS` | 17.0 | `GameManager` |
| `COLLISION_RESTITUTION` | 0.65 | `GameManager` |
| `VEHICLE_COLLISION_RADIUS` | 18.0 | `TrackObject` |
| `MIN_CHECKPOINTS` | 4 | `Track` |
| `MAX_CHECKPOINTS` | 6 | `Track` |
| `MAX_PLAYERS` | 2 | `Track` |

The two vehicle collision radius constants serve different purposes. `GameManager` uses its radius for vehicle-to-vehicle collisions, while `TrackObject` uses its radius for vehicle-to-object collisions.

### 6.2 Default Gameplay Configuration

| Property | Value |
|---|---:|
| Base Width | 1280 |
| Base Height | 720 |
| Minimum Selectable Laps | 1 |
| Maximum Selectable Laps | 5 |
| Default Laps | 3 |
| Default Checkpoints | 4 |
| Barrier cooldown | 1.0 second minimum |
| Barrier breakup / fade-in | 0.25 / 0.35 seconds |
| Clearance needed to return | Both vehicle centers at least 54 units away |
| Boost Duration | 2.0 seconds |
| Oil Spill Duration | 1.0 second |
| Boost Speed Multiplier | 1.4 |
| Oil Spill Speed Multiplier | 0.55 |
| Maximum Frame Delta Time | 0.05 seconds |
| Vehicle Liveries | 16 |
| Audio Sample Rate | 44100 Hz |

Lap selection values are defined in `MenuScene`. Default track object durations are supplied during track creation inside `GameManager.createDefaultTrack()`.

### 6.3 Vehicle Mass Configuration

| Vehicle Class | Relative Mass |
|---|---:|
| `SportsCar` | 1.2 |
| `Truck` | 2.2 |
| `Bike` | 0.7 |

Vehicle mass values are managed through `GameManager.getVehicleMass(Vehicle v)`.

---

## 7. Resource Management

All graphical and audio resources are stored inside the following directory:

```text
src/view/assets/
```

### Graphical Resources

- Vehicle sprites.
- `barrier.png` for breakable obstacles.
- Asphalt textures.
- Grass textures.
- Concrete textures.
- Main menu artwork.
- Circuit preview images.

### Audio Resources

| Resource | Purpose |
|---|---|
| `menu_loop.wav` | Main menu background music. |
| `ui_click.wav` | User interface button interaction sound. |
| `crowd_loop.wav` | Stadium crowd ambience. |
| `race_commentary.wav` | Prerecorded racing commentary. |

Additional engine sounds, collision effects, countdown tones, and victory audio are generated programmatically.

### Resource Rules

- Use classpath-based resource loading.
- Avoid hardcoded absolute resource paths.
- Keep asset filenames consistent with their Java references.
- Reuse cached images during graphical rendering.
- Maintain the correct association between vehicle selections and sprite filenames.
- Stop active race audio processing when leaving the race scene.

---

## 8. GitHub Collaboration Rules

- Follow the class assignments documented in [CLASS_RESPONSIBILITIES.md](CLASS_RESPONSIBILITIES.md).
- Coordinate modifications to shared classes before changing their implementation.
- Preserve compatibility between the `model`, `view`, and `app` packages.
- Resolve model dependencies before integrating graphical components.
- Use clear and descriptive commit messages.
- Test affected functionality before merging changes.
- Update documentation whenever shared classes, constructors, methods, or relationships change.
- Keep generated build files and local IDE configuration outside version control.

### Ignored Directories

```gitignore
/build/
/dist/
/nbproject/private/
```

### Commit Message Examples

```text
Implement vehicle movement and steering mechanics
Add track objects and collision detection
Implement checkpoint progression and lap validation
Update race management and collision physics
Develop JavaFX application and user interface
Implement race scene and real-time game loop
Add vehicle customization and interactive garage
Enhance stadium graphics and racing environment
Integrate dynamic engine audio and race commentary
Redesign HUD and winner screen
Update project documentation and class diagrams
```

### Shared Component Coordination

| Components | Integration Purpose |
|---|---|
| `Vehicle` & `TrackObject` | Collision detection and temporary effects. |
| `Track` & `Player` | Checkpoint validation and lap progression. |
| `Player` & `GameManager` | Race progress and winner determination. |
| `GameManager` & `RaceScene` | Race simulation, collision events, and graphical feedback. |
| `MainApp` & `MenuScene` | Application navigation and race initialization. |
| `RaceScene` & `HUD` | Live race information updates. |
| `RaceScene` & `WinnerScreen` | Winner presentation and race navigation. |
| `VehicleSkin` & `RacingArt` | Vehicle customization and sprite rendering. |
| `RaceScene` & `RacingAmbience` | Dynamic racing audio and sound integration. |

---

## 9. Documentation References

| Document | Purpose |
|---|---|
| [README.md](README.md) | Project overview, features, controls, installation, and setup instructions. |
| [CLASS_RESPONSIBILITIES.md](CLASS_RESPONSIBILITIES.md) | Class responsibilities, team assignments, and individual contributions. |
| [CLASS_DIAGRAM.md](CLASS_DIAGRAM.md) | UML class relationships, inheritance, associations, and dependencies. |
| [PROJECT_CONVENTIONS.md](PROJECT_CONVENTIONS.md) | Coding standards, shared APIs, configuration, and integration rules. |

---

**Top-Down Racing Game | Programming II | Fall 2026**
