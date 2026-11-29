package pool;

import pool.game.PoolGame;
import pool.model.Table;
import pool.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set modern Flat / System Look and Feel if available
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            // Standard 2:1 tournament ratio playing field
            double playX = 150.0;
            double playY = 145.0;
            double playWidth = 840.0;
            double playHeight = 420.0;

            Table table = new Table(playX, playY, playWidth, playHeight);
            PoolGame game = new PoolGame(table);

            MainFrame frame = new MainFrame(game);
            frame.setVisible(true);
        });
    }
}
