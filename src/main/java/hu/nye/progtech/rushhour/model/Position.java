package hu.nye.progtech.rushhour.model;

/**
 * Immutable cell coordinate. Internally 0-based; {@link #label()} gives the
 * human form (columns a, b, c..., rows 1, 2, 3...).
 *
 * @param row 0-based row index
 * @param col 0-based column index
 */
public record Position(int row, int col) {

    /** Returns the position {@code distance} steps away in the given direction. */
    public Position moved(Direction direction, int distance) {
        return new Position(row + direction.rowStep() * distance, col + direction.colStep() * distance);
    }

    /** Chess-like label, e.g. row 0 / col 2 gives "c1". */
    public String label() {
        return (char) ('a' + col) + String.valueOf(row + 1);
    }
}
