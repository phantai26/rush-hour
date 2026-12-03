package hu.nye.progtech.rushhour.model;

import java.util.Arrays;
import java.util.Locale;

/**
 * The four sliding directions. Each one knows how a position changes by one step.
 */
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int rowStep;
    private final int colStep;

    Direction(int rowStep, int colStep) {
        this.rowStep = rowStep;
        this.colStep = colStep;
    }

    public int rowStep() {
        return rowStep;
    }

    public int colStep() {
        return colStep;
    }

    /** The axis this direction moves along (LEFT/RIGHT: horizontal, UP/DOWN: vertical). */
    public Orientation orientation() {
        return rowStep == 0 ? Orientation.HORIZONTAL : Orientation.VERTICAL;
    }

    /** True for RIGHT and DOWN, the directions in which row/column indexes grow. */
    public boolean isForward() {
        return rowStep + colStep > 0;
    }

    /** One-letter short name used on the command line: U, D, L or R. */
    public char letter() {
        return name().charAt(0);
    }

    /**
     * Parses a direction from user text, e.g. "r", "R", "right".
     *
     * @throws IllegalArgumentException if the text does not name a direction
     */
    public static Direction fromText(String text) {
        String upper = text.toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(direction -> !upper.isEmpty() && direction.name().startsWith(upper))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown direction: " + text + " (use U, D, L or R)"));
    }
}
