package pool.ui;

import pool.game.PoolGame;
import pool.model.Table;
import pool.sound.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class MainFrame extends JFrame {
    private final PoolGame game;
    private final PoolTablePanel tablePanel;
    private final JButton soundBtn;
    private final JButton practiceBtn;

    public MainFrame(PoolGame game) {
        super("8 Ball Pool - Java Swing Edition");
        this.game = game;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Center pool table panel
        this.tablePanel = new PoolTablePanel(game);
        add(tablePanel, BorderLayout.CENTER);

        // Bottom Controls Toolbar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomBar.setBackground(new Color(15, 18, 24));
        bottomBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(40, 50, 65)));

        JButton restartBtn = createStyledButton("🔄 Re-rack / Restart (R)", new Color(41, 128, 185));
        restartBtn.addActionListener(e -> {
            game.rackBalls();
            tablePanel.repaint();
        });

        practiceBtn = createStyledButton("🎯 Solo Practice: OFF (P)", new Color(39, 174, 96));
        practiceBtn.addActionListener(e -> togglePracticeMode());

        JButton ballInHandBtn = createStyledButton("⚪ Ball in Hand", new Color(142, 68, 173));
        ballInHandBtn.addActionListener(e -> {
            game.respawnCueBall();
            game.setState(PoolGame.State.BALL_IN_HAND);
            tablePanel.repaint();
        });

        soundBtn = createStyledButton("🔊 Sound: ON (M)", new Color(52, 73, 94));
        soundBtn.addActionListener(e -> toggleSound());

        JButton helpBtn = createStyledButton("❓ Rules & Controls", new Color(127, 140, 141));
        helpBtn.addActionListener(e -> showHelpDialog());

        bottomBar.add(restartBtn);
        bottomBar.add(practiceBtn);
        bottomBar.add(ballInHandBtn);
        bottomBar.add(soundBtn);
        bottomBar.add(helpBtn);

        add(bottomBar, BorderLayout.SOUTH);

        // Global Key Bindings
        tablePanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    game.rackBalls();
                    tablePanel.repaint();
                } else if (e.getKeyCode() == KeyEvent.VK_P) {
                    togglePracticeMode();
                } else if (e.getKeyCode() == KeyEvent.VK_M) {
                    toggleSound();
                }
            }
        });

        pack();
        setSize(1140, 700);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
    }

    private void togglePracticeMode() {
        boolean next = !game.isPracticeMode();
        game.setPracticeMode(next);
        practiceBtn.setText(next ? "🎯 Solo Practice: ON (P)" : "🎯 Solo Practice: OFF (P)");
        practiceBtn.setBackground(next ? new Color(230, 126, 34) : new Color(39, 174, 96));
        tablePanel.repaint();
    }

    private void toggleSound() {
        SoundManager sm = SoundManager.getInstance();
        boolean next = !sm.isSoundEnabled();
        sm.setSoundEnabled(next);
        soundBtn.setText(next ? "🔊 Sound: ON (M)" : "🔇 Sound: OFF (M)");
    }

    private void showHelpDialog() {
        String msg = "<html><body style='width: 380px; font-family: Arial; padding: 10px;'>"
                + "<h2 style='color: #2980b9;'>🎱 How to Play 8 Ball Pool</h2>"
                + "<p><b>Aiming:</b> Move the mouse cursor around the cue ball to rotate the aim angle. The trajectory guideline shows the exact path of the cue ball and target ball deflection.</p>"
                + "<p><b>Power & Shooting:</b></p>"
                + "<ul>"
                + "<li>Click and pull back the cue stick with your mouse, then release to shoot!</li>"
                + "<li>OR drag the vertical <b>POWER</b> meter on the left edge.</li>"
                + "</ul>"
                + "<p><b>Standard 8-Ball Rules:</b></p>"
                + "<ul>"
                + "<li>The first legally pocketed ball assigns <b>Solids (1-7)</b> or <b>Stripes (9-15)</b> to that player.</li>"
                + "<li>Pocket all 7 of your assigned balls, then legally pocket the <b>Black 8-Ball</b> to win!</li>"
                + "<li>Pocketing the 8-ball early or scratching on the 8-ball is an automatic loss.</li>"
                + "<li>Scratching the cue ball gives the opponent <b>Ball-in-Hand</b>.</li>"
                + "</ul>"
                + "<p><b>Shortcuts:</b> [R] Re-rack | [P] Toggle Solo Practice | [M] Mute Sound</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, msg, "Rules & Controls", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return btn;
    }
}
