# 🏎️ Top-Down Racing Game

A local two-player racing game built with **Java and JavaFX**. Two drivers share one keyboard and compete on a closed night circuit called **Neon Night Circuit**.

## 📌 Project Overview

Choose **Quick Race** to start with the current settings or **Enter Garage** to compare vehicles, preview liveries, and select the number of laps.

Each driver must pass four checkpoints in order and then cross the finish line. A shortcut that skips a checkpoint earns no lap credit. The first driver to complete all required laps wins.

## 🎯 Project Objectives

- Apply abstraction, inheritance, encapsulation, and polymorphism to a playable Java application.
- Process both players’ keyboard inputs in the same frame.
- Model vehicle movement, track boundaries, collisions, and temporary effects.
- Use JavaFX to render the circuit, animate vehicles, and display live race information.
- Keep race rules in `model` and presentation, input, and navigation in `view` and `app`.

## 🎮 Game Features

### 1. Vehicle Selection (`MenuScene` & `VehicleSkin`)

- Each player has a separate garage panel with a vehicle preview and performance statistics.
- The garage offers **16 liveries** across three vehicle classes (7 SportsCar, 5 Bike, and 4 Truck). Each livery changes the appearance of its vehicle while retaining that class’s driving characteristics.
- Players can select **1 to 5 laps**. The default is **3 laps**.
- On a fresh menu, **Quick Race** pairs an Arctic Blue GT with a Red Race Truck.

### 2. Racing System (`RaceScene` & `GameManager`)

- A three-second countdown ends with **GO!** and enables driving controls.
- `RaceScene` uses a JavaFX `AnimationTimer` to process input, update the simulation, and draw each frame.
- Vehicles accelerate, brake, reverse, and steer. Releasing both acceleration and braking keys applies friction.
- When vehicles touch, `GameManager` separates them. If they are moving toward each other, it adjusts their speeds based on relative motion and mass.

### 3. Racing Track (`Track` & `Checkpoint`)

- The default circuit, **Neon Night Circuit**, measures **1280 × 720** and has two starting positions, four ordered checkpoints, and a separate finish line.
- A valid lap follows **0 → 1 → 2 → 3 → Finish**. Each player tracks their own next checkpoint.
- `Track` validates the layout against the rectangular play area. `GameManager` uses the circuit’s centerline to keep vehicles within the road boundaries.
- Each time a vehicle crosses a road boundary, the game moves it back inside the permitted area and reduces its speed by 15%.

### 4. Vehicles (`Vehicle` Hierarchy)

Three subclasses extend the abstract `Vehicle` class. The table shows their base statistics and the relative masses used for vehicle-to-vehicle collisions.

| Vehicle class | Liveries | Max speed | Acceleration | Handling (°/s) | Relative mass |
|---|---:|---:|---:|---:|---:|
| `SportsCar` | 7 | 340 | 275 | 165 | 1.2 |
| `Truck` | 4 | 250 | 150 | 120 | 2.2 |
| `Bike` | 5 | 310 | 235 | 230 | 0.7 |

The **SportsCar** has the highest top speed and acceleration. The **Truck** has the greatest mass and the slowest steering. The **Bike** turns the fastest.

All three classes override `onCollision()`. `SportsCar` retains 35% of its current speed (65% reduction), `Truck` retains 60% (40% reduction), and `Bike` retains 20% (80% reduction).

### 5. Track Objects (`Collidable` & `TrackObject` Hierarchy)

The abstract `TrackObject` class implements `Collidable` and provides a shared collision test. Each subclass defines its own `applyEffect(Vehicle)` behavior.

| Object | Count on the default circuit | Effect |
|---|---:|---|
| `Obstacle` | 2 | Calls `onCollision()` to reduce speed according to vehicle type, then temporarily deactivates. |
| `Boost` | 3 | Gives an immediate speed increase and raises the speed limit to 140% of the base maximum for 2 seconds. |
| `OilSpill` | 2 | Locks steering for 1 second and preserves the current heading. The forward speed limit drops to 55% of the base maximum during the skid. |

Boost and oil effects cancel each other. `beginsContact(Vehicle v)` applies each effect once per vehicle on entry. A barrier hit disables that barrier for both drivers. It returns after one second if the area is clear. While either vehicle is within 54 units of its center, the timer holds at a minimum of 0.35 seconds. Once the barrier returns, either driver can hit it again.

### 6. Race Management (`GameManager` & `Player`)

