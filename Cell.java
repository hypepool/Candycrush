package model;

/**
 * Represents a single cell on the game board.
 *
 * <p>
 * A {@code Cell} acts as a thin, position-aware wrapper around a
 * {@link Candy}. It knows its own row/column coordinates so that the board
 * can pass cells around without needing a parallel index structure.
 * </p>
 *
 * <p>
 * Encapsulation: the contained candy is only accessible through the
 * provided getter/setter, keeping the field private.
 * </p>
 */
public class Cell {

    // ── Position (immutable after construction) ───────────────────────────────
    private final int row;
    private final int col;

    // ── Content (mutable — candies fall into and out of cells) ────────────────
    private Candy candy;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Creates a cell at the specified grid position with no candy.
     *
     * @param row zero-based row index (0 = top)
     * @param col zero-based column index (0 = left)
     */
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.candy = null;
    }

    // ── Position accessors ────────────────────────────────────────────────────

    /** @return this cell's row index */
    public int getRow() {
        return row;
    }

    /** @return this cell's column index */
    public int getCol() {
        return col;
    }

    // ── Content accessors ─────────────────────────────────────────────────────

    /**
     * @return the candy occupying this cell, or {@code null} if the cell is
     *         empty (e.g. after a match before gravity runs)
     */
    public Candy getCandy() {
        return candy;
    }

    /** Replaces the candy in this cell (may be {@code null} to empty it). */
    public void setCandy(Candy candy) {
        this.candy = candy;
    }

    // ── Convenience ───────────────────────────────────────────────────────────

    /** @return {@code true} when no candy occupies this cell */
    public boolean isEmpty() {
        return candy == null;
    }

    // ── Debug ─────────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("Cell(%d,%d)[%s]", row, col,
                candy == null ? "·" : candy.getType());
    }
}
