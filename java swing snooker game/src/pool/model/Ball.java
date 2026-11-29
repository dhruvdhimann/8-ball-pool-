package pool.model;

import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Ball {
    public static final double RADIUS = 13.0; // standard visual radius in px
    public static final double DIAMETER = RADIUS * 2.0;

    private int number;
    private BallType type;
    private Color primaryColor;
    private double x;
    private double y;
    private double vx;
    private double vy;
    private boolean potted;
    private double scale = 1.0; // for pocket drop shrink effect

    public Ball(int number, double x, double y) {
        this.number = number;
        this.x = x;
        this.y = y;
        this.vx = 0.0;
        this.vy = 0.0;
        this.potted = false;
        this.scale = 1.0;
        initTypeAndColor();
    }

    private void initTypeAndColor() {
        if (number == 0) {
            type = BallType.CUE;
            primaryColor = new Color(245, 247, 248);
        } else if (number == 8) {
            type = BallType.EIGHT;
            primaryColor = new Color(20, 20, 22);
        } else if (number >= 1 && number <= 7) {
            type = BallType.SOLID;
            primaryColor = getStandardColor(number);
        } else {
            type = BallType.STRIPE;
            primaryColor = getStandardColor(number - 8);
        }
    }

    public static Color getStandardColor(int baseIndex) {
        switch (baseIndex) {
            case 1: return new Color(241, 196, 15);  // 1 & 9: Yellow
            case 2: return new Color(33, 115, 185);  // 2 & 10: Blue
            case 3: return new Color(225, 45, 45);   // 3 & 11: Red
            case 4: return new Color(130, 48, 160);  // 4 & 12: Purple
            case 5: return new Color(243, 134, 32);  // 5 & 13: Orange
            case 6: return new Color(28, 145, 75);   // 6 & 14: Green
            case 7: return new Color(125, 28, 28);   // 7 & 15: Maroon
            default: return Color.GRAY;
        }
    }

    public void render(Graphics2D g2) {
        if (potted && scale <= 0.01) return;

        double r = RADIUS * scale;
        double drawX = x - r;
        double drawY = y - r;
        double d = r * 2.0;

        // Save original transform and clip
        Shape origClip = g2.getClip();
        Composite origComp = g2.getComposite();

        // 1. Subtle drop shadow on the felt
        if (scale > 0.3) {
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fill(new Ellipse2D.Double(drawX + 3 * scale, drawY + 4 * scale, d, d * 0.95));
        }

        // Circular clipping area for the ball sphere
        Shape ballShape = new Ellipse2D.Double(drawX, drawY, d, d);

        if (type == BallType.STRIPE) {
            // White body
            g2.setColor(new Color(245, 245, 245));
            g2.fill(ballShape);

            // Colored stripe across the middle
            g2.setClip(ballShape);
            g2.setColor(primaryColor);
            double stripeH = d * 0.52;
            g2.fillRect((int) drawX - 2, (int) (y - stripeH / 2.0), (int) d + 4, (int) stripeH);
            g2.setClip(origClip);
        } else {
            // Solid color body
            g2.setColor(primaryColor);
            g2.fill(ballShape);
        }

        // Number badge (circle + number)
        if (type != BallType.CUE) {
            double badgeR = r * 0.44;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(x - badgeR, y - badgeR, badgeR * 2, badgeR * 2));

            // Number text
            g2.setColor(Color.BLACK);
            int fontSize = Math.max(8, (int) (11 * scale));
            g2.setFont(new Font("Arial", Font.BOLD, fontSize));
            String text = String.valueOf(number);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (int) (x - fm.stringWidth(text) / 2.0);
            int ty = (int) (y + fm.getAscent() / 2.0 - 2);
            g2.drawString(text, tx, ty);

            // Little underline bar for 6 and 9
            if ((number == 6 || number == 9) && scale > 0.7) {
                g2.fillRect((int) (x - 3), (int) (y + 4), 6, 1);
            }
        } else {
            // Cue ball subtle red dots (Aramith Pro Cup style)
            if (scale > 0.6) {
                g2.setColor(new Color(180, 20, 20, 160));
                double dotR = 1.5 * scale;
                g2.fill(new Ellipse2D.Double(x - dotR, y - dotR, dotR * 2, dotR * 2));
            }
        }

        // 3D Sphere Specular Lighting Highlight & Ambient Shading
        g2.setClip(ballShape);
        // Radial gradient highlight from top-left
        float highlightRadius = (float) (r * 1.5);
        Point highlightCenter = new Point((int) (x - r * 0.35), (int) (y - r * 0.35));
        RadialGradientPaint gloss = new RadialGradientPaint(
                highlightCenter,
                highlightRadius,
                new float[]{0.0f, 0.45f, 1.0f},
                new Color[]{
                        new Color(255, 255, 255, 175),
                        new Color(255, 255, 255, 30),
                        new Color(0, 0, 0, 140)
                }
        );
        g2.setPaint(gloss);
        g2.fill(ballShape);

        // Restore context
        g2.setClip(origClip);
        g2.setComposite(origComp);
    }

    public int getNumber() { return number; }
    public BallType getType() { return type; }
    public Color getPrimaryColor() { return primaryColor; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getVx() { return vx; }
    public void setVx(double vx) { this.vx = vx; }

    public double getVy() { return vy; }
    public void setVy(double vy) { this.vy = vy; }

    public boolean isPotted() { return potted; }
    public void setPotted(boolean potted) { this.potted = potted; }

    public double getScale() { return scale; }
    public void setScale(double scale) { this.scale = scale; }

    public double getSpeed() {
        return Math.hypot(vx, vy);
    }
}
