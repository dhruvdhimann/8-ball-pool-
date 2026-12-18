# 🎱 8-Ball Pool Game – Java Swing

A feature-rich 2D 8-Ball Pool desktop game developed using **Java Swing, AWT, and Graphics2D**. Inspired by the classic Miniclip 8-Ball Pool experience, this project combines realistic physics simulation, interactive aiming mechanics, smooth rendering, and complete 8-ball rule implementation.

The game focuses on recreating an engaging pool experience with accurate ball movements, collision physics, trajectory prediction, and realistic gameplay mechanics.

## 🚀 Features

### 🎮 Gameplay Mechanics
- Complete 8-Ball Pool game rules.
- Solids and Stripes ball classification.
- Turn-based gameplay mechanics.
- Foul detection and handling.
- Ball-in-hand functionality after applicable fouls.
- Black 8-ball winning and losing conditions.
- Cue ball positioning and shooting mechanics.

### ⚙️ Physics Engine
- Realistic 2D ball movement and simulation.
- Elastic collision detection between pool balls.
- Momentum transfer during ball collisions.
- Friction and gradual velocity reduction.
- Physics sub-stepping for improved simulation stability.
- Accurate collision response and ball separation.
- Realistic cushion and wall collision handling.

### 🎯 Advanced Aiming System
- Interactive cue stick aiming.
- Raycast-based trajectory prediction.
- Ghost-ball aiming technique for shot alignment.
- Predicted ball direction and collision visualization.
- Real-time aiming feedback.

### 🎨 Graphics and User Interface
- Custom 2D rendering using Java Graphics2D.
- Java Swing-based desktop interface.
- Pool table and ball rendering.
- Smooth visual updates.
- Interactive mouse-based controls.
- Custom game visuals and animations.

### 🔊 Sound Effects
- Procedurally generated sound effects.
- Ball-to-ball collision sounds.
- Cue strike and gameplay audio feedback.
- Sound effects synchronized with game events.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Java Swing | Desktop GUI development |
| Java AWT | Graphics and event handling |
| Graphics2D | Custom 2D rendering |
| OOP | Game architecture and object management |
| 2D Physics | Collision and movement simulation |
| Raycasting | Trajectory prediction |

## 🧠 Core Technical Concepts

This project demonstrates practical implementation of several programming and game development concepts:

1. **Object-Oriented Programming:** Organizing game components and their behavior using classes and objects.
2. **Collision Detection:** Detecting interactions between balls and table boundaries.
3. **Elastic Collision Physics:** Calculating velocity changes when balls collide.
4. **Friction Simulation:** Gradually reducing ball velocity to simulate realistic movement.
5. **Raycasting:** Predicting possible ball trajectories before taking a shot.
6. **Ghost Ball Algorithm:** Calculating the ideal contact position for aiming at a target ball.
7. **Event Handling:** Managing mouse interactions and player actions.
8. **Real-Time Rendering:** Updating and drawing game elements during gameplay.

## 🎯 Game Rules

The game follows traditional 8-ball pool rules:

- Players aim to pocket their assigned group of balls: Solids or Stripes.
- Players continue their turns according to the game rules.
- Fouls are detected and handled appropriately.
- Ball-in-hand mechanics allow cue ball repositioning after applicable fouls.
- The 8-ball must be pocketed under the correct conditions to win.
- Incorrectly pocketing the 8-ball results in a loss under applicable rules.

## 💻 Installation and Setup

### Prerequisites
- Java Development Kit (JDK 8 or later).
- IntelliJ IDEA, Eclipse, or NetBeans.
- Basic knowledge of Java.

### Steps to Run

1. Clone the repository:

   ```bash
   git clone https://github.com/YOUR-USERNAME/8-ball-pool-.git
   ```

2. Open the project in your preferred Java IDE.

3. Locate the main Java class containing the application entry point.

4. Run the main class.

5. Start playing!

## 📂 Project Structure

```text
8-ball-pool/
│
├── src/
│   ├── Main.java
│   ├── GamePanel.java
│   ├── Ball.java
│   ├── CueStick.java
│   ├── PhysicsEngine.java
│   ├── CollisionHandler.java
│   └── ...
│
├── assets/
│   └── ...
│
└── README.md
```

*Note: The structure above is an illustrative example. Adjust it to match the actual repository files.*

## 🌟 Learning Outcomes

Through this project, I explored and implemented:

- Advanced Java programming concepts.
- Desktop application development using Java Swing.
- Real-time 2D graphics rendering.
- Physics-based game mechanics.
- Collision detection and response algorithms.
- Mathematical calculations for trajectory prediction.
- Event-driven programming.
- Object-oriented software design.

## 🔮 Future Improvements

- Multiplayer gameplay support.
- AI-based opponent with different difficulty levels.
- Player scoring and statistics.
- Multiple table designs and customization.
- Improved animations and visual effects.
- Game replay and shot history.
- Enhanced sound and gameplay settings.

## 👨‍💻 Developer

Developed as a Java-based game development project to explore object-oriented programming, 2D graphics, physics simulation, and interactive desktop application development.

**If you like this project, consider giving the repository a ⭐!**

---
