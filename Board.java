package model;

// import factory.CandyFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The game board — the heart of the Model layer.
 *
 * <p>
 * Responsibilities:
 * </p>
 * <ol>
 * <li>Maintain an 8×8 grid of {@link Cell} objects, each holding a
 * {@link Candy}.</li>
 * <li>Validate and execute candy swaps.</li>
 * <li>Detect all horizontal and vertical matches (≥ 3 of same type).</li>
 * <li>Remove matched candies and trigger gravity so candies fall down.</li>
 * <li>Refill empty cells from the top with new random candies.</li>
 * <li>Support chain reactions by re-running match/remove/fill until
 * stable.</li>
 * </ol>
 *
 * <p>
 * The board never touches the UI; observers (the Controller) call
 * {@link #processMatches()} and inspect the returned match list.
 * </p>
 */
public class Board {

    // ── Constants ─────────────────────────────────────────────────────────────
    /** Board dimension (BOARD_SIZE × BOARD_SIZE grid). */
    public static final int BOARD_SIZE = 8;

    /** Minimum run length that counts as a match. */
    private static final int MIN_MATCH = 3;

    // ── State ─────────────────────────────────────────────────────────────────
    private final Cell[][] grid;
    private final Random rng;
    private final ScoreManager scoreManager;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Creates and fully initialises a new board.
     *
     * @param scoreManager the shared score tracker
     */
    public Board(ScoreManager scoreManager) {
        this.scoreManager = scoreManager;
        this.rng = new Random();
        this.grid = new Cell[BOARD_SIZE][BOARD_SIZE];
        initGrid();
    }

    // ── Initialisation ────────────────────────────────────────────────────────

    /**
     * Fills every cell with a random candy, ensuring no match exists at start.
     * A "no-initial-match" guarantee keeps the first board state neutral.
     */
    private void initGrid() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                grid[r][c] = new Cell(r, c);
                grid[r][c].setCandy(randomCandyNoMatch(r, c));
            }
        }
    }

    /**
     * Generates a random candy that does not immediately form a match
     * with the two cells to the left or the two cells above.
     */
    private Candy randomCandyNoMatch(int row, int col) {
        List<Integer> forbidden = new ArrayList<>();

        // Check two cells to the left
        if (col >= 2) {
            String l1 = grid[row][col - 1].getCandy().getType();
            String l2 = grid[row][col - 2].getCandy().getType();
            if (l1.equals(l2))
                forbidden.add(typeIndex(l1));
        }
        // Check two cells above
        if (row >= 2) {
            String u1 = grid[row - 1][col].getCandy().getType();
            String u2 = grid[row - 2][col].getCandy().getType();
            if (u1.equals(u2))
                forbidden.add(typeIndex(u1));
        }

        int idx;
        do {
            idx = rng.nextInt(CandyFactory.TYPE_COUNT);
        } while (forbidden.contains(idx));

        return CandyFactory.create(idx);
    }

    /**
     * Maps a type name back to its factory index (brute-force — only called at
     * init).
     */
    private int typeIndex(String type) {
        for (int i = 0; i < CandyFactory.TYPE_COUNT; i++) {
            if (CandyFactory.create(i).getType().equals(type))
                return i;
        }
        return 0;
    }

    // ── Public accessors ──────────────────────────────────────────────────────

    /**
     * Returns the candy at the given grid position (may be {@code null} briefly
     * between gravity and refill phases).
     *
     * @param row row index 0–7
     * @param col column index 0–7
     * @return the {@link Candy} occupying that cell
     */
    public Candy getCandyAt(int row, int col) {
        return grid[row][col].getCandy();
    }

    /**
     * Returns the {@link Cell} at the given position.
     *
     * @param row row index
     * @param col column index
     * @return the cell
     */
    public Cell getCellAt(int row, int col) {
        return grid[row][col];
    }

    // ── Swap logic ────────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the two cells are orthogonally adjacent (one step
     * horizontally or vertically — diagonal swaps are not allowed).
     *
     * @param r1 row of first cell
     * @param c1 column of first cell
     * @param r2 row of second cell
     * @param c2 column of second cell
     * @return whether the two positions are adjacent
     */
    public boolean areAdjacent(int r1, int c1, int r2, int c2) {
        int dr = Math.abs(r1 - r2);
        int dc = Math.abs(c1 - c2);
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1);
    }

    /**
     * Attempts to swap the candies at two adjacent cells.
     *
     * <p>
     * A swap is valid only if it creates at least one match.
     * If the swap is invalid, the candies are swapped back and the method
     * returns {@code false}.
     * </p>
     *
     * @param r1 row of first cell
     * @param c1 column of first cell
     * @param r2 row of second cell
     * @param c2 column of second cell
     * @return {@code true} if the swap was valid and executed
     */
    public boolean trySwap(int r1, int c1, int r2, int c2) {
        if (!areAdjacent(r1, c1, r2, c2))
            return false;

        doSwap(r1, c1, r2, c2);

        if (findMatches().isEmpty()) {
            // Revert — the swap did not produce any matches
            doSwap(r1, c1, r2, c2);
            return false;
        }
        return true;
    }

    /** Performs the raw candy swap between two cells, no validation. */
    private void doSwap(int r1, int c1, int r2, int c2) {
        Candy tmp = grid[r1][c1].getCandy();
        grid[r1][c1].setCandy(grid[r2][c2].getCandy());
        grid[r2][c2].setCandy(tmp);
    }

    // ── Match detection ───────────────────────────────────────────────────────

    /**
     * Scans every row and column for runs of ≥ MIN_MATCH identical candy types.
     *
     * @return a list of matched {@link Cell} groups; empty if none found
     */
    public List<List<Cell>> findMatches() {
        // Use a boolean grid to avoid double-counting overlapping matches
        boolean[][] marked = new boolean[BOARD_SIZE][BOARD_SIZE];
        List<List<Cell>> matches = new ArrayList<>();

        // ── Horizontal scan ──────────────────────────────────────────────────
        for (int r = 0; r < BOARD_SIZE; r++) {
            int c = 0;
            while (c < BOARD_SIZE) {
                Candy anchor = grid[r][c].getCandy();
                if (anchor == null) {
                    c++;
                    continue;
                }

                int end = c + 1;
                while (end < BOARD_SIZE
                        && grid[r][end].getCandy() != null
                        && grid[r][end].getCandy().matches(anchor)) {
                    end++;
                }

                if (end - c >= MIN_MATCH) {
                    List<Cell> group = new ArrayList<>();
                    for (int k = c; k < end; k++) {
                        if (!marked[r][k]) {
                            marked[r][k] = true;
                        }
                        group.add(grid[r][k]);
                    }
                    matches.add(group);
                }
                c = end;
            }
        }

        // ── Vertical scan ────────────────────────────────────────────────────
        for (int c = 0; c < BOARD_SIZE; c++) {
            int r = 0;
            while (r < BOARD_SIZE) {
                Candy anchor = grid[r][c].getCandy();
                if (anchor == null) {
                    r++;
                    continue;
                }

                int end = r + 1;
                while (end < BOARD_SIZE
                        && grid[end][c].getCandy() != null
                        && grid[end][c].getCandy().matches(anchor)) {
                    end++;
                }

                if (end - r >= MIN_MATCH) {
                    List<Cell> group = new ArrayList<>();
                    for (int k = r; k < end; k++) {
                        group.add(grid[k][c]);
                    }
                    matches.add(group);
                }
                r = end;
            }
        }

        return matches;
    }

    // ── Match processing pipeline ─────────────────────────────────────────────

    /**
     * Runs the full match-remove-fall-refill pipeline until the board is stable.
     *
     * <p>
     * Each iteration is one "cascade level". The score manager's chain depth
     * is incremented per level so chain bonuses apply correctly.
     * </p>
     *
     * @return total number of candies removed across all chain levels
     */
    public int processMatches() {
        int totalRemoved = 0;
        scoreManager.resetChain();

        List<List<Cell>> matches = findMatches();
        while (!matches.isEmpty()) {
            // Mark and remove matched candies
            int removed = removeMatches(matches);
            totalRemoved += removed;

            // Award score for this chain level
            for (List<Cell> group : matches) {
                scoreManager.addMatchScore(group.size());
            }
            scoreManager.incrementChain();

            // Apply gravity and refill
            applyGravity();
            refill();

            // Check for new matches (chain reaction)
            matches = findMatches();
        }

        return totalRemoved;
    }

    /**
     * Nulls out the candy in every cell that belongs to at least one match.
     * Duplicate cells (e.g. crossing H+V match) are handled safely.
     *
     * @param matches list of match groups from {@link #findMatches()}
     * @return number of individual cells cleared
     */
    private int removeMatches(List<List<Cell>> matches) {
        boolean[][] cleared = new boolean[BOARD_SIZE][BOARD_SIZE];
        int count = 0;
        for (List<Cell> group : matches) {
            for (Cell cell : group) {
                if (!cleared[cell.getRow()][cell.getCol()]) {
                    cell.setCandy(null);
                    cleared[cell.getRow()][cell.getCol()] = true;
                    count++;
                }
            }
        }
        return count;
    }

    // ── Gravity ───────────────────────────────────────────────────────────────

    /**
     * Applies gravity: non-null candies fall downward to fill empty cells below
     * them in the same column.
     *
     * <p>
     * Works bottom-up so multiple empty cells per column are handled in one pass.
     * </p>
     */
    private void applyGravity() {
        for (int c = 0; c < BOARD_SIZE; c++) {
            // Collect non-null candies top-to-bottom
            List<Candy> survivors = new ArrayList<>();
            for (int r = 0; r < BOARD_SIZE; r++) {
                if (!grid[r][c].isEmpty()) {
                    survivors.add(grid[r][c].getCandy());
                }
            }

            // Re-place them at the bottom of the column
            int fillFrom = BOARD_SIZE - 1;
            for (int i = survivors.size() - 1; i >= 0; i--) {
                grid[fillFrom--][c].setCandy(survivors.get(i));
            }

            // Empty the top cells that are now unoccupied
            for (int r = fillFrom; r >= 0; r--) {
                grid[r][c].setCandy(null);
            }
        }
    }

    // ── Refill ────────────────────────────────────────────────────────────────

    /**
     * Fills every empty cell with a freshly generated random candy.
     * New candies enter from the top (row 0) downward.
     */
    private void refill() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (grid[r][c].isEmpty()) {
                    grid[r][c].setCandy(
                            CandyFactory.create(rng.nextInt(CandyFactory.TYPE_COUNT)));
                }
            }
        }
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Clears every cell and re-initialises the board to a fresh state.
     * The score manager is NOT reset here — call {@code ScoreManager.reset()}
     * separately if needed.
     */
    public void reset() {
        initGrid();
    }

    /**
     * Checks whether the board contains at least one possible swap that would
     * produce a match (i.e. the game is not in a dead-end state).
     *
     * @return {@code true} if a valid move exists somewhere on the board
     */
    public boolean hasPossibleMove() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                // Try swapping with right neighbour
                if (c + 1 < BOARD_SIZE && wouldMatchAfterSwap(r, c, r, c + 1))
                    return true;
                // Try swapping with bottom neighbour
                if (r + 1 < BOARD_SIZE && wouldMatchAfterSwap(r, c, r + 1, c))
                    return true;
            }
        }
        return false;
    }

    /** Performs a temporary swap, checks for matches, then swaps back. */
    private boolean wouldMatchAfterSwap(int r1, int c1, int r2, int c2) {
        doSwap(r1, c1, r2, c2);
        boolean hasMatch = !findMatches().isEmpty();
        doSwap(r1, c1, r2, c2);
        return hasMatch;
    }

    // ── Debug ─────────────────────────────────────────────────────────────────

    /** Prints the board to stdout (useful for unit testing without a GUI). */
    public void printBoard() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                Candy candy = grid[r][c].getCandy();
                System.out.print((candy == null ? "·" : candy) + " ");
            }
            System.out.println();
        }
    }
}
