package pool.game;

import pool.model.Ball;
import pool.model.BallType;
import pool.model.Table;
import pool.physics.PhysicsEngine;

import java.util.*;

public class PoolGame {
    public enum State {
        AIMING,
        BALLS_MOVING,
        BALL_IN_HAND,
        GAME_OVER
    }

    private final Table table;
    private final PhysicsEngine physics;
    private final List<Ball> balls = new ArrayList<>();
    private final List<Ball> freshlyPottedThisTurn = new ArrayList<>();

    private final Player player1 = new Player("Player 1", new java.awt.Color(41, 128, 185));
    private final Player player2 = new Player("Player 2", new java.awt.Color(230, 126, 34));
    private Player currentPlayer;

    private State state = State.AIMING;
    private String statusMessage = "Break off! Aim with mouse, drag power bar or pull cue.";
    private Player winner = null;
    private boolean practiceMode = false;

    public PoolGame(Table table) {
        this.table = table;
        this.physics = new PhysicsEngine(table);
        this.currentPlayer = player1;
        rackBalls();
    }

    public void rackBalls() {
        balls.clear();
        freshlyPottedThisTurn.clear();
        player1.reset();
        player2.reset();
        currentPlayer = player1;
        winner = null;

        // 1. Cue Ball placed in the Baulk area
        double cueX = table.playX + table.playWidth * 0.25;
        double cueY = table.playY + table.playHeight / 2.0;
        balls.add(new Ball(0, cueX, cueY));

        // 2. Standard 15-ball Triangle Rack at foot spot
        double apexX = table.playX + table.playWidth * 0.72;
        double apexY = table.playY + table.playHeight / 2.0;
        double r = Ball.RADIUS;
        double colSpacing = r * Math.sqrt(3.0) + 0.5;
        double rowSpacing = r * 2.0 + 0.5;

        // Specific arrangement to ensure 8 ball is center and corners are mixed
        int[][] rackPattern = {
                {1},                  // row 1: apex
                {9, 2},               // row 2
                {3, 8, 10},           // row 3: 8-ball in center!
                {11, 4, 12, 5},       // row 4
                {6, 13, 7, 14, 15}    // row 5: corner solid (6), corner stripe (15)
        };

        for (int col = 0; col < rackPattern.length; col++) {
            int countInCol = rackPattern[col].length;
            double colX = apexX + col * colSpacing;
            double startY = apexY - ((countInCol - 1) * rowSpacing) / 2.0;

            for (int row = 0; row < countInCol; row++) {
                int ballNum = rackPattern[col][row];
                double bY = startY + row * rowSpacing;
                balls.add(new Ball(ballNum, colX, bY));
            }
        }

        state = State.AIMING;
        statusMessage = currentPlayer.getName() + "'s turn to break!";
    }

    public void shoot(double angle, double power) {
        if (state != State.AIMING && state != State.BALL_IN_HAND) return;

        Ball cue = getCueBall();
        if (cue == null || cue.isPotted()) return;

        double impulse = power * 24.0; // max impulse
        cue.setVx(Math.cos(angle) * impulse);
        cue.setVy(Math.sin(angle) * impulse);

        freshlyPottedThisTurn.clear();
        state = State.BALLS_MOVING;
    }

    public void updatePhysics() {
        if (state == State.BALLS_MOVING) {
            boolean stillMoving = physics.update(balls, freshlyPottedThisTurn);
            if (!stillMoving) {
                onTurnEnded();
            }
        }
    }

