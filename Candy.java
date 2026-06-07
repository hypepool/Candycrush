package model;

import java.awt.Color;

/**
 * Abstract base class representing a candy on the game board.
 *
 * <p>
 * This class defines the shared interface and state for all candy types.
 * Subclasses provide specific colors and type identifiers via polymorphism.
 * </p>
 *
 * <p>
 * Design: Uses the Template Method pattern — subclasses supply their
 * concrete color and type while the base class handles common state such as
 * selection and matching flags.
 * </p>
 */
public abstract class Candy {

    // ── State flags ───────────────────────────────────────────────────────────
    /** Whether this candy is currently selected by the player. */
    private boolean selected;

    /** Whether this candy has been marked as part of a match (to be removed). */
    private boolean matched;

    // ── Abstract interface ────────────────────────────────────────────────────

    /**
     * Returns the display colour of this candy.
     * Each subclass maps to exactly one unique {@link Color}.
     *
     * @return the {@link Color} associated with this candy type
     */
    public abstract Color getColor();

    /**
     * Returns a short, human-readable type identifier (e.g. "Red", "Blue").
     * Used for equality checks and debugging.
     *
     * @return the candy type name
     */
    public abstract String getType();

    // ── Equality ──────────────────────────────────────────────────────────────

    /**
     * Two candies are equal if they share the same type string.
     * Null-safe; a {@code null} argument returns {@code false}.
     *
     * @param other the candy to compare against
     * @return {@code true} when both candies have the same type
     */
    public boolean matches(Candy other) {
        if (other == null)
            return false;
        return this.getType().equals(other.getType());
    }

    // ── Selection ─────────────────────────────────────────────────────────────

    /** @return {@code true} if the player has selected this candy */
    public boolean isSelected() {
        return selected;
    }

    /** Marks or clears the player selection on this candy. */
    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    // ── Match flag ────────────────────────────────────────────────────────────

    /** @return {@code true} if this candy belongs to a resolved match */
    public boolean isMatched() {
        return matched;
    }

    /** Marks this candy as part of a resolved match, pending removal. */
    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    // ── Debug ─────────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return getType().substring(0, 1); // single-letter abbreviation for board dumps
    }
}
