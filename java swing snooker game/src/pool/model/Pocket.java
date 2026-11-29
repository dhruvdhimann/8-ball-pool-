package pool.model;

public class Pocket {
    private final double x;
    private final double y;
    private final double radius;
    private final double dropRadius;
    private final boolean isCorner;

    public Pocket(double x, double y, double radius, double dropRadius, boolean isCorner) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.dropRadius = dropRadius;
        this.isCorner = isCorner;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public double getDropRadius() { return dropRadius; }
    public boolean isCorner() { return isCorner; }
}
