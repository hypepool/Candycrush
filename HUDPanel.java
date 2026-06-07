package view;

import model.ScoreManager;

import javax.swing.*;
import java.awt.*;

/**
 * Heads-Up Display panel shown above the board.
 *
 * <p>
 * Displays score, moves remaining, and a target score indicator.
 * Also contains the Restart button whose action is wired up by the Controller.
 * </p>
 *
 * <p>
 * This is a passive View component: it exposes {@link #refresh(int, int)}
 * and {@link #showMessage(String)} so the Controller can push new data in;
 * it never polls the Model itself.
 * </p>
 */
public class HUDPanel extends JPanel {

    // ── Child widgets ─────────────────────────────────────────────────────────
    private final JLabel scoreLabel;
    private final JLabel movesLabel;
    private final JLabel targetLabel;
    private final JLabel messageLabel;
    private final JButton restartButton;

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color BG = new Color(25, 15, 50);
    private static final Color FG = new Color(240, 230, 255);
    private static final Color ACCENT = new Color(255, 220, 60);
    private static final Color BTN_BG = new Color(180, 60, 200);
    private static final Color BTN_FG = Color.WHITE;

    // ── Constructor ───────────────────────────────────────────────────────────

    public HUDPanel() {
        setBackground(BG);
        setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 12, 4, 12);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        // Title
        JLabel title = styled(new JLabel("🍬 Candy Crush", SwingConstants.CENTER),
                new Font("SansSerif", Font.BOLD, 22), ACCENT);
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 3;
        add(title, gc);

        // Score
        scoreLabel = styled(new JLabel("Score: 0", SwingConstants.CENTER),
                new Font("SansSerif", Font.BOLD, 16), FG);
        gc.gridx = 0;
        gc.gridy = 1;
        gc.gridwidth = 1;
        add(scoreLabel, gc);

        // Target
        targetLabel = styled(new JLabel("Target: " + ScoreManager.WIN_SCORE, SwingConstants.CENTER),
                new Font("SansSerif", Font.PLAIN, 14), FG);
        gc.gridx = 1;
        gc.gridy = 1;
        add(targetLabel, gc);

        // Moves
        movesLabel = styled(new JLabel("Moves: " + ScoreManager.MAX_MOVES, SwingConstants.CENTER),
                new Font("SansSerif", Font.BOLD, 16), new Color(100, 230, 130));
        gc.gridx = 2;
        gc.gridy = 1;
        add(movesLabel, gc);

        // Message
        messageLabel = styled(new JLabel(" ", SwingConstants.CENTER),
                new Font("SansSerif", Font.ITALIC, 13), new Color(255, 180, 80));
        gc.gridx = 0;
        gc.gridy = 2;
        gc.gridwidth = 3;
        add(messageLabel, gc);

        // Restart button
        restartButton = new JButton("↺  Restart");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        restartButton.setForeground(BTN_FG);
        restartButton.setBackground(BTN_BG);
        restartButton.setBorderPainted(false);
        restartButton.setFocusPainted(false);
        restartButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gc.gridx = 0;
        gc.gridy = 3;
        gc.gridwidth = 3;
        gc.insets = new Insets(6, 40, 6, 40);
        add(restartButton, gc);

        setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Refreshes the score and moves-remaining labels.
     *
     * @param score          current score
     * @param movesRemaining moves left
     */
    public void refresh(int score, int movesRemaining) {
        scoreLabel.setText("Score: " + score);
        movesLabel.setText("Moves: " + movesRemaining);

        // Colour moves label red when low
        movesLabel.setForeground(movesRemaining <= 5
                ? new Color(255, 80, 80)
                : new Color(100, 230, 130));
    }

    /**
     * Displays a status/feedback message to the player.
     *
     * @param msg the message text (empty string to clear)
     */
    public void showMessage(String msg) {
        messageLabel.setText(msg.isEmpty() ? " " : msg);
    }

    /**
     * Returns the Restart button so the Controller can attach an ActionListener.
     *
     * @return the restart {@link JButton}
     */
    public JButton getRestartButton() {
        return restartButton;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static JLabel styled(JLabel label, Font font, Color fg) {
        label.setFont(font);
        label.setForeground(fg);
        return label;
    }
}
