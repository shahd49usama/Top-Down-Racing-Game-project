# Class Diagram – Top-Down Racing Game

The following diagram represents the agreed class structure and relationships (17 classes + 1 interface across the `app`, `model`, and `view` packages).

```mermaid
classDiagram

    %% ==================== APP PACKAGE ====================
    class MainApp {
        -Stage primaryStage
        +start(Stage stage) void
        +showMenu() void
        +startRace(Vehicle v1, Vehicle v2, int laps) void
        +main(String[] args) void
    }

    %% ==================== MODEL PACKAGE ====================
    class Collidable {
        <<interface>>
        +isCollidingWith(Vehicle v)* boolean
        +applyEffect(Vehicle v)* void
    }

    class Vehicle {
        <<abstract>>
        -String name
        -double x
        -double y
        -double speed
        -double maxSpeed
        -double acceleration
        -double handling
        -double angle
        -double boostTimer
        -double controlLossTimer
        +Vehicle(String name, double maxSpeed, double acceleration, double handling)
        +accelerate(double dt) void
        +brakeOrReverse(double dt) void
        +applyFriction(double dt) void
        +steerLeft(double dt) void
        +steerRight(double dt) void
        +update(double dt) void
        +activateBoost(double duration) void
        +loseControl(double duration) void
        +resetForRace(double x, double y, double angle) void
        +onCollision()* void
        +getName() String
        +getX() double
        +getY() double
        +getSpeed() double
        +getAngle() double
        +isBoosted() boolean
        +hasControl() boolean
        +setPosition(double x, double y) void
        +setSpeed(double speed) void
    }

    class SportsCar {
        +SportsCar()
        +onCollision() void
    }

    class Truck {
        +Truck()
        +onCollision() void
    }

    class Bike {
        +Bike()
        +onCollision() void
    }

    class TrackObject {
        <<abstract>>
        #double x
        #double y
        #double radius
        #boolean active
        +TrackObject(double x, double y, double radius)
        +getX() double
        +getY() double
        +getRadius() double
        +isActive() boolean
        +setActive(boolean active) void
        +isCollidingWith(Vehicle v) boolean
        +applyEffect(Vehicle v)* void
    }

    class Obstacle {
        +Obstacle(double x, double y, double radius)
        +applyEffect(Vehicle v) void
    }

    class Boost {
        -double duration
        +Boost(double x, double y, double radius, double duration)
        +applyEffect(Vehicle v) void
    }

    class OilSpill {
        -double duration
        +OilSpill(double x, double y, double radius, double duration)
        +applyEffect(Vehicle v) void
    }

    class Checkpoint {
        -int checkpointId
        -double x
        -double y
        -double width
        -double height
        +Checkpoint(int id, double x, double y, double width, double height)
        +getCheckpointId() int
        +containsPosition(double x, double y) boolean
    }

    class Track {
        -double trackWidth
        -double trackHeight
        -List~Checkpoint~ checkpoints
        -List~TrackObject~ trackObjects
        +Track()
        +initializeTrack() void
        +isOnTrack(double x, double y) boolean
        +resetObjects() void
        +getCheckpoints() List~Checkpoint~
        +getTrackObjects() List~TrackObject~
    }

    class Player {
        -String playerName
        -Vehicle vehicle
        -int currentLap
        -int nextCheckpointIndex
        -boolean finished
        -double finishTime
        +Player(String playerName, Vehicle vehicle)
        +resetProgress() void
        +getPlayerName() String
        +getVehicle() Vehicle
        +getCurrentLap() int
        +getNextCheckpointIndex() int
        +isFinished() boolean
        +getFinishTime() double
        +setCurrentLap(int lap) void
        +setNextCheckpointIndex(int index) void
        +setFinished(boolean finished) void
        +setFinishTime(double time) void
    }

    class GameManager {
        -Player playerOne
        -Player playerTwo
        -Track track
        -int totalLaps
        -boolean raceStarted
        -boolean raceFinished
        -double countdownRemaining
        -double elapsedTime
        -Player winner
        +GameManager(Vehicle v1, Vehicle v2, int totalLaps)
        +update(double dt) void
        +checkCollisions(Player player) void
        +checkProgress(Player player) void
        +restartRace() void
        +getPlayerOne() Player
        +getPlayerTwo() Player
        +getTrack() Track
        +getWinner() Player
        +getElapsedTime() double
        +getCountdownRemaining() double
        +isRaceStarted() boolean
        +isRaceFinished() boolean
    }

    %% ==================== VIEW PACKAGE ====================
    class MenuScene {
        -Scene scene
        -ComboBox~String~ playerOneVehicle
        -ComboBox~String~ playerTwoVehicle
        -ComboBox~Integer~ lapSelection
        -Button startButton
        +MenuScene(MainApp app)
        +getScene() Scene
        -createVehicle(String type) Vehicle
        -handleStartRace() void
    }

    class RaceScene {
        -Scene scene
        -Canvas canvas
        -GameManager gameManager
        -AnimationTimer gameLoop
        -Set~KeyCode~ activeKeys
        -HUD hud
        -WinnerScreen winnerScreen
        +RaceScene(MainApp app, GameManager gameManager)
        +getScene() Scene
        -handleInput(double dt) void
        -render() void
        -showWinnerOverlay() void
    }

    class HUD {
        +HUD()
        +getNode() Node
        +update(GameManager gameManager) void
    }

    class WinnerScreen {
        -Runnable onRestart
        -Runnable onBackToMenu
        +WinnerScreen(Runnable onRestart, Runnable onBackToMenu)
        +getNode() Node
        +showWinner(Player winner) void
    }

    %% ==================== RELATIONSHIPS ====================
    Vehicle <|-- SportsCar
    Vehicle <|-- Truck
    Vehicle <|-- Bike

    Collidable <|.. TrackObject : implements
    TrackObject <|-- Obstacle
    TrackObject <|-- Boost
    TrackObject <|-- OilSpill

    Track *-- Checkpoint : contains
    Track *-- TrackObject : contains
    Player o-- Vehicle : drives
    GameManager *-- Player : manages two
    GameManager *-- Track : owns

    MainApp --> MenuScene : launches
    MainApp --> RaceScene : launches
    MenuScene --> MainApp : navigates
    RaceScene --> MainApp : navigates
    RaceScene --> GameManager : displays and updates
    RaceScene *-- HUD : integrates
    RaceScene *-- WinnerScreen : integrates
    HUD --> GameManager : reads race information
    WinnerScreen --> Player : displays winner
```

