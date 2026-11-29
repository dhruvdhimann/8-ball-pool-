package pool.ui;

import pool.game.Player;
import pool.game.PoolGame;
import pool.model.Ball;
import pool.model.BallType;
import pool.model.Table;
import pool.physics.TrajectoryPredictor;
import pool.sound.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

public class PoolTablePanel extends JPanel implements MouseListener, MouseMotionListener {
    private final PoolGame game;
    private final Table table;

    // Controls and Aiming
    private double aimAngle = 0.0;
    private double shotPower = 0.0; // 0.0 to 1.0
    private boolean isPullingCue = false;
    private Point dragStartPoint = null;

    // Smooth cue stick strike animation
    private double cueVisualOffset = 0.0; // visual pull-back distance in px
    private boolean isStriking = false;

    // Power Meter dimensions (on the left edge like 8 Ball Pool)
    private final Rectangle2D powerBarBounds = new Rectangle2D.Double(25, 120, 26, 380);
    private boolean isDraggingPowerBar = false;

    // Top HUD Height
    public static final int HUD_HEIGHT = 80;

    public PoolTablePanel(PoolGame game) {
        this.game = game;
        this.table = game.getTable();

        setBackground(new Color(20, 24, 30));
        setFocusable(true);

        addMouseListener(this);
        addMouseMotionListener(this);

        // 60 FPS Game Loop Timer
        Timer timer = new Timer(16, e -> {
            game.updatePhysics();
            updateAnimations();
            repaint();
        });
        timer.start();
    }

