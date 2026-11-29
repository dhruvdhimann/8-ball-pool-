package pool.physics;

import pool.model.Ball;
import pool.model.Table;

import java.awt.geom.Point2D;
import java.util.List;

/**
 * Predicts the cue ball shot path, ghost ball impact position,
 * target ball launch line, and cue ball deflection path (signature 8 Ball Pool feature).
 */
public class TrajectoryPredictor {

    public static class Trajectory {
        public Point2D.Double start;
        public Point2D.Double ghostCuePos;
        public Ball targetBall;
        public Point2D.Double targetDirection;
        public Point2D.Double cueDeflection;
        public Point2D.Double cushionHit;
    }

    public static Trajectory calculate(Ball cueBall, double angle, List<Ball> balls, Table table) {
        Trajectory traj = new Trajectory();
        traj.start = new Point2D.Double(cueBall.getX(), cueBall.getY());

        double dirX = Math.cos(angle);
        double dirY = Math.sin(angle);

        double closestDist = Double.MAX_VALUE;
        Ball hitBall = null;
        Point2D.Double bestGhost = null;

        double r = Ball.RADIUS;
        double collisionDist = r * 2.0;

        // 1. Raycast against all other active balls
        for (Ball b : balls) {
            if (b == cueBall || b.isPotted()) continue;

            // Vector from cue to target
            double dx = b.getX() - cueBall.getX();
            double dy = b.getY() - cueBall.getY();

            // Projection along ray direction
            double dot = dx * dirX + dy * dirY;
            if (dot <= 0) continue; // behind the cue

            // Perpendicular distance squared
            double perpSq = (dx * dx + dy * dy) - (dot * dot);
            if (perpSq >= collisionDist * collisionDist) continue; // misses ball

            // Distance along ray to collision point
            double d = Math.sqrt(collisionDist * collisionDist - perpSq);
            double rayHitDist = dot - d;

            if (rayHitDist > 0 && rayHitDist < closestDist) {
                closestDist = rayHitDist;
                hitBall = b;
                bestGhost = new Point2D.Double(cueBall.getX() + dirX * rayHitDist, cueBall.getY() + dirY * rayHitDist);
            }
        }

        // 2. Check collision with cushions
        double cushionDist = findCushionHitDist(cueBall.getX(), cueBall.getY(), dirX, dirY, table);

        if (hitBall != null && closestDist < cushionDist) {
            // Hits another ball first
            traj.ghostCuePos = bestGhost;
            traj.targetBall = hitBall;

            // Target ball deflection normal
            double nx = hitBall.getX() - bestGhost.x;
            double ny = hitBall.getY() - bestGhost.y;
            double len = Math.hypot(nx, ny);
            if (len > 0.0001) {
                nx /= len;
                ny /= len;
                traj.targetDirection = new Point2D.Double(nx, ny);

                // Cue deflection tangent: perpendicular to normal
                double dot = dirX * nx + dirY * ny;
                double tanX = dirX - dot * nx;
                double tanY = dirY - dot * ny;
                double tanLen = Math.hypot(tanX, tanY);
                if (tanLen > 0.0001) {
                    traj.cueDeflection = new Point2D.Double(tanX / tanLen, tanY / tanLen);
                }
            }
        } else {
            // Hits cushion first
            traj.ghostCuePos = new Point2D.Double(cueBall.getX() + dirX * cushionDist, cueBall.getY() + dirY * cushionDist);
            traj.cushionHit = traj.ghostCuePos;
        }

        return traj;
    }

    private static double findCushionHitDist(double x, double y, double dx, double dy, Table table) {
        double r = Ball.RADIUS;
        double minX = table.playX + r;
        double maxX = table.playX + table.playWidth - r;
        double minY = table.playY + r;
        double maxY = table.playY + table.playHeight - r;

        double dist = Double.MAX_VALUE;

        if (dx > 0) {
            double d = (maxX - x) / dx;
            if (d > 0 && d < dist) dist = d;
        } else if (dx < 0) {
            double d = (minX - x) / dx;
            if (d > 0 && d < dist) dist = d;
        }

        if (dy > 0) {
            double d = (maxY - y) / dy;
            if (d > 0 && d < dist) dist = d;
        } else if (dy < 0) {
            double d = (minY - y) / dy;
            if (d > 0 && d < dist) dist = d;
        }

        return dist == Double.MAX_VALUE ? 1000 : dist;
    }
}
