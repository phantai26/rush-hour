package hu.nye.progtech.rushhour.ui;

/**
 * Colours text with ANSI escape codes. If colours are turned off, the text is
 * returned unchanged (useful for tests and for old consoles: run with --no-color).
 */
public class Ansi {

    public static final String BOLD = "1";
    public static final String DIM = "2";
    public static final String RED = "31";
    public static final String GREEN = "32";
    public static final String YELLOW = "33";
    public static final String CYAN = "36";
    public static final String BLACK_TEXT = "30";
    public static final String WHITE_TEXT = "97";
    public static final String RED_BACKGROUND = "41";
    public static final String GREEN_BACKGROUND = "42";

    private static final String ESCAPE = "\u001B[";
    private static final String RESET = ESCAPE + "0m";

    private final boolean enabled;

    public Ansi(boolean enabled) {
        this.enabled = enabled;
    }

    /** Wraps the text in the given style codes, e.g. {@code paint("hi", BOLD, RED)}. */
    public String paint(String text, String... codes) {
        if (!enabled || codes.length == 0) {
            return text;
        }
        return ESCAPE + String.join(";", codes) + "m" + text + RESET;
    }
}
