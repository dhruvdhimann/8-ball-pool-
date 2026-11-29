package pool.game;

import pool.model.BallType;
import java.awt.Color;

public class Player {
    private final String name;
    private final Color color;
    private BallType assignedType; // SOLID, STRIPE, or null (open table)
    private int score;

    public Player(String name, Color color) {
        this.name = name;
        this.color = color;
        this.assignedType = null;
        this.score = 0;
    }

    public String getName() { return name; }
    public Color getColor() { return color; }
    public BallType getAssignedType() { return assignedType; }
    public void setAssignedType(BallType assignedType) { this.assignedType = assignedType; }
    public int getScore() { return score; }
    public void incrementScore() { this.score++; }
    public void reset() {
        this.assignedType = null;
    }
}
