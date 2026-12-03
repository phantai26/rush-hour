package hu.nye.progtech.rushhour.ui;

import java.util.Set;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Player;
import hu.nye.progtech.rushhour.model.Position;

/**
 * Draws the board as text. Every car has its own colour, cars moved in the last
 * round are shown in brackets, and the exits are marked:
 * <pre>
 *         a  b  c  d
 *      +------------+
 *    1 | .  .  C  . |
 *    2 | A  A  C  . &gt;  EXIT of car A (you)
 *    3 &lt; .  . [B][B]|  &lt; EXIT of car B (computer)
 *      +------------+
 * </pre>
 */
public class BoardRenderer {

    /** Background colours for the obstacle cars (A is green, B is red). */
    private static final String[] CAR_BACKGROUNDS = {"43", "46", "45", "47", "103", "106", "105", "104"};

    private final Ansi ansi;

    public BoardRenderer(Ansi ansi) {
        this.ansi = ansi;
    }

    /**
     * Returns the board as multi-line text.
     *
     * @param board       the board to draw
     * @param highlighted ids of the cars to show in brackets (the ones that just moved)
     */
    public String render(Board board, Set<Character> highlighted) {
        String newLine = System.lineSeparator();
        String border = "     +" + "-".repeat(3 * board.cols()) + "+" + newLine;
        StringBuilder text = new StringBuilder("      ");
        for (int col = 0; col < board.cols(); col++) {
            text.append(' ').append((char) ('a' + col)).append(' ');
        }
        text.append(newLine).append(border);
        for (int row = 0; row < board.rows(); row++) {
            boolean exitOfA = isHeroRow(board, Player.HUMAN, row);
            boolean exitOfB = isHeroRow(board, Player.COMPUTER, row);
            text.append(String.format("%4d ", row + 1));
            text.append(exitOfB ? ansi.paint("<", Ansi.BOLD, Ansi.RED) : "|");
            for (int col = 0; col < board.cols(); col++) {
                text.append(cell(board.symbolAt(new Position(row, col)), highlighted));
            }
            text.append(exitOfA ? ansi.paint(">  EXIT of car A (you)", Ansi.BOLD, Ansi.GREEN) : "|");
            if (exitOfB) {
                text.append(ansi.paint("  < EXIT of car B (computer)", Ansi.BOLD, Ansi.RED));
            }
            text.append(newLine);
        }
        return text.append(border).toString();
    }

    private String cell(char symbol, Set<Character> highlighted) {
        if (symbol == Board.EMPTY) {
            return ansi.paint(" . ", Ansi.DIM);
        }
        String text = highlighted.contains(symbol) ? "[" + symbol + "]" : " " + symbol + " ";
        return ansi.paint(text, carStyle(symbol));
    }

    private String[] carStyle(char id) {
        if (id == Player.HUMAN.heroId()) {
            return new String[] {Ansi.BOLD, Ansi.WHITE_TEXT, Ansi.GREEN_BACKGROUND};
        }
        if (id == Player.COMPUTER.heroId()) {
            return new String[] {Ansi.BOLD, Ansi.WHITE_TEXT, Ansi.RED_BACKGROUND};
        }
        return new String[] {Ansi.BOLD, Ansi.BLACK_TEXT, CAR_BACKGROUNDS[(id - 'A') % CAR_BACKGROUNDS.length]};
    }

    private boolean isHeroRow(Board board, Player player, int row) {
        return board.vehicle(player.heroId())
                .map(hero -> hero.position().row() == row)
                .orElse(false);
    }
}
