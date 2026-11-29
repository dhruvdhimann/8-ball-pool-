# 8 Ball Pool — Java Swing Edition

A feature-rich **8 Ball Pool** game built from scratch in **Java Swing** and `Graphics2D`, styled and inspired by Miniclip's classic **8 Ball Pool** app.

---

## ✨ Features

- **8 Ball Pool Guideline & Trajectory Predictor**:
  - Continuous raycasting trajectory prediction.
  - Ghost cue ball ring at point of impact.
  - Projected target ball deflection line with directional arrow.
  - Cue ball deflection tangent path.
- **Realistic 2D Physics Engine**:
  - Sub-stepped continuous collision detection (CCD) to eliminate ball tunneling.
  - Momentum and kinetic energy conserving elastic collisions with overlap resolution.
  - Cushion rebounds with dampening restitution.
  - Smooth rolling friction and deceleration.
  - 6 pockets with gravitational suction and ball sinking animations.
- **8 Ball Pool Visual Polish**:
  - 3D ball rendering: Shading, gloss specular highlights, and shadows on the felt.
  - Striped balls (9–15) with colored center bands and white caps; Solids (1–7) and Black 8-Ball.
  - Realistic wooden cue stick with grip, ferrule, and chalked tip.
  - Classic mahogany wood frame with corner chrome trims and diamond sights.
  - Vertical 8 Ball Pool style **Power Meter** on the left edge.
- **Sound Effects (Built-in Synthesizer)**:
  - Procedural sound generation for cue impacts, ball clacks, cushion thuds, and pocket drops without external audio file dependencies.
- **Complete 8-Ball Rules & Game States**:
  - Player 1 vs Player 2 turn switching.
  - First legally pocketed ball assigns **Solids** vs **Stripes**.
  - Top HUD tracking remaining assigned balls for both players.
  - Scratch detection with **Ball-in-Hand** free placement.
  - 8-ball win/loss conditions.
  - Solo Practice mode toggle.

---

## 🎮 Controls

| Action | Control |
|---|---|
| **Aim** | Move the mouse around the cue ball to rotate the cue angle |
| **Power & Shoot** | Click and drag the cue stick backward OR drag the left **POWER** bar, then release |
| **Ball-in-Hand** | Move mouse and click anywhere on the table to place the cue ball after a scratch |
| **Re-rack / Restart** | Press `R` or click **Re-rack** |
| **Solo Practice** | Press `P` or click **Solo Practice** |
| **Toggle Sound** | Press `M` or click **Sound** |

---

## 🚀 How to Run

Run the launch script from the terminal:
```bash
./run.sh
```

Or manually compile and run:
```bash
javac -d bin $(find src -name "*.java")
java -cp bin pool.Main
```
