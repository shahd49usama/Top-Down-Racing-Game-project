# Class Responsibilities – Top-Down Racing Game

This document describes the responsibilities of the project's classes, internal components, and team members.

The project consists of **20 top-level classes and 1 interface (21 Java source files)** organized into three packages: `app`, `model`, and `view`.

---

## 1. Vehicle System (`model`)

| Class | Type | Responsibility |
|---|---|---|
| `Vehicle` | Abstract Class | Defines shared vehicle attributes, movement physics, acceleration, braking, steering, friction, temporary effects, and reset functionality. |
| `SportsCar` | Class | Extends `Vehicle` with the highest maximum speed and acceleration. |
| `Truck` | Class | Extends `Vehicle` with lower speed, heavier handling, and greater mass during vehicle-to-vehicle collisions. |
| `Bike` | Class | Extends `Vehicle` with high steering agility and responsive handling. |

All vehicle subclasses inherit common movement mechanics from `Vehicle` and override `onCollision()` to define their obstacle collision response.

---

## 2. Track Objects & Collision System (`model`)

| Class / Interface | Type | Responsibility |
|---|---|---|
| `Collidable` | Interface | Defines the collision contract through `isCollidingWith(Vehicle v)` and `applyEffect(Vehicle v)`. |
| `TrackObject` | Abstract Class | Implements `Collidable` and provides shared coordinates, collision radius, active state, and circular collision detection. |
| `Obstacle` | Class | Resolves collision overlap and stops the vehicle through `onCollision()`. |
| `Boost` | Class | Temporarily increases vehicle speed and raises the maximum speed limit by 40%. |
| `OilSpill` | Class | Temporarily disables steering control, reduces the effective maximum speed, and causes sliding. |

Each concrete track object implements its own `applyEffect(Vehicle v)` behavior through runtime polymorphism.

---

## 3. Track, Checkpoint & Player System (`model`)

| Class | Responsibility |
|---|---|
| `Track` | Stores track dimensions, starting positions, ordered checkpoints, finish line, and interactive track objects. Validates the track configuration and provides controlled access to track data. |
| `Checkpoint` | Represents a rectangular trigger zone and provides position containment and intersection detection. |
| `Player` | Stores player information, selected vehicle, lap progress, next checkpoint index, finish status, and finish time. Handles individual checkpoint progression and lap validation. |

Each player must pass the four default checkpoints sequentially before crossing the finish line to complete a lap.

---

## 4. Game Management System (`model`)

| Class | Responsibility |
|---|---|
| `GameManager` | Coordinates the race simulation, track initialization, countdown, elapsed time, vehicle updates, collision detection, race progression, and winner determination. |

### Main Responsibilities

- Generates the default racing circuit and smooth track centerline.
- Initializes players, starting positions, checkpoints, and track objects.
- Manages the countdown, race timer, and overall race state.
- Handles vehicle-to-vehicle collisions using relative mass and velocity.
- Enforces road boundaries and applies collision penalties.
- Coordinates checkpoint progression and winner detection.
- Provides gameplay event information for visual and audio effects.
- Manages race restart and state reset.

---

## 5. User Interface & Application Entry (`app` & `view`)

| Class | Package | Responsibility |
|---|---|---|
| `MainApp` | `app` | Launches the JavaFX application, manages scene navigation, initializes races, and provides responsive window scaling. |
| `MenuScene` | `view` | Displays the main menu and interactive vehicle garage. Handles vehicle selection, performance previews, lap selection, Quick Race, and menu audio. |
| `RaceScene` | `view` | Runs the `AnimationTimer` game loop, processes simultaneous keyboard input, renders the racing environment, and coordinates gameplay, graphical effects, and audio. |
| `HUD` | `view` | Displays player information, completed laps, vehicle speeds, elapsed time, estimated gear, RPM, nitro status, and race status. |
| `WinnerScreen` | `view` | Displays the winner, finish time, victory podium, and winning vehicle. Provides victory animations, audio, Restart, and Back to Menu functionality. |
| `VehicleSkin` | `view` | Manages 16 selectable vehicle liveries, creates the corresponding vehicle instances, and associates them with graphical resources. |
| `RacingArt` | `view` | Handles image loading, caching, texture generation, vehicle sprite rendering, shadows, and brake-light effects. |
| `RacingAmbience` | `view` | Generates dynamic engine sounds and mixes them with stadium crowd audio and prerecorded racing commentary. |

### Visual & Audio Features

The presentation layer integrates the following features:

- Interactive vehicle garage and graphical customization.
- Detailed night racing circuit and stadium environment.
- Animated spectators, track lighting, and environmental textures.
- Vehicle rotation, shadows, and brake lights.
- Collision sparks, turbo effects, skid marks, and oil splashes.
- Dynamic engine sounds, crowd ambience, and racing commentary.
- Animated countdown and race-start indicators.
- Victory podium, fireworks, confetti, and celebration audio.

---

## 6. Internal Nested Classes

The project includes **10 named nested classes** that support internal graphical, audio, and user interface functionality.

