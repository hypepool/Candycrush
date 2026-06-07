package view;

import model.Board;

import javax.swing.*;
import java.awt.*;

/**
 * The main application window.
 *
 * <p>
 * Assembles the {@link HUDPanel} and {@link BoardPanel} into a single
 * {@link JFrame}. This is the only class in the View layer that creates
 * Swing infrastructure (JFrame, look-and-feel setup, etc.).
 * </p>
 *
 * <p>
 * After construction the Controller calls {@link #getBoardPanel()} and
 * {@link #getHudPanel()} to wire up listeners and refresh cycles.
 * </p>
 */
public class GameWindow {

    private final JFrame frame;
    private final BoardPanel boardPanel;
    private final HUDPanel hudPanel;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Builds and displays the game window.
     *
     * @param board the board model to pass into the {@link BoardPanel}
     */
    public GameWindow(Board board) {
        applyLookAndFeel();

        boardPanel = new BoardPanel(board);
        hudPanel = new HUDPanel();

        frame = new JFrame("🍬 Candy Crush — Match 3");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        // ── Layout ────────────────────────────────────────────────────────────
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(20, 10, 45));
        root.add(hudPanel, BorderLayout.NORTH);
        root.add(boardPanel, BorderLayout.CENTER);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null); // centre on screen
        frame.setVisible(true);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    /** @return the board rendering panel */
    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    /** @return the HUD panel with score/moves display */
    public HUDPanel getHudPanel() {
        return hudPanel;
    }

    /** @return the root JFrame (useful for dialog parents) */
    public JFrame getFrame() {
        return frame;
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    /**
     * Repaints the entire window.
     * Called by the Controller after any model change.
     */
    public void refresh() {
        boardPanel.repaint();
    }

    // ── L&F ──────────────────────────────────────────────────────────────────

    private static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default L&F — not critical
        }
    }
}
