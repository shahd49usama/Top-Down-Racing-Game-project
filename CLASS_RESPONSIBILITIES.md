# Class Responsibilities – Top-Down Racing Game

This document explains the purpose and main responsibility of each class and interface in the project (17 classes + 1 interface across the `app`, `model`, and `view` packages). It also documents the contribution of each team member and the files they work on.

## 1. Vehicle System (`model`)

| File | Type | Responsibility |
|---|---|---|
| `Vehicle` | Abstract Class | Encapsulates common vehicle attributes (`speed`, `maxSpeed`, `acceleration`, `handling`, `angle`, position) and core movement mechanics (`accelerate`, `brakeOrReverse`, `applyFriction`, `steerLeft`, `steerRight`, `update`). |
| `SportsCar` | Class | Subclass of `Vehicle` featuring high maximum speed and strong acceleration, with a speed and brief control penalty on collision. |
| `Truck` | Class | Subclass of `Vehicle` featuring lower speed and heavier handling, with higher resilience on collision. |
| `Bike` | Class | Subclass of `Vehicle` featuring high steering agility (`handling`) and a sharper speed reduction on collision. |

## 2. Track Objects & Collision System (`model`)

| File | Type | Responsibility |
|---|---|---|
| `Collidable` | Interface | Defines the collision contract (`isCollidingWith` and `applyEffect`) implemented by interactive objects on the track. |
| `TrackObject` | Abstract Class | Implements `Collidable` and stores shared coordinates, collision radius, and active state for objects placed on the track. |
| `Obstacle` | Class | Subclass of `TrackObject` that triggers a vehicle's collision penalty (`onCollision`) upon impact. |
| `Boost` | Class | Subclass of `TrackObject` that temporarily activates a speed boost for a vehicle. |
| `OilSpill` | Class | Subclass of `TrackObject` that temporarily disables a vehicle's steering control, causing it to slide. |

## 3. Track, Checkpoint & Player System (`model`)

| File | Type | Responsibility |
|---|---|---|
| `Track` | Class | Represents the racing track boundaries, layout geometry, ordered checkpoints, and interactive track objects. |
| `Checkpoint` | Class | Represents an ordered trigger zone along the track that players must pass sequentially to validate a completed lap. |
| `Player` | Class | Stores each player's name, selected `Vehicle`, current lap, next checkpoint index, and race finish status/time. |

## 4. Game Management System (`model`)

| File | Type | Responsibility |
|---|---|---|
| `GameManager` | Class | Manages overall race state, pre-race countdown, elapsed race timer, vehicle updates, collision checks, checkpoint/lap progression, and winner determination. |

## 5. JavaFX User Interface & Application Entry (`view` & `app`)

| File | Type | Responsibility |
|---|---|---|
| `MainApp` | Class (`app`) | Application entry point that launches JavaFX and handles switching between `MenuScene` and `RaceScene`. |
| `MenuScene` | Class (`view`) | Displays the main menu where both players select their vehicles, choose the number of laps, and start the race. |
| `RaceScene` | Class (`view`) | Displays the racing track and vehicles on a `Canvas`, runs the `AnimationTimer` game loop, processes dual-player keyboard input (`WASD` and Arrow keys), integrates and updates the live HUD, and coordinates displaying the winner after the race. |
| `HUD` | Class (`view`) | Displays live race information, including player names, current laps, vehicle speeds, elapsed race time, and countdown information. Receives updates from `RaceScene` through `update(GameManager gameManager)` and does not implement race logic. |
| `WinnerScreen` | Class (`view`) | Displays the winner's name and finish time after the race. Provides Restart and Back to Menu buttons through `Runnable` callbacks without directly managing `GameManager` or application navigation. |

## 6. Team Contributions

This section documents each team member's contribution to the project and the files assigned to them.

| Team Member | Assigned Files | Scope Notes |
|---|---|---|
| Member 1 | `Vehicle`, `SportsCar`, `Truck`, `Bike` | Vehicle hierarchy, movement physics, and polymorphic collision behaviors. |
| Member 2 | `Collidable` (Interface), `TrackObject`, `Obstacle`, `Boost`, `OilSpill` | Collision contract and interactive track hazards/power-ups. |
| Member 3 | `Track`, `Checkpoint`, `Player` | Track boundaries, object placement, ordered checkpoints, and individual player race progress. |
| Member 4 | `GameManager` | Race state management, countdown, race timer, lap counting, collision orchestration, and winner determination. |
| Member 5 | `MainApp`, `MenuScene`, `HUD`, `WinnerScreen` | Application startup, scene navigation, pre-race selection UI, live race information display, and winner screen UI components. |
| Member 6 | `RaceScene` | Race screen integration, `Canvas` graphics rendering, game loop, keyboard controls, HUD updates, and winner display coordination. |

### Contribution Notes

1. Update this section as the project progresses to reflect the actual work completed by each team member.
2. If a class is shared between team members, document each member's actual contribution.
3. If responsibilities change, update the contribution table accordingly.
4. Keep this section consistent with `CLASS_DIAGRAM.md`, `PROJECT_CONVENTIONS.md`, and actual GitHub contributions.

## 7. Project Structure Summary

The project contains **17 classes and 1 interface (18 files total)** organized into three packages (`app`, `model`, `view`) covering five core systems:

- Vehicle System (`model`)
- Track Objects & Collision System (`model`)
- Track, Checkpoint & Player System (`model`)
- Game Management System (`model`)
- JavaFX User Interface & Application Entry (`view` & `app`)

**Documentation References:**

- `README.md`: Project overview, features, requirements, and setup instructions.
- `PROJECT_CONVENTIONS.md`: Class attributes, constructors, method names, signatures, and package structure.
- `CLASS_DIAGRAM.md`: Class relationships and overall system design.
- `CLASS_RESPONSIBILITIES.md`: Class purposes, team assignments, and individual contributions.
