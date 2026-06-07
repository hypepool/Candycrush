package model;

/**
 * Tracks the player's score and move count for the current game session.
 *
 * <p>
 * All scoring rules are isolated here so that the rest of the game
 * never hard-codes point values. Changing point values requires editing
 * only this class.
 * </p>
 *
 * <p>
 * Scoring rules:
 * </p>
 * <ul>
 * <li>Each candy removed in a match awards {@value #POINTS_PER_CANDY}
 * points.</li>
 * <li>Matches longer than 3 award a length bonus:
 * {@code (length - 3) * BONUS_PER_EXTRA}.</li>
 * <li>Chain reactions multiply the base points by the chain depth.</li>
 * </ul>
 */
public class ScoreManager {

    // ── Scoring constants ─────────────────────────────────────────────────────
    /** Base points awarded per matched candy. */
    public static final int POINTS_PER_CANDY = 10;

    /** Extra points for each candy beyond the minimum match-of-3. */
    public static final int BONUS_PER_EXTRA = 20;

    /** Win-condition target score. */
    public static final int WIN_SCORE = 1_000;

    /** Maximum number of moves before the game ends. */
    public static final int MAX_MOVES = 30;

    // ── State ─────────────────────────────────────────────────────────────────
    private int score;
    private int movesUsed;
    private int chainDepth; // current cascade level (reset each player move)

    // ── Constructor ───────────────────────────────────────────────────────────

    /** Creates a fresh score manager with zero score and zero moves. */
    public ScoreManager() {
        reset();
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Awards points for a completed match.
     *
     * <p>
     * The formula is: {@code (matchSize * POINTS_PER_CANDY
     * + max(0, matchSize-3) * BONUS_PER_EXTRA) * chainDepth}.
     * </p>
     *
     * @param matchSize number of candies removed in the match (≥ 3)
     */
    public void addMatchScore(int matchSize) {
        int base = matchSize * POINTS_PER_CANDY;
        int bonus = Math.max(0, matchSize - 3) * BONUS_PER_EXTRA;
        score += (base + bonus) * Math.max(1, chainDepth);
    }

    /** Increments the chain depth counter (call once per cascade level). */
    public void incrementChain() {
        chainDepth++;
    }

    /** Resets the chain depth back to 1 for the next player move. */
    public void resetChain() {
        chainDepth = 1;
    }

    /** Records that the player has made a swap move. */
    public void recordMove() {
        movesUsed++;
    }

    /** @return current accumulated score */
    public int getScore() {
        return score;
    }

    /** @return number of moves the player has made */
    public int getMovesUsed() {
        return movesUsed;
    }

    /** @return moves remaining before the game ends */
    public int getMovesRemaining() {
        return MAX_MOVES - movesUsed;
    }

    /** @return {@code true} when the player has reached the target score */
    public boolean isWon() {
        return score >= WIN_SCORE;
    }

    /** @return {@code true} when no moves remain */
    public boolean isOutOfMoves() {
        return movesUsed >= MAX_MOVES;
    }

    /** Resets all state to the start-of-game values. */
    public final void reset() {
        score = 0;
        movesUsed = 0;
        chainDepth = 1;
    }
}