| Parent Class | Nested Class | Responsibility |
|---|---|---|
| `MenuScene` | `GarageBay` | Manages an individual player's vehicle selection panel and performance preview. |
| `MenuScene` | `UiAudio` | Handles menu music and button click sounds. |
| `RaceScene` | `SoundEngine` | Manages audio mixing and simultaneous sound playback. |
| `RaceScene.SoundEngine` | `ActiveSound` | Stores audio samples and playback progress. |
| `RaceScene` | `SkidMark` | Represents vehicle skid marks. |
| `RaceScene` | `ConfettiParticle` | Represents individual victory confetti particles. |
| `RaceScene` | `Spark` | Represents collision, turbo, and oil effect particles. |
| `RaceScene` | `Firework` | Represents victory firework effects. |
| `RacingAmbience` | `State` | Stores an immutable snapshot of race audio information. |
| `RacingAmbience` | `EngineVoice` | Generates individual vehicle engine sounds and simulated gear changes. |

`RaceScene` also contains an anonymous implementation of JavaFX `AnimationTimer` responsible for frame timing, game updates, and rendering.

Nested and anonymous classes are excluded from the top-level source file count.

---

## 7. Team Contributions

The project was developed collaboratively by six team members, with responsibilities distributed across game logic, vehicle physics, user interface development, graphical design, audio systems, and final integration.

| Team Member | Student ID | Assigned Classes | Main Contributions |
|---|---|---|---|
| **Arwa Mohamed Ahmed** | 2404026 | `Vehicle`, `SportsCar`, `Truck`, `Bike` | Vehicle hierarchy, movement physics, acceleration, braking, steering, temporary effects, and vehicle collision responses. |
| **Eyad Mohamed Abdelsattar** | 2404011 | `Collidable`, `TrackObject`, `Obstacle`, `Boost`, `OilSpill` | Collision detection, interactive track objects, obstacle interactions, speed boosts, and oil spill effects. |
| **Jana EL-Sayed Mohamed** | 2404016 | `Track`, `Checkpoint`, `Player` | Track data management, checkpoint validation, starting positions, finish-line management, lap progression, and player information. |
| **Youssef Haitham ElHariry** | 2404052 | `GameManager` | Race management, circuit generation, countdown, timing, collision physics, road boundary constraints, race progression, and winner determination. |
| **Maya Ayman Farouk** | 2404027 | `MainApp`, `MenuScene`, `HUD`, `WinnerScreen` | Developed the original source code and core functionality of the four classes, including application startup, scene navigation, vehicle and lap selection, HUD implementation, and winner screen functionality. |
| **Shahd Usama Kassem** | 2404004 | `RaceScene`, `VehicleSkin`, `RacingArt`, `RacingAmbience` |Developed the advanced version of the game by enhancing the original UI components, redesigning the main menu, HUD, and winner screen, creating and implementing all 16 selectable vehicle designs (7 sports cars, 5 motorcycles, and 4 racing trucks), and implementing the interactive garage, stadium environment, vehicle customization, advanced graphics, dynamic audio, visual effects, and final game integration. |


## 8. Object-Oriented Programming Concepts

| Concept | Implementation |
|---|---|
| **Abstraction** | `Vehicle` and `TrackObject` define shared abstract behavior, while `Collidable` defines a common collision contract. |
| **Inheritance** | `SportsCar`, `Truck`, and `Bike` extend `Vehicle`. `Obstacle`, `Boost`, and `OilSpill` extend `TrackObject`. |
| **Encapsulation** | Private and protected attributes, controlled access methods, input validation, and unmodifiable collection views protect internal game data. |
| **Polymorphism** | Overridden methods such as `applyEffect(Vehicle v)` and `onCollision()` support runtime method dispatch. |

### Separation of Responsibilities

| Package | Purpose |
|---|---|
| `app` | Application startup, stage management, responsive scaling, and scene navigation. |
| `model` | Game logic, vehicle physics, collision detection, track management, and race progression. |
| `view` | JavaFX interfaces, rendering, animation, keyboard input, vehicle customization, and audio processing. |

The `model` package remains independent of JavaFX and contains no `javafx.*` imports.

---

## 9. Project Structure Summary

| Package | Concrete Classes | Abstract Classes | Interfaces | Java Source Files |
|---|---:|---:|---:|---:|
| `app` | 1 | 0 | 0 | 1 |
| `model` | 10 | 2 | 1 | 13 |
| `view` | 7 | 0 | 0 | 7 |
| **Total** | **18** | **2** | **1** | **21** |

---

## 10. Documentation References

| Document | Purpose |
|---|---|
| [README.md](README.md) | Project overview, features, controls, technologies, and setup instructions. |
| [PROJECT_CONVENTIONS.md](PROJECT_CONVENTIONS.md) | Naming conventions, attributes, constructors, method signatures, and shared APIs. |
| [CLASS_DIAGRAM.md](CLASS_DIAGRAM.md) | UML class relationships, inheritance, associations, and dependencies. |
| [CLASS_RESPONSIBILITIES.md](CLASS_RESPONSIBILITIES.md) | Class responsibilities, internal components, and team contributions. |

---

**Top-Down Racing Game | Programming II | Fall 2026**
