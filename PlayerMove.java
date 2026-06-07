package model;

/**
 * Represents a player's attempt to swap two candies.
 *
 * <p>
 * Encapsulates the coordinates of both cells involved in the swap.
 * The Controller creates a {@code PlayerMove} from raw mouse-click data
 * and passes it to {@link Game#makeMove(int, int, int, int)} so that the
 * Model never knows about UI events.
 * </p>
 */
public class PlayerMove {

    private final int row1, col1; // first selected cell
    private final int row2, col2; // second selected cell

    /**
     * @param row1 row of the first candy
     * @param col1 column of the first candy
     * @param row2 row of the second candy
     * @param col2 column of the second candy
     */
    public PlayerMove(int row1, int col1, int row2, int col2) {
        this.row1 = row1;
        this.col1 = col1;
        this.row2 = row2;
        this.col2 = col2;
    }

    public int getRow1() {
        return row1;
    }

    public int getCol1() {
        return col1;
    }

    public int getRow2() {
        return row2;
    }

    public int getCol2() {
        return col2;
    }

    @Override
    public String toString() {
        return String.format("Move[(%d,%d)↔(%d,%d)]", row1, col1, row2, col2);
    }
}