    private void updateAnimations() {
        if (isStriking) {
            cueVisualOffset -= 14.0;
            if (cueVisualOffset <= 0.0) {
                cueVisualOffset = 0.0;
                isStriking = false;
            }
        } else if (isPullingCue || isDraggingPowerBar) {
            double targetOffset = 15.0 + shotPower * 110.0;
            cueVisualOffset += (targetOffset - cueVisualOffset) * 0.35;
        } else {
            cueVisualOffset += (15.0 - cueVisualOffset) * 0.2;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Anti-aliasing for smooth circles, lines and text
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // 1. Draw Top HUD
        drawHUD(g2);

        // 2. Draw Table Frame, Felt, Markings and Pockets
        table.render(g2);

        // 3. Draw All Balls
        List<Ball> balls = game.getBalls();
        for (Ball b : balls) {
            b.render(g2);
        }

        // 4. Draw Ball-in-Hand ghost indicator if placing
        Ball cueBall = game.getCueBall();
        if (game.getState() == PoolGame.State.BALL_IN_HAND && cueBall != null) {
            drawBallInHandGuide(g2, cueBall);
        }

        // 5. Draw Aiming Guideline and Ghost Ball (8 Ball Pool signature!)
        if (game.getState() == PoolGame.State.AIMING && cueBall != null && !cueBall.isPotted()) {
            drawAimingTrajectory(g2, cueBall);
            drawCueStick(g2, cueBall);
        }

        // 6. Draw Left Power Meter
        drawPowerMeter(g2);

        // 7. Draw Game Over Overlay
        if (game.getState() == PoolGame.State.GAME_OVER) {
            drawGameOverBanner(g2);
        }
    }

    private void drawAimingTrajectory(Graphics2D g2, Ball cueBall) {
        TrajectoryPredictor.Trajectory traj = TrajectoryPredictor.calculate(
                cueBall, aimAngle, game.getBalls(), table);

        if (traj.ghostCuePos == null) return;

        // 1. Cue ball path (dashed white line)
        Stroke dashed = new BasicStroke(1.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10.0f, new float[]{7.0f, 5.0f}, 0.0f);
        g2.setStroke(dashed);
        g2.setColor(new Color(255, 255, 255, 210));
        g2.draw(new Line2D.Double(traj.start.x, traj.start.y, traj.ghostCuePos.x, traj.ghostCuePos.y));

        // 2. Ghost cue ball ring at point of impact
        g2.setColor(new Color(255, 255, 255, 160));
        g2.setStroke(new BasicStroke(1.5f));
        double r = Ball.RADIUS;
        g2.draw(new Ellipse2D.Double(traj.ghostCuePos.x - r, traj.ghostCuePos.y - r, r * 2, r * 2));

        // 3. Target Ball Launch Vector Guideline
        if (traj.targetBall != null && traj.targetDirection != null) {
            double lineLen = 130.0;
            double endX = traj.targetBall.getX() + traj.targetDirection.x * lineLen;
            double endY = traj.targetBall.getY() + traj.targetDirection.y * lineLen;

            // Target trajectory (bright glowing golden/cyan line)
            g2.setColor(new Color(255, 215, 0, 230));
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new Line2D.Double(traj.targetBall.getX(), traj.targetBall.getY(), endX, endY));

            // Arrow head on target line
            drawArrowHead(g2, traj.targetBall.getX(), traj.targetBall.getY(), endX, endY);

            // 4. Cue Ball Deflection line (short white dashed line)
            if (traj.cueDeflection != null) {
                double cueTanLen = 45.0;
                double tanEndX = traj.ghostCuePos.x + traj.cueDeflection.x * cueTanLen;
                double tanEndY = traj.ghostCuePos.y + traj.cueDeflection.y * cueTanLen;
                g2.setColor(new Color(255, 255, 255, 120));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[]{4, 4}, 0));
                g2.draw(new Line2D.Double(traj.ghostCuePos.x, traj.ghostCuePos.y, tanEndX, tanEndY));
            }
        }
    }

    private void drawArrowHead(Graphics2D g2, double x1, double y1, double x2, double y2) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        double arrowLen = 10.0;
        double a1 = angle - Math.PI / 6.0;
        double a2 = angle + Math.PI / 6.0;

        Path2D arrow = new Path2D.Double();
        arrow.moveTo(x2, y2);
        arrow.lineTo(x2 - arrowLen * Math.cos(a1), y2 - arrowLen * Math.sin(a1));
        arrow.lineTo(x2 - arrowLen * Math.cos(a2), y2 - arrowLen * Math.sin(a2));
        arrow.closePath();
        g2.fill(arrow);
    }

    private void drawCueStick(Graphics2D g2, Ball cueBall) {
        AffineTransform oldTx = g2.getTransform();

        double cueLength = 290.0;
        double tipOffset = Ball.RADIUS + 4.0 + cueVisualOffset;

        // Position at cue ball and rotate opposite to shot direction
        g2.translate(cueBall.getX(), cueBall.getY());
        g2.rotate(aimAngle + Math.PI);

        // 1. Cue Stick Tapered Body
        Path2D stick = new Path2D.Double();
        stick.moveTo(tipOffset, -2.2);
        stick.lineTo(tipOffset + cueLength, -5.5);
        stick.lineTo(tipOffset + cueLength, 5.5);
        stick.lineTo(tipOffset, 2.2);
        stick.closePath();

        // Wooden gradient (Ash wood to darker grip)
        GradientPaint wood = new GradientPaint(
                (float) tipOffset, 0, new Color(225, 195, 140),
                (float) (tipOffset + cueLength), 0, new Color(45, 22, 10)
        );
        g2.setPaint(wood);
        g2.fill(stick);

        // 2. Leather grip section near the back
        double gripStart = tipOffset + cueLength * 0.65;
        double gripLen = cueLength * 0.32;
        g2.setColor(new Color(25, 25, 28));
        g2.fillRect((int) gripStart, -5, (int) gripLen, 10);

        // 3. Ferrule (white collar at the tip)
        g2.setColor(Color.WHITE);
        g2.fillRect((int) tipOffset, -2, 7, 4);

        // 4. Blue Chalk Tip
        g2.setColor(new Color(40, 120, 220));
        g2.fillRect((int) (tipOffset - 2), -2, 2, 4);

        g2.setTransform(oldTx);
    }

    private void drawPowerMeter(Graphics2D g2) {
        // Background container
        RoundRectangle2D barBg = new RoundRectangle2D.Double(
                powerBarBounds.getX() - 6, powerBarBounds.getY() - 25,
                powerBarBounds.getWidth() + 12, powerBarBounds.getHeight() + 45, 18, 18);

        g2.setColor(new Color(15, 18, 24, 210));
        g2.fill(barBg);
        g2.setColor(new Color(60, 68, 80));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(barBg);

        // Label
        g2.setColor(new Color(190, 200, 215));
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        g2.drawString("POWER", (int) powerBarBounds.getX() - 1, (int) powerBarBounds.getY() - 8);

        // Inner slot
        RoundRectangle2D innerSlot = new RoundRectangle2D.Double(
                powerBarBounds.getX(), powerBarBounds.getY(),
                powerBarBounds.getWidth(), powerBarBounds.getHeight(), 10, 10);
        g2.setColor(new Color(8, 10, 14));
        g2.fill(innerSlot);

        // Filled power fill (from bottom to top with Green -> Yellow -> Red gradient)
        if (shotPower > 0.01) {
            double fillHeight = powerBarBounds.getHeight() * shotPower;
            double fillY = powerBarBounds.getY() + powerBarBounds.getHeight() - fillHeight;

            RoundRectangle2D fillRect = new RoundRectangle2D.Double(
                    powerBarBounds.getX() + 2, fillY,
                    powerBarBounds.getWidth() - 4, fillHeight, 8, 8);

            GradientPaint powerGrad = new GradientPaint(
                    0, (float) (powerBarBounds.getY() + powerBarBounds.getHeight()), new Color(46, 204, 113),
                    0, (float) powerBarBounds.getY(), new Color(231, 76, 60)
            );
            g2.setPaint(powerGrad);
            g2.fill(fillRect);
        }

        // Percentage indicator text
        int pct = (int) (shotPower * 100);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        String pctStr = pct + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(pctStr, (int) (powerBarBounds.getCenterX() - fm.stringWidth(pctStr) / 2.0),
                (int) (powerBarBounds.getMaxY() + 14));
    }

    private void drawHUD(Graphics2D g2) {
        // HUD panel background bar
        g2.setColor(new Color(14, 18, 25));
        g2.fillRect(0, 0, getWidth(), HUD_HEIGHT);
        g2.setColor(new Color(35, 45, 60));
        g2.drawLine(0, HUD_HEIGHT, getWidth(), HUD_HEIGHT);

        // Player 1 Card (Left)
        drawPlayerCard(g2, game.getPlayer1(), 60, 10, game.getCurrentPlayer() == game.getPlayer1());

        // Player 2 Card (Right)
        drawPlayerCard(g2, game.getPlayer2(), getWidth() - 320, 10, game.getCurrentPlayer() == game.getPlayer2());

        // Center Status / Notification Banner
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.setColor(new Color(240, 243, 246));
        FontMetrics fm = g2.getFontMetrics();
        String msg = game.getStatusMessage();
        int msgX = (getWidth() - fm.stringWidth(msg)) / 2;
        g2.drawString(msg, msgX, 36);

        // Game mode & Score in Center
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.setColor(new Color(140, 155, 175));
        String sub = "Score: " + game.getPlayer1().getScore() + "  -  " + game.getPlayer2().getScore() +
                (game.isPracticeMode() ? "  |  [PRACTICE MODE]" : "");
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(sub, (getWidth() - fmSub.stringWidth(sub)) / 2, 56);
    }

    private void drawPlayerCard(Graphics2D g2, Player p, int x, int y, boolean isActive) {
        int w = 260;
        int h = 60;

        RoundRectangle2D card = new RoundRectangle2D.Double(x, y, w, h, 12, 12);
        if (isActive) {
            g2.setColor(new Color(30, 42, 60));
            g2.fill(card);
            g2.setColor(p.getColor());
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(card);
        } else {
            g2.setColor(new Color(20, 25, 35));
            g2.fill(card);
            g2.setColor(new Color(45, 55, 70));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(card);
        }

        // Avatar Circle
        g2.setColor(p.getColor());
        g2.fill(new Ellipse2D.Double(x + 10, y + 10, 40, 40));
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString(p.getName().substring(p.getName().length() - 1), x + 24, y + 36);

        // Name
        g2.setColor(isActive ? Color.WHITE : new Color(180, 190, 205));
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString(p.getName(), x + 60, y + 25);

        // Assigned Ball Type & Mini Balls Rack
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        g2.setColor(new Color(140, 155, 175));
        String typeLabel = p.getAssignedType() == null ? "Any" : p.getAssignedType().getLabel() + "s";
        g2.drawString(typeLabel, x + 60, y + 42);

        // Mini Remaining Ball Icons
        int ballStartX = x + 115;
        int ballY = y + 35;
        if (p.getAssignedType() != null) {
            int startNum = (p.getAssignedType() == BallType.SOLID) ? 1 : 9;
            for (int i = 0; i < 7; i++) {
                int num = startNum + i;
                boolean isPotted = isBallPotted(num);
                drawMiniBallIcon(g2, ballStartX + i * 16, ballY, num, p.getAssignedType(), isPotted);
            }
        }
    }

    private boolean isBallPotted(int number) {
        for (Ball b : game.getBalls()) {
            if (b.getNumber() == number) return b.isPotted();
        }
        return true;
    }

    private void drawMiniBallIcon(Graphics2D g2, int cx, int cy, int num, BallType type, boolean potted) {
        double r = 6.0;
        Shape circle = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);

        if (potted) {
            g2.setColor(new Color(40, 45, 55));
            g2.fill(circle);
            return;
        }

        Color ballCol = Ball.getStandardColor(type == BallType.SOLID ? num : num - 8);
        if (type == BallType.STRIPE) {
            g2.setColor(Color.WHITE);
            g2.fill(circle);
            Shape origClip = g2.getClip();
            g2.setClip(circle);
            g2.setColor(ballCol);
            g2.fillRect((int) (cx - r), (int) (cy - 3), (int) (r * 2), 6);
            g2.setClip(origClip);
        } else {
            g2.setColor(ballCol);
            g2.fill(circle);
        }
    }

    private void drawBallInHandGuide(Graphics2D g2, Ball cueBall) {
        g2.setColor(new Color(255, 255, 255, 80));
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{4, 4}, 0));
        double r = Ball.RADIUS;
        g2.draw(new Ellipse2D.Double(cueBall.getX() - r, cueBall.getY() - r, r * 2, r * 2));

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("Click anywhere to place Cue Ball", (int) (cueBall.getX() - 90), (int) (cueBall.getY() - 20));
    }

    private void drawGameOverBanner(Graphics2D g2) {
        int w = 480;
        int h = 180;
        int x = (getWidth() - w) / 2;
        int y = (getHeight() - h) / 2;

        RoundRectangle2D box = new RoundRectangle2D.Double(x, y, w, h, 20, 20);
        g2.setColor(new Color(15, 20, 28, 240));
        g2.fill(box);
        g2.setColor(new Color(241, 196, 15));
        g2.setStroke(new BasicStroke(3.0f));
        g2.draw(box);

        Player win = game.getWinner();
        String winTitle = (win != null ? win.getName() + " WINS!" : "GAME OVER");

        g2.setColor(new Color(241, 196, 15));
        g2.setFont(new Font("Arial", Font.BOLD, 28));
        FontMetrics fm1 = g2.getFontMetrics();
        g2.drawString(winTitle, x + (w - fm1.stringWidth(winTitle)) / 2, y + 55);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 15));
        FontMetrics fm2 = g2.getFontMetrics();
        String sub = game.getStatusMessage();
        g2.drawString(sub, x + (w - fm2.stringWidth(sub)) / 2, y + 95);

        g2.setColor(new Color(52, 152, 219));
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        String tip = "Press 'R' or Click Restart to Play Again";
        FontMetrics fm3 = g2.getFontMetrics();
        g2.drawString(tip, x + (w - fm3.stringWidth(tip)) / 2, y + 140);
    }

    // --- Mouse Listeners ---

    @Override
    public void mousePressed(MouseEvent e) {
        if (game.getState() == PoolGame.State.BALL_IN_HAND) {
            game.placeCueBallInHand(e.getX(), e.getY());
            repaint();
            return;
        }

        if (game.getState() != PoolGame.State.AIMING) return;

        // Check if clicked inside Power Meter bar on the left
        if (powerBarBounds.contains(e.getPoint())) {
            isDraggingPowerBar = true;
            updatePowerFromMouse(e.getY());
            return;
        }

        // Start pulling cue stick back
        isPullingCue = true;
        dragStartPoint = e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (isDraggingPowerBar || isPullingCue) {
            if (shotPower > 0.05) {
                // Strike cue!
                isStriking = true;
                SoundManager.getInstance().playCueHit(shotPower);
                game.shoot(aimAngle, shotPower);
            }
            shotPower = 0.0;
            isDraggingPowerBar = false;
            isPullingCue = false;
            dragStartPoint = null;
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (game.getState() != PoolGame.State.AIMING) return;

        if (isDraggingPowerBar) {
            updatePowerFromMouse(e.getY());
        } else if (isPullingCue && dragStartPoint != null) {
            // Pulling backward along the aim line increases power
            Ball cue = game.getCueBall();
            if (cue != null) {
                double dist = dragStartPoint.distance(e.getPoint());
                shotPower = Math.max(0.0, Math.min(1.0, dist / 220.0));
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (game.getState() == PoolGame.State.AIMING) {
            Ball cue = game.getCueBall();
            if (cue != null) {
                // Calculate aim angle pointing from Cue Ball toward mouse
                aimAngle = Math.atan2(e.getY() - cue.getY(), e.getX() - cue.getX());
            }
        } else if (game.getState() == PoolGame.State.BALL_IN_HAND) {
            Ball cue = game.getCueBall();
            if (cue != null) {
                cue.setX(e.getX());
                cue.setY(e.getY());
            }
        }
    }

    private void updatePowerFromMouse(int mouseY) {
        double relativeY = powerBarBounds.getMaxY() - mouseY;
        double ratio = relativeY / powerBarBounds.getHeight();
        shotPower = Math.max(0.0, Math.min(1.0, ratio));
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
