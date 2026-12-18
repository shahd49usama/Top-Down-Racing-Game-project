# Class Diagram – Top-Down Racing Game

This document illustrates the UML class structure, relationships, inheritance hierarchies, and dependencies of the Top-Down Racing Game.

The project contains **20 top-level classes and 1 interface across 21 Java source files** in three packages, `app`, `model`, and `view`.

The diagrams are divided into six sections to improve readability and highlight the relationships between different game systems.

## 📑 Table of Contents

1. [Vehicle Hierarchy](#1-vehicle-hierarchy)
2. [Track Objects and Collision System](#2-track-objects-and-collision-system)
3. [Game Management and Race Progression](#3-game-management-and-race-progression)
4. [Application and User Interface](#4-application-and-user-interface)
5. [Vehicle Customization and Graphics](#5-vehicle-customization-and-graphics)
6. [Dynamic Audio System](#6-dynamic-audio-system)
7. [Nested Classes](#7-nested-classes)
8. [UML Relationship Reference](#8-uml-relationship-reference)

---

## 1. Vehicle Hierarchy

The abstract `Vehicle` class defines shared movement mechanics, vehicle attributes, and temporary effects.

`SportsCar`, `Truck`, and `Bike` inherit these properties and provide individual performance characteristics.

```mermaid
classDiagram
    direction TB

    class Vehicle {
        <<abstract>>
        -String name
        -double x
        -double y
        -double speed
        -double angle
        -double maxSpeed
        -double acceleration
        -double handling
        -double boostTimer
        -double controlLossTimer
        +accelerate(double dt) void
        +brakeOrReverse(double dt) void
        +applyFriction(double dt) void
        +steerLeft(double dt) void
        +steerRight(double dt) void
        +update(double dt) void
        +activateBoost(double duration) void
        +loseControl(double duration) void
        +resetForRace(double x, double y, double angle) void
        +onCollision() void*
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

    Vehicle <|-- SportsCar
    Vehicle <|-- Truck
    Vehicle <|-- Bike
```

### Design Notes

- `Vehicle` is an abstract parent class.
- Each subclass initializes its performance attributes through `super(...)`.
- All subclasses override the abstract `onCollision()` method.
- `SportsCar` retains 35% of its current speed (65% reduction), `Truck` retains 60% (40% reduction), and `Bike` retains 20% (80% reduction).
- Vehicle-to-vehicle collision calculations are handled separately by `GameManager`.

| Vehicle | Maximum Speed | Acceleration | Handling | Relative Mass |
|---|---:|---:|---:|---:|
| `SportsCar` | 340 | 275 | 165 | 1.2 |
| `Truck` | 250 | 150 | 120 | 2.2 |
| `Bike` | 310 | 235 | 230 | 0.7 |

---

## 2. Track Objects and Collision System

The `Collidable` interface defines the shared collision contract.

The abstract `TrackObject` class implements this interface and provides reusable collision detection functionality, while its subclasses implement individual effects.

```mermaid
classDiagram
    direction TB

    class Collidable {
        <<interface>>
        +isCollidingWith(Vehicle v) boolean
        +applyEffect(Vehicle v) void
    }

    class TrackObject {
        <<abstract>>
        -double x
        -double y
        -double radius
        -boolean active
        -Set~Vehicle~ contacts
        +setActive(boolean active) void
        ~beginsContact(Vehicle v) boolean
        +update(double dt, Vehicle first, Vehicle second) void
        +isCollidingWith(Vehicle v) boolean
        +applyEffect(Vehicle v) void*
    }

    class Obstacle {
        -double remaining
        -nearby(Vehicle v) boolean
        +update(double dt, Vehicle first, Vehicle second) void
        +getRemaining() double
        +applyEffect(Vehicle v) void
    }

    class Boost {
        -double boostDuration
        +getBoostDuration() double
        +applyEffect(Vehicle v) void
    }

    class OilSpill {
        -double duration
        +applyEffect(Vehicle v) void
    }

    Collidable <|.. TrackObject
    TrackObject <|-- Obstacle
    TrackObject <|-- Boost
    TrackObject <|-- OilSpill

    Obstacle ..> Vehicle : onCollision
    Boost ..> Vehicle : activateBoost
    OilSpill ..> Vehicle : loseControl
```

### Collision Behavior

| Class | Vehicle Interaction | Default Effect |
|---|---|---|
| `Obstacle` | `onCollision()` | Reduces current speed according to vehicle type and temporarily deactivates. |
| `Boost` | `activateBoost()` | Raises the maximum speed limit by 40% for 2 seconds. |
| `OilSpill` | `loseControl()` | Locks steering for 1 second while the vehicle keeps its heading. |

`beginsContact(Vehicle v)` applies each effect once per vehicle on entry. A barrier hit disables that barrier for both drivers. It returns after one second if the area is clear. While either vehicle is within 54 units of its center, the timer holds at a minimum of 0.35 seconds. Once the barrier returns, either driver can hit it again.

The collision system demonstrates interface implementation, abstraction, inheritance, and runtime polymorphism through `applyEffect(Vehicle v)`.

---

## 3. Game Management and Race Progression

`GameManager` coordinates the race simulation and manages two players.

Each `Player` maintains independent race progress and drives a selected `Vehicle`. The `Track` stores checkpoints, interactive objects, starting positions, and the finish line.

```mermaid
classDiagram
    direction TB

    class GameManager {
        -double countdownRemaining
        -double elapsedTime
        -Player winner
        +GameManager(Vehicle v1, Vehicle v2, int totalLaps)
        +GameManager(Vehicle v1, Vehicle v2, Track track, int totalLaps)
        +update(double dt) void
        +checkProgress(Player player) void
        +checkCollisions(Player player) void
        +restartRace() void
        +getTotalLaps() int
        +getElapsedTime() double
        +getWinner() Player
        -resolveVehicleCollision() void
        -constrainToTrackWalls(Vehicle vehicle) void
    }

    class Player {
        -String name
        -int totalLaps
        -int currentLap
        -int nextCheckpointIndex
        -double finishTime
        +getCurrentLap() int
        +Player(String name, Vehicle vehicle, int totalLaps)
        +getName() String
        +updateProgress(Track track, double raceTimeSeconds) boolean
        +allCheckpointsPassed(Track track) boolean
        +resetProgress() void
    }

    class Track {
        -List~Checkpoint~ checkpoints
        -List~TrackObject~ trackObjects
        -Checkpoint finishLine
        +Track(String name, double width, double height)
        +getCheckpoint(int index) Checkpoint
        +getCheckpointCount() int
        +getFinishLine() Checkpoint
        +getTrackObjects() List~TrackObject~
        +isInsideBounds(double px, double py) boolean
        +isValid() boolean
    }

    class Checkpoint {
        -int id
        +getId() int
        +contains(double px, double py) boolean
        +isVehicleInside(Vehicle vehicle) boolean
    }

    GameManager "1" *-- "2" Player : creates
    GameManager --> "1" Track : uses
    Player --> "1" Vehicle : drives
    Player ..> Track : checks progress
    Track *-- "4..6" Checkpoint : ordered checkpoints
    Track *-- "1" Checkpoint : finish line
    Track o-- "0..*" TrackObject : stores
```

### Design Notes

- `GameManager` supports both default and externally supplied track configurations.
- Each race contains two players.
- Each player is associated with one vehicle.
- A valid track contains between four and six ordered checkpoints and a separate finish line.
- `Player.updateProgress()` validates individual checkpoint and lap progression.
- `GameManager` determines the winner and manages the overall race state.
- Road boundary constraints are calculated using the circuit centerline.

### Default Lap Validation

A player must complete the following sequence before receiving lap credit:

**Checkpoint 0 → Checkpoint 1 → Checkpoint 2 → Checkpoint 3 → Finish Line**

---

## 4. Application and User Interface

`MainApp` manages application startup, scene navigation, and responsive layout scaling.

`RaceScene` coordinates the game loop, keyboard input, graphical rendering, HUD updates, and winner presentation.

```mermaid
classDiagram
    direction TB

    class MainApp {
        -Stage primaryStage
        -RaceScene currentRaceScene
        +start(Stage primaryStage) void
        +showMenu() void
        +startRace(Vehicle v1, Vehicle v2, int laps) void
        -setResponsiveScene(Scene originalScene) void
    }

    class MenuScene {
        -int[] selected
        -int laps
        +MenuScene(MainApp app)
        -showHome() void
        -showGarage() void
        -handleStartRace() void
        +getScene() Scene
    }

    class RaceScene {
        -Canvas canvas
        -AnimationTimer gameLoop
        -Set~KeyCode~ activeKeys
        +RaceScene(MainApp app, GameManager gameManager)
        +start() void
        +stop() void
        +getScene() Scene
        -processPlayerOneInput(double dt) void
        -processPlayerTwoInput(double dt) void
        -update(double dt) void
        -render() void
        -handleRestart() void
        -handleBackToMenu() void
    }

    class HUD {
        +getNode() Node
        +update(GameManager gameManager) void
    }

    class WinnerScreen {
        -Runnable onRestart
        -Runnable onBackToMenu
        +getNode() Node
        +showWinner(Player winner) void
    }

    Application <|-- MainApp

    MainApp ..> MenuScene : creates
    MenuScene --> MainApp : requests race

    MainApp ..> GameManager : creates
    MainApp --> RaceScene : starts and stops

    RaceScene --> MainApp : returns to menu
    RaceScene --> GameManager : advances
    RaceScene ..> Obstacle : reads respawn timer

    RaceScene *-- HUD
    RaceScene *-- WinnerScreen

    HUD ..> GameManager : reads
    WinnerScreen ..> Player : displays
```

### Integration Notes

- `MainApp` extends JavaFX `Application`.
- `MenuScene` manages vehicle selection, customization, and lap selection.
- `RaceScene` owns the JavaFX `AnimationTimer` game loop.
- Both players' keyboard inputs are processed during the same frame.
- `GameManager` updates the race simulation.
- `HUD.update(GameManager gameManager)` reads each driver’s current lap, vehicle label and speed, plus the shared race clock. The clock freezes at the finish.
- `WinnerScreen` receives the winning player through `showWinner(Player winner)`.
- Restart and Back to Menu actions are supplied through `Runnable` callbacks.

---

## 5. Vehicle Customization and Graphics

`VehicleSkin` manages vehicle creation and livery selection, while `RacingArt` provides reusable graphical resources and rendering functionality.

Both classes are package-private final classes inside the `view` package.

```mermaid
classDiagram
    direction TB

    class VehicleSkin {
        ~create(String selection) Vehicle$
        ~file(Vehicle v, String fallback) String$
        ~label(Vehicle v) String$
    }

    class RacingArt {
        ~image(String file) Image$
        ~texture(String name, double tile) ImagePattern$
    }

    MenuScene ..> VehicleSkin : creates vehicles
    MenuScene ..> RacingArt : previews

    HUD ..> VehicleSkin : reads labels

    RaceScene ..> RacingArt : draws vehicles
    WinnerScreen ..> RacingArt : draws podium vehicle

    RacingArt ..> VehicleSkin : finds sprite

    VehicleSkin ..> SportsCar : creates
    VehicleSkin ..> Truck : creates
    VehicleSkin ..> Bike : creates
```

### Vehicle Customization

| Vehicle Class | Available Liveries |
|---|---:|
| `SportsCar` | 7 |
| `Bike` | 5 |
| `Truck` | 4 |
| **Total** | **16** |

### Graphical Integration

- `VehicleSkin` associates vehicle instances with their selected sprite filenames using `WeakHashMap`.
- `RacingArt` caches images using `HashMap`.
- `MenuScene` displays vehicle previews and customization options.
- `RaceScene` renders vehicles, graphical textures, shadows, and brake lights.
- `HUD` displays the selected vehicle labels.
- `WinnerScreen` displays the winning vehicle with its selected livery.

Vehicle customization preserves the performance characteristics of each vehicle subclass.

---

## 6. Dynamic Audio System

`RacingAmbience` manages dynamic engine sound generation, background crowd audio, and prerecorded racing commentary.

`SoundEngine`, a nested class inside `RaceScene`, manages audio mixing and simultaneous sound playback.

```mermaid
classDiagram
    direction TB

    class SoundEngine {
        ~start() void
        ~play(short[] samples) void
        ~shutdown() void
        -mixLoop() void
    }

    class RacingAmbience {
        -State state
        ~reset(Vehicle first, Vehicle second) void
        ~snapshot() State
        ~nextSample(State s) int
    }

    RaceScene *-- SoundEngine
    RaceScene ..> RacingAmbience : updates race state

    SoundEngine *-- "0..*" ActiveSound : mixes effects
    SoundEngine *-- RacingAmbience

    RacingAmbience --> State : publishes snapshot
    RacingAmbience *-- "2" EngineVoice : synthesizes engines
    RacingAmbience ..> Vehicle : reads speed and boost
```

### Audio System Notes

- Each vehicle has an independent synthesized engine sound.
- Engine pitch changes according to vehicle speed and acceleration input.
- Simulated gear changes affect engine audio.
- Crowd sounds and prerecorded race commentary are mixed with engine sounds.
- `SoundEngine` processes multiple sound effects through a dedicated mixing thread.
- `State` provides immutable audio information to the mixing thread.
- `ActiveSound` tracks the playback progress of individual sound effects.

---

## 7. Nested Classes

The project includes **10 named nested classes** used for user interface components, graphical effects, and audio processing.

| Parent Class | Nested Class | Purpose |
|---|---|---|
| `MenuScene` | `GarageBay` | Individual vehicle selection panel and graphical preview. |
| `MenuScene` | `UiAudio` | Menu background music and button sounds. |
| `RaceScene` | `SoundEngine` | Audio mixing and playback management. |
| `RaceScene.SoundEngine` | `ActiveSound` | Individual sound playback state. |
| `RaceScene` | `SkidMark` | Vehicle skid mark rendering. |
| `RaceScene` | `ConfettiParticle` | Victory confetti animation. |
| `RaceScene` | `Spark` | Collision, turbo, and oil effect particles. |
| `RaceScene` | `Firework` | Victory firework animation. |
| `RacingAmbience` | `State` | Immutable audio state snapshot. |
| `RacingAmbience` | `EngineVoice` | Individual engine sound synthesis. |

`RaceScene` also contains an anonymous implementation of JavaFX `AnimationTimer` that manages frame timing and continuous game updates.

Nested classes, anonymous classes, and external JavaFX classes are excluded from the top-level project class count.

---

## 8. UML Relationship Reference

### Relationship Types

| Relationship | Mermaid Syntax | Project Example |
|---|---|---|
| Inheritance | `<\|--` | `SportsCar` extends `Vehicle`. |
| Interface Implementation | `<\|..` | `TrackObject` implements `Collidable`. |
| Composition | `*--` | `RaceScene` creates and owns its `HUD`. |
| Aggregation | `o--` | `Track` stores externally created `TrackObject` instances. |
| Association | `-->` | `Player` is associated with a `Vehicle`. |
| Dependency | `..>` | `RacingArt` uses `VehicleSkin` to retrieve sprite information. |

### Visibility Modifiers

| Symbol | Meaning |
|---|---|
| `+` | Public |
| `-` | Private |
| `#` | Protected |
| `~` | Package-Private |
| `*` | Abstract Method |
| `$` | Static Member |

### Multiplicity

| Notation | Meaning |
|---|---|
| `1` | Exactly one instance |
| `2` | Exactly two instances |
| `0..*` | Zero or more instances |
| `4..6` | Between four and six instances |

---

## 9. Project Structure Summary

| Package | Concrete Classes | Abstract Classes | Interfaces | Java Source Files |
|---|---:|---:|---:|---:|
| `app` | 1 | 0 | 0 | 1 |
| `model` | 10 | 2 | 1 | 13 |
| `view` | 7 | 0 | 0 | 7 |
| **Total** | **18** | **2** | **1** | **21** |

The diagrams focus on the main attributes, methods, and relationships required to understand the project architecture.

Some classes appear in multiple diagrams to illustrate their interactions with different systems. Each top-level class is counted only once.

---

## 10. Documentation References

| Document | Purpose |
|---|---|
| [README.md](README.md) | Project overview, features, controls, and installation instructions. |
| [CLASS_RESPONSIBILITIES.md](CLASS_RESPONSIBILITIES.md) | Class responsibilities, nested classes, and team contributions. |
| [PROJECT_CONVENTIONS.md](PROJECT_CONVENTIONS.md) | Detailed attributes, constructors, method signatures, and coding conventions. |
| [CLASS_DIAGRAM.md](CLASS_DIAGRAM.md) | UML class structure, relationships, and system dependencies. |

---

**Top-Down Racing Game | Programming II | Fall 2026**
