package model;

/**
 * Top-level façade for the game model.
 *
 * <p>
 * {@code Game} owns the {@link Board} and {@link ScoreManager} and exposes
 * a clean, high-level API to the Controller. The Controller never directly
 * manipulates Board internals; it goes through Game.
 * </p>
 *
 * <p>
 * State machine:
 * </p>
 * 
 * <pre>
 *   PLAYING ──► WON   (score ≥ WIN_SCORE)
 *           ──► LOST  (moves exhausted, score &lt; WIN_SCORE)
 *           ──► STUCK (no valid move remains — auto-shuffled)
 * </pre>
 */
public class Game {

    // ── Nested state enum ─────────────────────────────────────────────────────

    /** Possible states of the game session. */
    public enum State {
        PLAYING, WON, LOST
    }

    // ── Components ────────────────────────────────────────────────────────────
    private final Board board;
    private final ScoreManager scoreManager;
    private State state;

    // ── Constructor ───────────────────────────────────────────────────────────

    /** Creates a new game session with a fresh board and zero score. */
    public Game() {
        scoreManager = new ScoreManager();
        board = new Board(scoreManager);
        state = State.PLAYING;
    }

    // ── Public game-play API ──────────────────────────────────────────────────

    /**
     * Attempts a player-initiated swap of two adjacent candies.
     *
     * <ol>
     * <li>Validates adjacency and that the swap produces at least one match.</li>
     * <li>Runs the full cascade pipeline via {@link Board#processMatches()}.</li>
     * <li>Records the move with {@link ScoreManager#recordMove()}.</li>
     * <li>Updates the game state.</li>
     * </ol>
     *
     * @param r1 row of first candy
     * @param c1 column of first candy
     * @param r2 row of second candy
     * @param c2 column of second candy
     * @return {@code true} if the swap was valid and the board was updated
     */
    public boolean makeMove(int r1, int c1, int r2, int c2) {
        if (state != State.PLAYING)
            return false;

        boolean valid = board.trySwap(r1, c1, r2, c2);
        if (!valid)
            return false;

        scoreManager.recordMove();
        board.processMatches();
        updateState();
        return true;
    }

    /**
     * Resets the game to its initial state: fresh board, zero score, PLAYING.
     */
    public void restart() {
        scoreManager.reset();
        board.reset();
        state = State.PLAYING;
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    /** @return the game board */
    public Board getBoard() {
        return board;
    }

    /** @return the score manager */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /** @return the current game state */
    public State getState() {
        return state;
    }

    /** @return {@code true} while the game is still being played */
    public boolean isPlaying() {
        return state == State.PLAYING;
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    /** Re-evaluates game state after each move. */
    private void updateState() {
        if (scoreManager.isWon()) {
            state = State.WON;
        } else if (scoreManager.isOutOfMoves()) {
            state = State.LOST;
        }
        // Note: "no moves available" case → auto-shuffle (handled by controller)
    }
}