## Responsibility Notes

1. **GameManager:** Coordinates the overall race state, manages the pre-race countdown and elapsed race timer, validates checkpoint and lap progression, checks track-object collisions, and determines the winner.
2. **Track:** Owns both the ordered `Checkpoint` list and the `TrackObject` list, and provides track boundary checks. Other classes access track objects through `Track`.
3. **RaceScene:** Runs the JavaFX `AnimationTimer` game loop, processes both players' keyboard inputs (`WASD` and `Arrow` keys), renders the track and vehicles, updates the HUD, displays the countdown/GO indicator, and coordinates displaying the winner through `WinnerScreen`. It delegates game-state updates to `GameManager` and does not own countdown, timer, or lap-counting logic.
4. **Vehicle:** Encapsulates vehicle attributes and core movement mechanics (`accelerate`, `brakeOrReverse`, `applyFriction`, `steerLeft`, `steerRight`, and `update`), while delegating polymorphic collision penalties to subclasses (`SportsCar`, `Truck`, `Bike`).
5. **Collidable & TrackObject:** `Collidable` defines the shared collision contract (`isCollidingWith` and `applyEffect`), which `TrackObject` implements for shared collision detection while delegating specific effects polymorphically to `Obstacle`, `Boost`, and `OilSpill`.
6. **HUD:** Displays live race information such as player names, current laps, vehicle speeds, elapsed race time, and countdown information. It receives updates through `update(GameManager gameManager)` and does not implement race logic.
7. **WinnerScreen:** Displays the winner's name and finish time and provides Restart and Back to Menu actions. It receives the winner through `showWinner(Player winner)` and executes the supplied `Runnable` callbacks without directly managing `GameManager` or application navigation.

## Important Implementation Notes

- Vehicle `angle` is stored in degrees and converted to radians (`Math.toRadians`) when updating `x` and `y` positions.
- Both players' inputs (`WASD` for Player 1 and `Arrow` keys for Player 2) must be processed in the same frame update inside `RaceScene`.
- Vehicles cannot move before the pre-race countdown finishes (`gameManager.isRaceStarted()`).
- Boost duration is approximately 2 seconds, and OilSpill control-loss duration is approximately 1 second.
- Temporary effect timers (`boostTimer` and `controlLossTimer`) automatically count down and expire inside `Vehicle.update(dt)`.
- Track boundary detection must represent the closed circuit's actual boundaries, not just the screen dimensions.
- Package isolation must be maintained: classes inside `model` must not import any `javafx.*` packages.
- `HUD` and `WinnerScreen` are UI components integrated into `RaceScene`; they do not own the game loop or race logic.
- The `WinnerScreen` receives Restart and Back to Menu actions through `Runnable` callbacks.

The diagram and `PROJECT_CONVENTIONS.md` must be updated together if the team agrees to change any shared class, attribute, method, or relationship.