- `GameManager` manages the countdown, elapsed race time, collisions, and winner selection.
- `Player.updateProgress()` checks the next checkpoint and validates the finish-line crossing for each driver.
- Completing a lap resets the checkpoint sequence for the next lap. Completing the final lap records the winner’s time and freezes the race clock.
- **Restart** keeps the selected vehicles and lap count, resets both players, reactivates track objects and clears their contact history, and starts a new countdown. **Back to Menu** opens a fresh menu.

### 7. User Interface (`HUD` & `WinnerScreen`)

- The **HUD** displays player names, vehicle labels, speed, the current lap, elapsed time, and race status. It also shows estimated gear, RPM, and nitro status.
- The counter starts at `1 / 3` in a three-lap race, advances to `2 / 3` after the first valid lap and stays at `3 / 3` at the finish.
- **WinnerScreen** shows the winner’s name, vehicle, and finish time on a podium. Its buttons trigger callbacks supplied by `RaceScene`.
- `MainApp` scales the 1280 × 720 layout to fit the window while preserving the aspect ratio.

### 8. Bonus Features

- **Vehicle Animation** — `RacingArt` draws the selected sprites, shadows, and brake lights. Vehicles rotate with their heading.
- **Steering and Movement** — The handling value controls the turning rate. `Vehicle.update()` uses `Math.cos` and `Math.sin` to move along the current heading.
- **Barrier impacts** — The barrier splits into two fading pieces. Sparks, impact audio and a brief screen shake mark the hit. The barrier fades back in during the final 0.35 seconds of its cooldown.
- **Race Effects** — Skid marks, sparks, oil splashes, and screen shake provide visual feedback during the race.
- **Audio** — `RacingAmbience` mixes two synthesized engines with crowd sounds and prerecorded commentary. The game also includes menu music, countdown tones, and sound effects for collisions, boosts, and skids.
- **Victory Celebration** — The winner’s podium appears with confetti, fireworks, and a fanfare.

## 🛠️ Technologies Used

| Component | Technology |
|---|---|
| Programming Language | Java 25 |
| User Interface and Rendering | JavaFX 25, Canvas, AnimationTimer |
| Audio | Java Sound API (`javax.sound.sampled`) |
| IDE | Apache NetBeans |
| Build Tool | Apache Ant |
| Version Control | Git and GitHub |

## 🧠 Object-Oriented Programming Concepts

The project contains **20 top-level classes and 1 interface in 21 Java source files**. The classes include **18 concrete classes** and **2 abstract classes**.

| Concept | Application |
|---|---|
| Abstraction | `Collidable` defines a collision contract. The abstract classes `Vehicle` and `TrackObject` define shared state and behavior. |
| Inheritance | `SportsCar`, `Truck`, and `Bike` extend `Vehicle`. `Obstacle`, `Boost`, and `OilSpill` extend `TrackObject`. |
| Encapsulation | `Player` keeps lap progress and finish state private. `Track` exposes unmodifiable views of its checkpoint and track-object lists. |
| Polymorphism | `GameManager` calls `applyEffect(Vehicle)` through a `TrackObject` reference. The object’s runtime type determines whether the vehicle slows down, accelerates, or skids. |

The `model` package contains the game logic and has no `javafx.*` imports.

## 🎮 Controls

| Action | Player 1 | Player 2 |
|---|---|---|
| Accelerate | `W` | `Up Arrow` |
| Brake / Reverse | `S` | `Down Arrow` |
| Steer Left | `A` | `Left Arrow` |
| Steer Right | `D` | `Right Arrow` |

## 🚀 Getting Started

### Prerequisites

- Install **JDK 25** to match the source and target versions in [project.properties](nbproject/project.properties).
- Download the **JavaFX 25 SDK** for your operating system and processor architecture.
- Install **Apache NetBeans** with Java and Apache Ant support.

### Installation & Running

1. Clone the repository.

   ```bash
   git clone https://github.com/shahd49usama/Top-Down-Racing-Game-project.git
   ```

2. In NetBeans, choose **File → Open Project** and select the cloned folder containing `build.xml`.

3. Open **Project Properties → Libraries**. The project references a Java platform named `java_fx`. If NetBeans cannot find it, select your local JDK 25 and add the JavaFX SDK libraries for compilation.

4. Under **Project Properties → Run**, set the main class to `app.MainApp`. Add the following VM options, replacing the example Windows path with your JavaFX SDK’s `lib` directory.

   ```text
   --module-path "C:\javafx-sdk-25\lib" --add-modules javafx.controls
   ```

5. Keep the images and WAV files in `src/view/assets/` so the application can load them from the classpath.

