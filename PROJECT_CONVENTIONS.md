# Project Conventions – Top-Down Racing Game

## 1. Project Information

- **Project:** Top-Down Racing Game
- **Language:** Java
- **GUI Framework:** JavaFX
- **IDE:** NetBeans
- **Build Tool:** Apache Ant
- **Architecture:** Object-Oriented Programming (OOP) — 17 Classes + 1 Interface (18 files total)

## 2. Naming Conventions

All team members must follow the same naming rules:

- **Classes & Interfaces:** PascalCase — `GameManager`, `TrackObject`, `Collidable`
- **Methods:** camelCase — `startRace()`, `accelerate()`, `checkProgress()`
- **Attributes:** camelCase — `playerName`, `boostTimer`, `countdownRemaining`
- **Constants:** UPPER_SNAKE_CASE — `MAX_LAPS`, `BOOST_DURATION`
- **Packages:** lowercase — `app`, `model`, `view`

Do not rename shared classes, interfaces, attributes, or methods without team agreement.

## 3. Package Structure

```text
src
├── app
│   └── MainApp.java
├── model
│   ├── Collidable.java
│   ├── Vehicle.java
│   ├── SportsCar.java
│   ├── Truck.java
│   ├── Bike.java
│   ├── TrackObject.java
│   ├── Obstacle.java
│   ├── Boost.java
│   ├── OilSpill.java
│   ├── Checkpoint.java
│   ├── Track.java
│   ├── Player.java
│   └── GameManager.java
└── view
    ├── MenuScene.java
    ├── RaceScene.java
    ├── HUD.java
    └── WinnerScreen.java
```

## 4. Class Responsibilities and Shared APIs

### 4.1 App Package (`app`)

#### MainApp.java
Extends JavaFX `Application`. Entry point of the application and scene navigator.

**Attributes:**
- `private Stage primaryStage`

**Methods:**
- `start(Stage stage)`
- `showMenu()`
- `startRace(Vehicle v1, Vehicle v2, int laps)`
- `main(String[] args)`

---

### 4.2 Model Package (`model`)

> **Rule:** Classes and interfaces inside `model` must **not** import any `javafx.*` classes.

#### Collidable.java (Interface)
Defines the collision contract for interactive track objects.

**Methods:**
- `boolean isCollidingWith(Vehicle v)`
- `void applyEffect(Vehicle v)`

#### Vehicle.java (Abstract Class)
Abstract parent class for all vehicle types. Encapsulates vehicle properties, movement physics, and temporary effect timers.

**Attributes:**
- `private String name`
- `private double x`
- `private double y`
- `private double speed`
- `private double maxSpeed`
- `private double acceleration`
- `private double handling`
- `private double angle`
- `private double boostTimer`
- `private double controlLossTimer`

**Constructor:**
- `Vehicle(String name, double maxSpeed, double acceleration, double handling)`

**Methods:**
- `accelerate(double dt)`
- `brakeOrReverse(double dt)`
- `applyFriction(double dt)`
- `steerLeft(double dt)`
- `steerRight(double dt)`
- `update(double dt)`
- `activateBoost(double duration)`
- `loseControl(double duration)`
- `resetForRace(double x, double y, double angle)`
- `onCollision()` — abstract method implemented by subclasses.
- `getName()`, `getX()`, `getY()`, `getSpeed()`, `getAngle()`, `isBoosted()`, `hasControl()`
- `setPosition(double x, double y)`, `setSpeed(double speed)`

`angle` is stored in degrees and converted to radians (`Math.toRadians(angle)`) inside `update(double dt)` to update `x` and `y`.

#### SportsCar.java
Extends `Vehicle`. High top speed and acceleration, with a speed and brief control penalty on collision.

- **Constructor:** `SportsCar()`
- **Overrides:** `onCollision()`

#### Truck.java
Extends `Vehicle`. Lower speed and heavier handling, with higher collision resilience.

