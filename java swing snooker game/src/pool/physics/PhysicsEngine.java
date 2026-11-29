package pool.physics;

import pool.model.Ball;
import pool.model.Pocket;
import pool.model.Table;
import pool.sound.SoundManager;

import java.util.List;

public class PhysicsEngine {
    private static final int SUB_STEPS = 10;
    private static final double FRICTION = 0.988; // Rolling friction per sub-step
    private static final double STOP_THRESHOLD = 0.04;
    private static final double RESTITUTION = 0.92; // Cushion bounciness

    private final Table table;
    private final SoundManager sound = SoundManager.getInstance();

    public PhysicsEngine(Table table) {
        this.table = table;
    }

    /**
     * Updates physics for all balls by a time step dt (usually ~1/60s).
     * @return true if any ball is still moving or sinking.
     */
    public boolean update(List<Ball> balls, List<Ball> freshlyPotted) {
        boolean anyMoving = false;

        for (int step = 0; step < SUB_STEPS; step++) {
            // 1. Position update and friction
            for (Ball b : balls) {
                if (b.isPotted()) {
                    // Animate shrinking into pocket
                    if (b.getScale() > 0.0) {
                        b.setScale(Math.max(0.0, b.getScale() - 0.03));
                        anyMoving = true;
                    }
                    continue;
                }

                double speed = b.getSpeed();
                if (speed > 0.001) {
                    anyMoving = true;
                    b.setX(b.getX() + b.getVx() / SUB_STEPS);
                    b.setY(b.getY() + b.getVy() / SUB_STEPS);

                    // Apply rolling friction
                    b.setVx(b.getVx() * Math.pow(FRICTION, 1.0 / SUB_STEPS));
                    b.setVy(b.getVy() * Math.pow(FRICTION, 1.0 / SUB_STEPS));

                    if (b.getSpeed() < STOP_THRESHOLD) {
                        b.setVx(0.0);
                        b.setVy(0.0);
                    }
                }
            }

            // 2. Pocket suction & sinking check
            for (Ball b : balls) {
                if (b.isPotted()) continue;

                for (Pocket p : table.getPockets()) {
                    double dx = p.getX() - b.getX();
                    double dy = p.getY() - b.getY();
                    double dist = Math.hypot(dx, dy);

                    if (dist < p.getRadius()) {
                        // Inward suction gravity
                        double pull = 0.45;
                        b.setVx(b.getVx() + (dx / dist) * pull);
                        b.setVy(b.getVy() + (dy / dist) * pull);

                        // If close enough to pocket drop center, pot the ball!
                        if (dist < p.getDropRadius()) {
                            b.setPotted(true);
                            b.setVx(0);
                            b.setVy(0);
                            freshlyPotted.add(b);
                            sound.playPocketDrop();
                            anyMoving = true;
                            break;
                        }
                    }
                }
            }

            // 3. Ball-to-Ball Elastic Collisions
            for (int i = 0; i < balls.size(); i++) {
                Ball b1 = balls.get(i);
                if (b1.isPotted()) continue;

                for (int j = i + 1; j < balls.size(); j++) {
                    Ball b2 = balls.get(j);
                    if (b2.isPotted()) continue;

                    resolveBallCollision(b1, b2);
                }
            }

            // 4. Cushion (Rail) Collisions
            for (Ball b : balls) {
                if (b.isPotted()) continue;
                resolveCushionCollision(b);
            }
        }

        return anyMoving;
    }

    private void resolveBallCollision(Ball b1, Ball b2) {
        double dx = b2.getX() - b1.getX();
        double dy = b2.getY() - b1.getY();
        double dist = Math.hypot(dx, dy);
        double minDist = Ball.DIAMETER;

        if (dist < minDist && dist > 0.0001) {
            // Overlap separation
            double overlap = 0.5 * (minDist - dist);
            double nx = dx / dist;
            double ny = dy / dist;

            b1.setX(b1.getX() - nx * overlap);
            b1.setY(b1.getY() - ny * overlap);
            b2.setX(b2.getX() + nx * overlap);
            b2.setY(b2.getY() + ny * overlap);

            // Relative velocity along collision normal
            double kx = b1.getVx() - b2.getVx();
            double ky = b1.getVy() - b2.getVy();
            double p = 2 * (nx * kx + ny * ky) / 2.0; // equal mass

            if (p > 0) { // moving towards each other
                b1.setVx(b1.getVx() - p * nx);
                b1.setVy(b1.getVy() - p * ny);
                b2.setVx(b2.getVx() + p * nx);
                b2.setVy(b2.getVy() + p * ny);

                sound.playBallCollision(Math.min(1.0, p / 12.0));
            }
        }
    }

    private void resolveCushionCollision(Ball b) {
        // If ball is falling into a pocket, don't bounce on cushion
        for (Pocket p : table.getPockets()) {
            if (Math.hypot(p.getX() - b.getX(), p.getY() - b.getY()) < p.getRadius()) {
                return;
            }
        }

        double r = Ball.RADIUS;
        double minX = table.playX + r;
        double maxX = table.playX + table.playWidth - r;
        double minY = table.playY + r;
        double maxY = table.playY + table.playHeight - r;

        boolean bounced = false;
        double impact = 0.0;

        if (b.getX() < minX) {
            b.setX(minX);
            impact = Math.abs(b.getVx());
            b.setVx(-b.getVx() * RESTITUTION);
            bounced = true;
        } else if (b.getX() > maxX) {
            b.setX(maxX);
            impact = Math.abs(b.getVx());
            b.setVx(-b.getVx() * RESTITUTION);
            bounced = true;
        }

        if (b.getY() < minY) {
            b.setY(minY);
            impact = Math.max(impact, Math.abs(b.getVy()));
            b.setVy(-b.getVy() * RESTITUTION);
            bounced = true;
        } else if (b.getY() > maxY) {
            b.setY(maxY);
            impact = Math.max(impact, Math.abs(b.getVy()));
            b.setVy(-b.getVy() * RESTITUTION);
            bounced = true;
        }

        if (bounced && impact > 0.4) {
            sound.playCushionBounce(Math.min(1.0, impact / 10.0));
        }
    }
}
