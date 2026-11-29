package pool.model;

import java.awt.Color;

public enum BallType {
    CUE(0, "Cue", Color.WHITE),
    SOLID(1, "Solid", null),
    EIGHT(8, "8-Ball", Color.BLACK),
    STRIPE(9, "Stripe", null);

    private final int id;
    private final String label;
    private final Color baseColor;

    BallType(int id, String label, Color baseColor) {
        this.id = id;
        this.label = label;
        this.baseColor = baseColor;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public Color getBaseColor() {
        return baseColor;
    }
}