- **Constructor:** `Truck()`
- **Overrides:** `onCollision()`

#### Bike.java
Extends `Vehicle`. High steering agility (`handling`), with a sharper speed reduction on collision.

- **Constructor:** `Bike()`
- **Overrides:** `onCollision()`

Each vehicle subclass constructor passes its specific stats to `Vehicle` using `super(...)`.

#### TrackObject.java (Abstract Class)
Implements `Collidable`. Base class for all interactive objects placed on the track.

**Attributes:**
- `protected double x`
- `protected double y`
- `protected double radius`
- `protected boolean active`

**Constructor:**
- `TrackObject(double x, double y, double radius)`

**Methods:**
- `getX()`, `getY()`, `getRadius()`, `isActive()`, `setActive(boolean active)`
- `isCollidingWith(Vehicle v)` — checks circular distance collision against the vehicle.
- `applyEffect(Vehicle v)` — abstract method implemented by subclasses.

#### Obstacle.java
Extends `TrackObject`. Triggers the vehicle's polymorphic `onCollision()` behavior upon impact.

- **Constructor:** `Obstacle(double x, double y, double radius)`
- **Overrides:** `applyEffect(Vehicle v)`

#### Boost.java
Extends `TrackObject`. Temporarily increases vehicle speed for approximately 2 seconds.

- **Attributes:** `private double duration`
- **Constructor:** `Boost(double x, double y, double radius, double duration)`
- **Overrides:** `applyEffect(Vehicle v)`

#### OilSpill.java
Extends `TrackObject`. Temporarily disables vehicle steering control for approximately 1 second, causing it to slide.

- **Attributes:** `private double duration`
- **Constructor:** `OilSpill(double x, double y, double radius, double duration)`
- **Overrides:** `applyEffect(Vehicle v)`

#### Checkpoint.java
Represents an ordered zone on the track that players must pass sequentially to validate a lap.

**Attributes:**
- `private int checkpointId`
- `private double x`
- `private double y`
- `private double width`
- `private double height`

**Constructor:**
- `Checkpoint(int id, double x, double y, double width, double height)`

**Methods:**
- `getCheckpointId()`
- `containsPosition(double x, double y)`

#### Track.java
Stores track dimensions, closed-circuit boundaries, ordered checkpoints, and interactive track objects.

**Attributes:**
- `private double trackWidth`
- `private double trackHeight`
- `private List<Checkpoint> checkpoints`
- `private List<TrackObject> trackObjects`

**Constructor:**
- `Track()`

**Methods:**
- `initializeTrack()`
- `isOnTrack(double x, double y)`
- `resetObjects()`
- `getCheckpoints()`
- `getTrackObjects()`

Track boundary detection must represent the closed-circuit track (outer and inner boundaries), not only the outer screen rectangle.

#### Player.java
Represents one player and stores their selected vehicle and race progress.

**Attributes:**
- `private String playerName`
- `private Vehicle vehicle`
- `private int currentLap`
- `private int nextCheckpointIndex`
- `private boolean finished`
- `private double finishTime`

**Constructor:**
- `Player(String playerName, Vehicle vehicle)`

**Methods:**
- `resetProgress()`
- `getPlayerName()`, `getVehicle()`, `getCurrentLap()`, `getNextCheckpointIndex()`, `isFinished()`, `getFinishTime()`
- `setCurrentLap(int lap)`, `setNextCheckpointIndex(int index)`, `setFinished(boolean finished)`, `setFinishTime(double time)`

#### GameManager.java
Manages overall race state, pre-race countdown, elapsed race timer, vehicle updates, collision checks, checkpoint/lap progression, and winner determination.

**Attributes:**
- `private Player playerOne`
- `private Player playerTwo`
- `private Track track`
- `private int totalLaps`
- `private boolean raceStarted`
- `private boolean raceFinished`
- `private double countdownRemaining`
- `private double elapsedTime`
- `private Player winner`

