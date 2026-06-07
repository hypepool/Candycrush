package controller;

import model.Game;
import model.PlayerMove;
import model.ScoreManager;
import view.BoardPanel;
import view.GameWindow;

import javax.swing.*;

/**
 * The Controller in the MVC triad.
 *
 * <p>
 * Responsibilities:
 * </p>
 * <ul>
 * <li>Listen for cell-click events from the {@link BoardPanel}.</li>
 * <li>Implement the two-click selection model:
 * first click selects, second click attempts the swap.</li>
 * <li>Translate UI events into {@link PlayerMove} objects and forward them
 * to {@link Game#makeMove(int, int, int, int)}.</li>
 * <li>Drive HUD updates after every action.</li>
 * <li>Detect win/loss and show end-game dialogs.</li>
 * </ul>
 *
 * <p>
 * The Controller never renders anything and never touches Board internals;
 * all game logic lives in the Model, all drawing in the View.
 * </p>
 */
public class InputHandler implements BoardPanel.CellClickListener {

    // ── Dependencies ──────────────────────────────────────────────────────────
    private final Game game;
    private final GameWindow window;

    // ── Selection state ───────────────────────────────────────────────────────
    /** Row of the first selected cell, or -1 when nothing is selected. */
    private int firstRow = -1;
    /** Column of the first selected cell. */
    private int firstCol = -1;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Creates the controller, registers all listeners, and performs an initial HUD
     * refresh.
     *
     * @param game   the model
     * @param window the view
     */
    public InputHandler(Game game, GameWindow window) {
        this.game = game;
        this.window = window;

        // Register this controller as the board's click handler
        window.getBoardPanel().setCellClickListener(this);

        // Wire the Restart button
        window.getHudPanel().getRestartButton().addActionListener(e -> onRestart());

        // Initial HUD state
        refreshHUD();
    }

    // ── BoardPanel.CellClickListener ─────────────────────────────────────────

    /**
     * Called by the View whenever the player clicks a cell.
     *
     * <p>
     * Two-click swap protocol:
     * </p>
     * <ol>
     * <li>First click → select the cell and highlight it.</li>
     * <li>Second click on an adjacent cell → attempt the swap.</li>
     * <li>Second click on the same cell → deselect.</li>
     * <li>Second click on a non-adjacent cell → move the selection to new
     * cell.</li>
     * </ol>
     *
     * @param row clicked cell row
     * @param col clicked cell column
     */
    @Override
    public void onCellClicked(int row, int col) {
        if (!game.isPlaying())
            return;

        if (firstRow == -1) {
            // ── No selection yet → select this cell ──────────────────────────
            firstRow = row;
            firstCol = col;
            window.getBoardPanel().setSelected(row, col);
            window.getHudPanel().showMessage("Selected (" + row + "," + col + ") — click neighbour to swap");

        } else if (row == firstRow && col == firstCol) {
            // ── Clicked the same cell → deselect ────────────────────────────
            clearSelection();
            window.getHudPanel().showMessage("");

        } else if (game.getBoard().areAdjacent(firstRow, firstCol, row, col)) {
            // ── Adjacent cell → attempt swap ─────────────────────────────────
            attemptSwap(firstRow, firstCol, row, col);

        } else {
            // ── Non-adjacent cell → move selection ───────────────────────────
            firstRow = row;
            firstCol = col;
            window.getBoardPanel().setSelected(row, col);
            window.getHudPanel().showMessage("Selected (" + row + "," + col + ") — click neighbour to swap");
        }
    }

    // ── Swap handling ─────────────────────────────────────────────────────────

    /**
     * Delegates the swap to the model and reacts to the result.
     */
    private void attemptSwap(int r1, int c1, int r2, int c2) {
        PlayerMove move = new PlayerMove(r1, c1, r2, c2);

        boolean valid = game.makeMove(
                move.getRow1(), move.getCol1(),
                move.getRow2(), move.getCol2());

        clearSelection();

        if (valid) {
            window.getHudPanel().showMessage("✓ Match!");
            refreshHUD();
            window.refresh();
            checkEndGame();
        } else {
            window.getHudPanel().showMessage("✗ No match — try a different swap");
        }
    }

    // ── Restart ───────────────────────────────────────────────────────────────

    private void onRestart() {
        game.restart();
        clearSelection();
        refreshHUD();
        window.refresh();
        window.getHudPanel().showMessage("New game — good luck!");
    }

    // ── End-game detection ────────────────────────────────────────────────────

    /**
     * Checks the game state and shows a dialog when the session ends.
     * The dialog offers to start a new game.
     */
    private void checkEndGame() {
        String msg = null;

        switch (game.getState()) {
            case WON ->
                msg = "🎉 You reached " + ScoreManager.WIN_SCORE
                        + " points!\nCongratulations!";

            case LOST ->
                msg = "💔 Out of moves!\nFinal score: "
                        + game.getScoreManager().getScore();

            default -> {
                return; // still playing
            }
        }

        final String finalMsg = msg;

        // Defer dialog so the board repaints first
        SwingUtilities.invokeLater(() -> {
            int choice = JOptionPane.showConfirmDialog(
                    window.getFrame(),
                    finalMsg + "\n\nPlay again?",
                    "Game Over",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                onRestart();
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void clearSelection() {
        firstRow = -1;
        firstCol = -1;
        window.getBoardPanel().clearSelection();
    }

    /** Pushes current score and move data to the HUD. */
    private void refreshHUD() {
        ScoreManager sm = game.getScoreManager();
        window.getHudPanel().refresh(sm.getScore(), sm.getMovesRemaining());
    }
}