6. Choose **Clean and Build** (`Shift + F11`), then **Run Project** (`F6`).

## 📂 Project Structure

The **21 Java source files** are organized into **3 packages**.

| Package | Top-level Classes | Interfaces | Java Files |
|---|---:|---:|---:|
| `app` | 1 | 0 | 1 |
| `model` | 12 | 1 | 13 |
| `view` | 7 | 0 | 7 |
| **Total** | **20** | **1** | **21** |

The source files also contain 10 named nested classes and one anonymous `AnimationTimer` implementation. These are counted separately from top-level types.

```text
Top-Down-Racing-Game-project/
│
├── nbproject/
├── src/
│   ├── app/
│   │   └── MainApp.java
│   │
│   ├── model/
│   │   ├── Collidable.java          (Interface)
│   │   ├── Vehicle.java             (Abstract Class)
│   │   ├── SportsCar.java
│   │   ├── Truck.java
│   │   ├── Bike.java
│   │   ├── TrackObject.java         (Abstract Class)
│   │   ├── Obstacle.java
│   │   ├── Boost.java
│   │   ├── OilSpill.java
│   │   ├── Checkpoint.java
│   │   ├── Track.java
│   │   ├── Player.java
│   │   └── GameManager.java
│   │
│   └── view/
│       ├── assets/                  (Images, textures, and audio)
│       ├── MenuScene.java
│       ├── RaceScene.java
│       ├── HUD.java
│       ├── WinnerScreen.java
│       ├── VehicleSkin.java
│       ├── RacingArt.java
│       └── RacingAmbience.java
│
├── .gitignore
├── build.xml
├── manifest.mf
├── README.md
├── CLASS_DIAGRAM.md
├── CLASS_RESPONSIBILITIES.md
└── PROJECT_CONVENTIONS.md
```

### 📚 Project Documentation

- [Class Diagram](CLASS_DIAGRAM.md)
- [Class Responsibilities](CLASS_RESPONSIBILITIES.md)
- [Project Conventions](PROJECT_CONVENTIONS.md)

## 👥 Team Members & Contributions

The project was developed collaboratively by six team members, with responsibilities covering game physics, object-oriented design, race management, user interface development, advanced graphics, audio engineering, and final game integration.

| Team Member | Student ID | Role | Key Contributions |
|---|---|---|---|
| **Arwa Mohamed Ahmed** | 2404026 | Vehicle Physics Developer | Developed the vehicle inheritance hierarchy, movement physics, acceleration, braking, steering mechanics, and temporary vehicle effects. |
| **Eyad Mohamed Abdelsattar** | 2404011 | Collision System Developer | Implemented collision detection, interactive track objects, obstacles, speed boosts, and oil spill mechanics using abstraction and polymorphism. |
| **Jana EL-Sayed Mohamed** | 2404016 | Track & Player System Developer | Developed track data management, checkpoint validation, player progression, lap tracking, starting positions, and finish-line management. |
| **Youssef Haitham ElHariry** | 2404052 | Game Logic Developer | Developed the central game manager, race simulation, circuit generation, countdown, race timer, collision physics, boundary constraints, and winner determination. |
| **Maya Ayman Farouk** | 2404027 | JavaFX Application & UI Developer | Developed the original implementation of `MainApp`, `MenuScene`, `HUD`, and `WinnerScreen`, establishing application navigation, vehicle selection, and core user interface functionality. |
| **Shahd Usama Kassem** | 2404004 | Gameplay, Graphics & Audio Developer | Built `RaceScene` from scratch, implementing the real-time game loop, dual-player keyboard controls, and circuit rendering. Led the game's visual redesign, including the main menu, HUD, and winner screen. Designed all 16 selectable liveries (7 sports cars, 5 motorcycles, and 4 racing trucks) and developed an interactive customization garage. Integrated detailed stadium graphics, dynamic engine audio, racing commentary, and particle-based visual effects into the final gameplay experience. |

For a detailed breakdown of individual responsibilities and assigned classes, see [Class Responsibilities](CLASS_RESPONSIBILITIES.md).

## 📅 Project Information

- **Course:** Programming II
- **Project:** Top-Down Racing Game
- **Academic Term:** Fall 2026
- **Submission Deadline:** December 18, 2026 at 11:59 PM

## 📖 Academic Purpose

This Programming II project demonstrates how Java classes and interfaces work together in a real-time application. The race combines object-oriented design, keyboard input, animation, collision detection, and audio in a single JavaFX program.

---

**Built with Java, JavaFX, and teamwork.** 🏁