**Constructor:**
- `GameManager(Vehicle v1, Vehicle v2, int totalLaps)`

**Methods:**
- `update(double dt)`
- `checkCollisions(Player player)`
- `checkProgress(Player player)`
- `restartRace()`
- `getPlayerOne()`, `getPlayerTwo()`, `getTrack()`, `getWinner()`
- `getElapsedTime()`, `getCountdownRemaining()`, `isRaceStarted()`, `isRaceFinished()`

Countdown, timer, and lap-counting logic all live inside `GameManager`. Vehicles cannot move until `isRaceStarted()` becomes `true`.

---

### 4.3 View Package (`view`)

#### MenuScene.java
Displays the main menu where both players choose their vehicles and number of laps before starting the race.

**Attributes:**
- `private Scene scene`
- `private ComboBox<String> playerOneVehicle`
- `private ComboBox<String> playerTwoVehicle`
- `private ComboBox<Integer> lapSelection`
- `private Button startButton`

**Constructor:**
- `MenuScene(MainApp app)`

**Methods:**
- `getScene()`
- `private createVehicle(String type)`
- `private handleStartRace()`

#### RaceScene.java
Displays the racing track and vehicles on a `Canvas`, runs the `AnimationTimer` game loop, handles dual-player keyboard controls, updates the live HUD, and displays the post-race winner overlay.

**Attributes:**
- `private Scene scene`
- `private Canvas canvas`
- `private GameManager gameManager`
- `private AnimationTimer gameLoop`
- `private Set<KeyCode> activeKeys`
- `private HUD hud`
- `private WinnerScreen winnerScreen`

**Constructor:**
- `RaceScene(MainApp app, GameManager gameManager)`

**Methods:**
- `getScene()`
- `private handleInput(double dt)`
- `private render()`
- `private showWinnerOverlay()`

**Integration:**
- Creates and integrates the `HUD` and `WinnerScreen`.
- Calls `hud.update(gameManager)` to refresh live race information.
- Calls `winnerScreen.showWinner(winner)` when the race finishes.
- Adds the UI nodes returned by `getNode()` to the appropriate JavaFX layout.
- Keeps game logic in `GameManager`; `RaceScene` handles display, input, and integration.
- Uses `showWinnerOverlay()` to display the winner through `winnerScreen.showWinner(winner)`.
  
Controls:
- **Player 1:** `W`, `A`, `S`, `D`
- **Player 2:** `UP`, `DOWN`, `LEFT`, `RIGHT` (Arrow keys)

Both players' inputs are processed simultaneously in each frame using `activeKeys` (`Set<KeyCode>`). Vehicle graphics rotate according to `vehicle.getAngle()`.

#### HUD.java
Displays live race information during gameplay.

**Constructor:**
- `HUD()`

**Methods:**
- `Node getNode()`
- `void update(GameManager gameManager)`

**Responsibilities:**
- Displays both player names.
- Displays current lap information.
- Displays vehicle speeds.
- Displays elapsed race time.
- Displays countdown information when applicable.
- Updates the displayed information using the provided `GameManager`.
- Must not implement or modify race logic.

Required import:
- `javafx.scene.Node`

#### WinnerScreen.java
Displays the winner information after the race finishes.

**Constructor:**
- `WinnerScreen(Runnable onRestart, Runnable onBackToMenu)`

**Methods:**
- `Node getNode()`
- `void showWinner(Player winner)`

**Responsibilities:**
- Displays the winner's name and finish time.
- Provides a Restart button.
- Provides a Back to Menu button.
- Executes `onRestart` when Restart is clicked.
- Executes `onBackToMenu` when Back to Menu is clicked.
- Must not directly manage `GameManager` or create application scenes.

Required imports:
- `javafx.scene.Node`
- `model.Player`

`Runnable` is used to pass actions to WinnerScreen so that the buttons can trigger the appropriate application behavior without managing navigation themselves.

## 5. Shared Design Decisions

All team members must follow these decisions:

