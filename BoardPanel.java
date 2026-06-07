package view;

import model.Board;
import model.Candy;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * The grid area of the game window.
 *
 * <p>
 * Renders the 8×8 candy board using Java2D shapes (no image assets required).
 * Each cell is drawn as a rounded rectangle; the candy inside is an oval with a
 * glossy highlight highlight that gives a sugary look.
 * </p>
 *
 * <p>
 * This class is pure View — it reads from {@link Board} but never writes to
 * it. User clicks are forwarded to the registered {@link CellClickListener}
 * (implemented by the Controller).
 * </p>
 */
public class BoardPanel extends JPanel {

    // ── Layout constants ──────────────────────────────────────────────────────
    /** Pixel size of each grid cell. */
    public static final int CELL_SIZE = 72;

    /** Padding between cells. */
    public static final int CELL_GAP = 4;

    /** Inset of the candy circle inside the cell. */
    private static final int CANDY_INSET = 8;

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color BG_COLOR = new Color(30, 20, 60);
    private static final Color CELL_COLOR = new Color(50, 40, 90);
    private static final Color SELECTED_COLOR = new Color(255, 230, 80);
    private static final Color HIGHLIGHT_ALPHA = new Color(255, 255, 255, 60);

    // ── Dependencies ──────────────────────────────────────────────────────────
    private final Board board;

    // ── Selection state ───────────────────────────────────────────────────────
    /** Row of the currently selected cell, or -1 if none. */
    private int selectedRow = -1;
    /** Column of the currently selected cell, or -1 if none. */
    private int selectedCol = -1;

    // ── Callback ──────────────────────────────────────────────────────────────

    /**
     * Callback interface for cell-click events.
     * Implemented by the Controller so that the View stays decoupled.
     */
    public interface CellClickListener {
        /**
         * Called when the player clicks a cell on the board.
         *
         * @param row cell row (0–7)
         * @param col cell column (0–7)
         */
        void onCellClicked(int row, int col);
    }

    private CellClickListener clickListener;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * @param board the board model to render
     */
    public BoardPanel(Board board) {
        this.board = board;

        int totalSize = Board.BOARD_SIZE * (CELL_SIZE + CELL_GAP) + CELL_GAP;
        setPreferredSize(new Dimension(totalSize, totalSize));
        setBackground(BG_COLOR);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });
    }

    /** Registers the callback that receives cell-click notifications. */
    public void setCellClickListener(CellClickListener listener) {
        this.clickListener = listener;
    }

    // ── Selection helpers ─────────────────────────────────────────────────────

    /** Highlights the cell at (row, col) as selected. */
    public void setSelected(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        repaint();
    }

    /** Clears any current cell selection. */
    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        repaint();
    }

    // ── Painting ──────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < Board.BOARD_SIZE; r++) {
            for (int c = 0; c < Board.BOARD_SIZE; c++) {
                drawCell(g2, r, c);
            }
        }
    }

    /**
     * Draws one cell: background tile, optional selection glow, candy circle,
     * and specular highlight.
     */
    private void drawCell(Graphics2D g2, int row, int col) {
        int x = CELL_GAP + col * (CELL_SIZE + CELL_GAP);
        int y = CELL_GAP + row * (CELL_SIZE + CELL_GAP);

        // ── Cell background ──────────────────────────────────────────────────
        boolean isSelected = (row == selectedRow && col == selectedCol);
        Color cellBg = isSelected ? SELECTED_COLOR : CELL_COLOR;

        g2.setColor(cellBg);
        g2.fill(new RoundRectangle2D.Float(x, y, CELL_SIZE, CELL_SIZE, 14, 14));

        // ── Candy circle ─────────────────────────────────────────────────────
        Candy candy = board.getCandyAt(row, col);
        if (candy == null)
            return;

        int cx = x + CANDY_INSET;
        int cy = y + CANDY_INSET;
        int diameter = CELL_SIZE - 2 * CANDY_INSET;

        // Base colour
        g2.setColor(candy.getColor());
        g2.fill(new Ellipse2D.Float(cx, cy, diameter, diameter));

        // Dark border
        g2.setColor(candy.getColor().darker().darker());
        g2.setStroke(new BasicStroke(2.5f));
        g2.draw(new Ellipse2D.Float(cx, cy, diameter, diameter));

        // Specular highlight (top-left arc)
        g2.setColor(HIGHLIGHT_ALPHA);
        g2.fill(new Ellipse2D.Float(cx + diameter * 0.15f, cy + diameter * 0.1f,
                diameter * 0.4f, diameter * 0.35f));

        // Type initial (small letter inside candy)
        g2.setColor(new Color(255, 255, 255, 170));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String letter = candy.getType().substring(0, 1);
        FontMetrics fm = g2.getFontMetrics();
        int lx = cx + (diameter - fm.stringWidth(letter)) / 2;
        int ly = cy + (diameter + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(letter, lx, ly);
    }

    // ── Mouse handling ────────────────────────────────────────────────────────

    /**
     * Converts pixel coordinates to grid (row, col) and notifies the listener.
     */
    private void handleClick(int px, int py) {
        int col = (px - CELL_GAP) / (CELL_SIZE + CELL_GAP);
        int row = (py - CELL_GAP) / (CELL_SIZE + CELL_GAP);

        if (row >= 0 && row < Board.BOARD_SIZE && col >= 0 && col < Board.BOARD_SIZE) {
            if (clickListener != null) {
                clickListener.onCellClicked(row, col);
            }
        }
    }
}
