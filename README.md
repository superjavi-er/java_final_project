# Elemental Benders (COP 2800 Final Project)

A 2D turn-based elemental fighting game built in Java and Java Swing (`Graphics2D`), featuring Player vs Computer and Player vs Player modes, custom elemental animations, and keyboard controls.

## Features
- **Game Modes:** Player vs Computer (AI opponent) and local Player vs Player.
- **Four Elemental Benders:**
  - **Water (`WaterBender`)** — Balanced fighter with stun (`Frost Grip`) and healing (`Healing Tide`).
  - **Earth (`EarthBender`)** — High health/defense with `Rock Armor` and `Quake Stomp`.
  - **Fire (`FireBender`)** — High attack damage including `Flame Dart`, `Blazing Arc`, and `Inferno Burst`.
  - **Air (`AirBender`)** — High chi pool, `Wind Shield` full-dodge guard, and `Cyclone Spin`.
- **Element Advantage Cycle (+25% damage):** `Water > Fire > Air > Earth > Water`.
- **2D Platformer Landscapes & Animations:** Drawn purely with `Graphics2D` (no external image files), with `javax.swing.Timer` attack effects and hit-shake animations.
- **Keyboard & Mouse Controls:**
  - `1`, `2`, `3`: Use Technique 1, 2, or 3 (disabled when chi is too low)
  - `4` or `M`: Meditate (`+25` chi)

## Project Structure
- **Game Logic (Default Package):**
  - `Element.java` — Element enum and advantage multiplier logic
  - `Bender.java` — Abstract base class (`health`, `chi`, `guardPercent`, `stunned`, `useTechnique(...)`)
  - `AirBender.java`, `WaterBender.java`, `EarthBender.java`, `FireBender.java` — Elemental subclasses
  - `Battle.java` — Turn progression, `+5` chi per turn, stun skipping, and AI move selection
- **Swing GUI:**
  - `Main.java` — Application entry point (GUI by default, `--console` for text mode)
  - `GameWindow.java` — Main `JFrame` switching screens via `CardLayout`
  - `MenuPanel.java` — Title screen, mode select, and 4-element character select
  - `BattlePanel.java` — Arena canvas, overhead HP/chi bars, turn indicator, keyboard bindings, and battle log
  - `VictoryPanel.java` — Winner podium screen with Play Again and Quit buttons
  - `BenderRenderer.java` — `Graphics2D` landscapes, character sprites, and technique animations

## How to Run

### Option 1: Run the JAR
```bash
java -jar ElementalBenders.jar
```

### Option 2: Compile and Run from Source
```bash
javac *.java
java Main
```

### Option 3: Original Console Mode
```bash
java Main --console
```