1. `Vehicle` encapsulates its own movement physics (`accelerate`, `brakeOrReverse`, `applyFriction`, `steerLeft`, `steerRight`, `update`) and delegates collision penalties polymorphically to subclasses.
2. `Vehicle` `angle` is stored in degrees and converted to radians when updating `x` and `y`.
3. `Collidable` defines the shared collision contract implemented by `TrackObject` and its subclasses (`Obstacle`, `Boost`, `OilSpill`).
4. `Track` owns both the ordered `Checkpoint` list and the `TrackObject` list.
5. `GameManager` owns the countdown, race timer, lap validation, collision orchestration, and winner determination.
6. `RaceScene` runs the `AnimationTimer` loop, processes `WASD` + `Arrow` keys simultaneously, renders the `Canvas`, HUD, countdown/GO indicator, and winner overlay, and delegates game logic to `GameManager`.
7. A lap counts only after checkpoints are passed in sequential order (`0 -> 1 -> 2 -> ...`).
8. Boost lasts approximately 2.0 seconds, and OilSpill control loss lasts approximately 1.0 second; timers expire automatically inside `Vehicle.update(dt)`.
9. Vehicles cannot move before the countdown finishes (`gameManager.isRaceStarted()`).
10. Package isolation is strictly enforced: `model` never imports `javafx.*`.
11. `HUD` is responsible only for displaying race information and receives updates from `RaceScene` through `update(GameManager gameManager)`.
12. `WinnerScreen` is a UI component inside `RaceScene`, and receives the winner through `showWinner(Player winner)`.
13. `RaceScene` integrates both `HUD` and `WinnerScreen`; neither component owns the game loop or race logic.
14. Restart and Back to Menu actions are passed to `WinnerScreen` as `Runnable` callbacks.

## 6. Constants

Use the following agreed values where applicable:

- `MAX_LAPS = 5`
- `MIN_LAPS = 1`
- `BOOST_DURATION = 2.0`
- `OIL_SPILL_DURATION = 1.0`
- `COUNTDOWN_SECONDS = 3.0`

Keep constants in the class responsible for the relevant behavior (`MenuScene` for lap options, `Track` when spawning `Boost` and `OilSpill` objects, `GameManager` for countdown). Do not create duplicate constants with conflicting values.

## 7. GitHub Collaboration Rules

- Each member works only on their assigned files in `CLASS_RESPONSIBILITIES.md`.
- Merge `model` package files first before integrating `view` package classes (`MenuScene` and `RaceScene`).
- Keep NetBeans build outputs (`/build/`, `/dist/`, `/nbproject/private/`) ignored in `.gitignore`.
- Use clear, descriptive commit messages (e.g., `Add Collidable interface and TrackObject hierarchy`).
- Do not change shared method signatures or constructors without updating `CLASS_DIAGRAM.md` and `PROJECT_CONVENTIONS.md` together.

### Team Assignment

- **Member 1:** `Vehicle`, `SportsCar`, `Truck`, `Bike`
- **Member 2:** `Collidable`, `TrackObject`, `Obstacle`, `Boost`, `OilSpill`
- **Member 3:** `Track`, `Checkpoint`, `Player`
- **Member 4:** `GameManager`
- **Member 5:** `MainApp`, `MenuScene`, `HUD`, `WinnerScreen`
- **Member 6:** `RaceScene`

### Coordination

- Member 3 and Member 4 must coordinate on the integration between `Player` and `GameManager`, especially checkpoint progression, lap validation, and player race progress.
- Member 4 and Member 6 must coordinate on the `GameManager` integration with `RaceScene`.
- Member 5 and Member 6 must follow the shared API contracts for `HUD`, `WinnerScreen`, and `RaceScene` defined in Section 4.3.
- Member 5 and Member 4 must coordinate on race startup, restart behavior, and returning to the menu.
- Any proposed changes to shared APIs must be discussed and agreed upon before implementation.
