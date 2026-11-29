package pool.model;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class Table {
    // Playing area dimensions (standard 2:1 aspect ratio)
    public final double playX;
    public final double playY;
    public final double playWidth;
    public final double playHeight;

    // Outer table frame dimensions
    public final double frameX;
    public final double frameY;
    public final double frameWidth;
    public final double frameHeight;
    public final double railThickness = 48.0;

    private final List<Pocket> pockets = new ArrayList<>();

    public Table(double playX, double playY, double playWidth, double playHeight) {
        this.playX = playX;
        this.playY = playY;
        this.playWidth = playWidth;
        this.playHeight = playHeight;

        this.frameX = playX - railThickness;
        this.frameY = playY - railThickness;
        this.frameWidth = playWidth + railThickness * 2;
        this.frameHeight = playHeight + railThickness * 2;

        initPockets();
    }

    private void initPockets() {
        double cornerRadius = 25.0;
        double cornerDrop = 21.0;
        double sideRadius = 22.0;
        double sideDrop = 18.0;

        // Top Left
        pockets.add(new Pocket(playX + 2, playY + 2, cornerRadius, cornerDrop, true));
        // Top Center
        pockets.add(new Pocket(playX + playWidth / 2.0, playY - 3, sideRadius, sideDrop, false));
        // Top Right
        pockets.add(new Pocket(playX + playWidth - 2, playY + 2, cornerRadius, cornerDrop, true));
        // Bottom Left
        pockets.add(new Pocket(playX + 2, playY + playHeight - 2, cornerRadius, cornerDrop, true));
        // Bottom Center
        pockets.add(new Pocket(playX + playWidth / 2.0, playY + playHeight + 3, sideRadius, sideDrop, false));
        // Bottom Right
        pockets.add(new Pocket(playX + playWidth - 2, playY + playHeight - 2, cornerRadius, cornerDrop, true));
    }

    public List<Pocket> getPockets() {
        return pockets;
    }

    public void render(Graphics2D g2) {
        // 1. Rich Mahogany Wood Outer Frame with Rounded Corners
        RoundRectangle2D outerFrame = new RoundRectangle2D.Double(
                frameX, frameY, frameWidth, frameHeight, 40, 40);

        GradientPaint woodGradient = new GradientPaint(
                (float) frameX, (float) frameY, new Color(54, 28, 14),
                (float) (frameX + frameWidth), (float) (frameY + frameHeight), new Color(28, 14, 6)
        );
        g2.setPaint(woodGradient);
        g2.fill(outerFrame);

        // Frame bevel border
        g2.setColor(new Color(110, 65, 35));
        g2.setStroke(new BasicStroke(3.0f));
        g2.draw(outerFrame);

        // Diamond sight markers on the wooden rails
        renderDiamondSights(g2);

        // 2. Playing Surface Felt (Premium Tournament Deep Blue / Teal Felt)
        Rectangle2D feltRect = new Rectangle2D.Double(playX, playY, playWidth, playHeight);
        GradientPaint feltGradient = new GradientPaint(
                (float) playX, (float) playY, new Color(10, 78, 118),
                (float) (playX + playWidth), (float) (playY + playHeight), new Color(6, 52, 82)
        );
        g2.setPaint(feltGradient);
        g2.fill(feltRect);

        // Subtle inner shadow along the cushions for depth
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRect((int) playX, (int) playY, (int) playWidth, 10);
        g2.fillRect((int) playX, (int) playY, 10, (int) playHeight);
        g2.fillRect((int) playX, (int) (playY + playHeight - 10), (int) playWidth, 10);
        g2.fillRect((int) (playX + playWidth - 10), (int) playY, 10, (int) playHeight);

        // 3. Table Markings: Head String / Baulk Line and Foot Spot
        g2.setColor(new Color(255, 255, 255, 45));
        g2.setStroke(new BasicStroke(1.5f));
        double baulkX = playX + playWidth * 0.25;
        g2.draw(new Line2D.Double(baulkX, playY, baulkX, playY + playHeight));

        // "D" semi-circle at baulk line
        double dRadius = 45.0;
        Arc2D baulkD = new Arc2D.Double(baulkX - dRadius, playY + playHeight / 2.0 - dRadius,
                dRadius * 2, dRadius * 2, 90, 180, Arc2D.OPEN);
        g2.draw(baulkD);

        // Foot Spot (where the apex ball of the rack sits)
        double footSpotX = playX + playWidth * 0.75;
        double footSpotY = playY + playHeight / 2.0;
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fill(new Ellipse2D.Double(footSpotX - 3, footSpotY - 3, 6, 6));

        // 4. Render 6 Pockets (Black interior with metallic chrome/brass rim)
        for (Pocket p : pockets) {
            // Metallic outer rim
            g2.setColor(new Color(180, 185, 195));
            g2.fill(new Ellipse2D.Double(p.getX() - p.getRadius() - 3, p.getY() - p.getRadius() - 3,
                    (p.getRadius() + 3) * 2, (p.getRadius() + 3) * 2));

            // Deep leather/plastic drop hole
            RadialGradientPaint pocketPaint = new RadialGradientPaint(
                    new Point2D.Double(p.getX(), p.getY()),
                    (float) p.getRadius(),
                    new float[]{0.0f, 0.7f, 1.0f},
                    new Color[]{new Color(5, 5, 5), new Color(18, 18, 20), new Color(60, 60, 65)}
            );
            g2.setPaint(pocketPaint);
            g2.fill(new Ellipse2D.Double(p.getX() - p.getRadius(), p.getY() - p.getRadius(),
                    p.getRadius() * 2, p.getRadius() * 2));
        }
    }

    private void renderDiamondSights(Graphics2D g2) {
        g2.setColor(new Color(220, 220, 230, 200));
        double markerSize = 6.0;

        // Top and Bottom Rail Diamonds
        for (int i = 1; i <= 3; i++) {
            double x1 = playX + (playWidth / 4.0) * i;
            if (i == 2) continue; // center has pocket
            drawDiamond(g2, x1, frameY + railThickness / 2.0, markerSize);
            drawDiamond(g2, x1, frameY + frameHeight - railThickness / 2.0, markerSize);
        }

        // Left and Right Rail Diamonds
        for (int i = 1; i <= 3; i++) {
            double y1 = playY + (playHeight / 4.0) * i;
            drawDiamond(g2, frameX + railThickness / 2.0, y1, markerSize);
            drawDiamond(g2, frameX + frameWidth - railThickness / 2.0, y1, markerSize);
        }
    }

    private void drawDiamond(Graphics2D g2, double cx, double cy, double size) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy - size / 2.0);
        p.lineTo(cx + size / 2.0, cy);
        p.lineTo(cx, cy + size / 2.0);
        p.lineTo(cx - size / 2.0, cy);
        p.closePath();
        g2.fill(p);
    }
}