    private void onTurnEnded() {
        Ball cue = getCueBall();
        boolean cueScratched = (cue != null && cue.isPotted());
        boolean eightPotted = false;
        boolean pottedAssigned = false;
        boolean pottedOpponent = false;

        for (Ball b : freshlyPottedThisTurn) {
            if (b.getType() == BallType.EIGHT) eightPotted = true;
            if (currentPlayer.getAssignedType() != null) {
                if (b.getType() == currentPlayer.getAssignedType()) {
                    pottedAssigned = true;
                } else if (b.getType() != BallType.CUE && b.getType() != BallType.EIGHT) {
                    pottedOpponent = true;
                }
            }
        }

        // 1. Handle 8-Ball Pocketed
        if (eightPotted) {
            state = State.GAME_OVER;
            if (cueScratched || remainingBallsCount(currentPlayer.getAssignedType()) > 0) {
                winner = getOpponent();
                statusMessage = "Foul! 8-Ball pocketed prematurely. " + winner.getName() + " WINS!";
            } else {
                winner = currentPlayer;
                statusMessage = "Magnificent! " + winner.getName() + " pocketed the 8-ball and WINS!";
            }
            if (winner != null) winner.incrementScore();
            return;
        }

        // 2. Handle Cue Ball Scratch
        if (cueScratched) {
            respawnCueBall();
            switchTurn();
            state = State.BALL_IN_HAND;
            statusMessage = "Foul: Cue ball scratched! " + currentPlayer.getName() + " has Ball-in-Hand.";
            return;
        }

        // 3. Assign groups if open table
        if (currentPlayer.getAssignedType() == null && !freshlyPottedThisTurn.isEmpty()) {
            for (Ball b : freshlyPottedThisTurn) {
                if (b.getType() == BallType.SOLID) {
                    currentPlayer.setAssignedType(BallType.SOLID);
                    getOpponent().setAssignedType(BallType.STRIPE);
                    pottedAssigned = true;
                    break;
                } else if (b.getType() == BallType.STRIPE) {
                    currentPlayer.setAssignedType(BallType.STRIPE);
                    getOpponent().setAssignedType(BallType.SOLID);
                    pottedAssigned = true;
                    break;
                }
            }
        }

        // 4. Determine next turn
        if (pottedAssigned && !cueScratched) {
            // Player keeps their turn!
            state = State.AIMING;
            statusMessage = "Nice pot! " + currentPlayer.getName() + " continues.";
        } else {
            if (!practiceMode) {
                switchTurn();
            }
            state = State.AIMING;
            statusMessage = currentPlayer.getName() + "'s turn.";
        }
    }

    public void respawnCueBall() {
        Ball cue = getCueBall();
        if (cue != null) {
            cue.setPotted(false);
            cue.setScale(1.0);
            cue.setVx(0);
            cue.setVy(0);
            cue.setX(table.playX + table.playWidth * 0.25);
            cue.setY(table.playY + table.playHeight / 2.0);
        }
    }

    public void placeCueBallInHand(double x, double y) {
        Ball cue = getCueBall();
        if (cue == null) return;

        double r = Ball.RADIUS;
        double minX = table.playX + r + 5;
        double maxX = table.playX + table.playWidth - r - 5;
        double minY = table.playY + r + 5;
        double maxY = table.playY + table.playHeight - r - 5;

        double clampedX = Math.max(minX, Math.min(maxX, x));
        double clampedY = Math.max(minY, Math.min(maxY, y));

        cue.setX(clampedX);
        cue.setY(clampedY);
        cue.setVx(0);
        cue.setVy(0);
        cue.setPotted(false);
        cue.setScale(1.0);

        state = State.AIMING;
        statusMessage = currentPlayer.getName() + " placed the cue ball. Ready to shoot!";
    }

    private void switchTurn() {
        currentPlayer = getOpponent();
    }

    public Player getOpponent() {
        return currentPlayer == player1 ? player2 : player1;
    }

    public int remainingBallsCount(BallType type) {
        if (type == null) return 7;
        int count = 0;
        for (Ball b : balls) {
            if (!b.isPotted() && b.getType() == type) {
                count++;
            }
        }
        return count;
    }

    public Ball getCueBall() {
        for (Ball b : balls) {
            if (b.getType() == BallType.CUE) return b;
        }
        return null;
    }

    public List<Ball> getBalls() { return balls; }
    public Table getTable() { return table; }
    public State getState() { return state; }
    public void setState(State state) { this.state = state; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public Player getWinner() { return winner; }
    public String getStatusMessage() { return statusMessage; }
    public boolean isPracticeMode() { return practiceMode; }
    public void setPracticeMode(boolean practiceMode) { this.practiceMode = practiceMode; }
}
