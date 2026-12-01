
# 🏎️ Top-Down Racing Game

A 2D multiplayer racing game developed using **Java and JavaFX**, applying Object-Oriented Programming (OOP) concepts through an interactive two-player racing experience.

## 📌 Project Overview

Top-Down Racing Game is a two-player racing game where players compete against each other on a shared closed racing circuit.

Each player selects a vehicle with different performance characteristics, including maximum speed, acceleration, and handling.

Players must navigate the track, pass checkpoints in the correct order, avoid obstacles, and collect speed boosts to complete the required number of laps before their opponent.

The first player to complete all required laps wins the race.

## 🎯 Project Objectives

- Apply Object-Oriented Programming principles in a practical project.
- Develop an interactive graphical application using JavaFX.
- Implement a real-time two-player racing experience.
- Practice inheritance, abstraction, encapsulation, and polymorphism.
- Implement basic 2D movement, animation, and collision detection.
- Maintain clean separation between pure game logic (`model`) and JavaFX presentation (`view` and `app`).

## 🎮 Game Features

### 1. Vehicle Selection (`MenuScene`)

- Two players can independently select their vehicles (`SportsCar`, `Truck`, `Bike`).
- Multiple vehicle types with different performance characteristics.
- Players can choose the required number of laps (`1` to `5` laps).
- Vehicle statistics are displayed before starting the race.

### 2. Racing System (`RaceScene` & `GameManager`)

- Two players compete simultaneously on the same track.
- Each player has independent keyboard controls (`WASD` and `Arrow` keys).
- Gradual acceleration, braking, reversing, friction, and steering.
- A `3-2-1-GO` countdown managed by `GameManager` before vehicles can move.

### 3. Racing Track (`Track` & `Checkpoint`)

- A closed racing circuit with inner and outer boundary detection.
- Ordered checkpoints placed around the track.
- Checkpoints must be passed sequentially (`0 -> 1 -> 2 -> ...`) before counting a lap.
- Off-track movement affects vehicle speed and handling.

### 4. Vehicles (`Vehicle` Hierarchy)

The game includes three distinct vehicle subclasses extending `Vehicle`:

- **SportsCar:** High maximum speed and strong acceleration.
- **Truck:** Lower speed and heavier handling, with higher collision resilience.
- **Bike:** Balanced speed with high steering agility (`handling`).

Each vehicle has its own performance attributes and polymorphic `onCollision()` behavior.

### 5. Track Objects (`Collidable` & `TrackObject` Hierarchy)

- **Obstacle:** Reduces vehicle speed via `onCollision()` upon impact.
- **Boost:** Temporarily increases vehicle speed for approximately `2.0` seconds.
- **OilSpill:** Temporarily disables steering control for approximately `1.0` second, causing the vehicle to slide.
- Track objects implement `Collidable` and use polymorphism to apply distinct effects through `applyEffect(Vehicle)`.

### 6. Race Management (`GameManager` & `Player`)

- Individual lap counters and checkpoint tracking for both players.
- Real-time elapsed race timer.
- Automatic winner detection once a player completes the required laps.
- Post-race winner overlay in `RaceScene` displaying the winner's name and finish time, with **Restart** and **Back to Menu** options.

### 7. Bonus Features

- **Realistic Car Rotation:** Vehicles rotate visually on the `Canvas` according to their current angle.
- **Realistic Movement & Steering:** Vehicle displacement follows its heading angle using trigonometric calculations (`Math.cos` and `Math.sin`).
- **Handling-Based Steering:** Each vehicle's `handling` attribute directly scales its turning rate.
- **Oil Spills:** Interactive track hazard that temporarily disables steering control and causes sliding.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **GUI Framework:** JavaFX
- **IDE:** `Apache NetBeans`
- **Version Control:** Git & GitHub
- **Build Tool:** `Apache Ant`

## 🧠 Object-Oriented Programming Concepts

The project consists of **15 classes and 1 interface (16 files total)** demonstrating the four main OOP principles:

| Concept       | Application                                                                                   |
| ------------- | --------------------------------------------------------------------------------------------- |
| Abstraction   | `Collidable` interface and abstract `Vehicle` and `TrackObject` base classes.                 |
| Inheritance   | `SportsCar`, `Truck`, and `Bike` extend `Vehicle`; `Obstacle`, `Boost`, and `OilSpill` extend `TrackObject`. |
| Encapsulation | Private/protected fields with controlled access through getters, setters, and domain methods. |
| Polymorphism  | Subclasses override `applyEffect(Vehicle)` and `onCollision()` to execute type-specific behaviors. |

Package isolation is strictly enforced: classes inside `model` contain pure Java game logic without importing `javafx.*`.

## 🎮 Controls

| Action          | Player 1 | Player 2    |
| --------------- | -------- | ----------- |
| Accelerate      | `W`      | `Up Arrow`  |
| Brake / Reverse | `S`      | `Down Arrow`|
| Steer Left      | `A`      | `Left Arrow`|
| Steer Right     | `D`      | `Right Arrow`|

## 🚀 Getting Started

### Prerequisites

Before running the project, make sure you have:

- Java Development Kit (JDK) installed.
- JavaFX SDK configured in Apache NetBeans libraries and VM options.
- Apache NetBeans IDE (with Apache Ant support).

### Installation & Running

1. Clone the repository:

   ```bash
   git clone [https://github.com/shahd49usama/Top-Down-Racing-Game-project.git](https://github.com/shahd49usama/Top-Down-Racing-Game-project.git)
   ```

2. Open the project in **Apache NetBeans** (`File -> Open Project`).

3. Verify the **JavaFX SDK** library path in `Project Properties -> Libraries` and VM options in `Project Properties -> Run`.

4. Clean and Build the project (`Shift + F11`).

5. Run the main application class (`F6`):

   ```text
   app.MainApp
   ```

## 📂 Project Structure

The codebase is organized into **3 packages** containing **15 classes and 1 interface (16 source files)**:

```text
TopDownRacing/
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
│       ├── MenuScene.java
│       └── RaceScene.java
│
├── .gitignore
├── build.xml
├── manifest.mf
├── README.md
├── CLASS_DIAGRAM.md
├── CLASS_RESPONSIBILITIES.md
└── PROJECT_CONVENTIONS.md
```

## 👥 Team Members

| No. | Team Member              | Student ID |
| --- | ------------------------ | ---------- |
| 1   | Shahd Usama Kassem       | 2404004    |
| 2   | Maya Ayman Farouk        | 2404027    |
| 3   | Arwa Mohamed Ahmed       | 2404026    |
| 4   | jana EL-sayed Mohamed    | 2404016    |
| 5   | Eyad Mohamed Abdelsattar | 2404011    |
| 6   | Youssef Haitham ElHariry | 2404052    |

## 📅 Project Information

- **Course:** Programming II
- **Project:** Top-Down Racing Game
- **Academic Term:** Fall 2026
- **Submission Deadline:** December 18, 2026

## 📖 Academic Purpose

This project is developed as part of the Programming II course to demonstrate practical understanding of Java programming, Object-Oriented Design, JavaFX, and basic game development concepts.

---

**Built with Java, JavaFX, and teamwork.** 🏁