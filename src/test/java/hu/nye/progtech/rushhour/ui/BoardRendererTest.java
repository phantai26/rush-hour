package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.persistence.BoardTextFormat;
import org.junit.jupiter.api.Test;

class BoardRendererTest {

    private final Board board = BoardTextFormat.fromLines(List.of("..C.", "AAC.", "..BB"));

    @Test
    void testRenderShouldShowCoordinatesExitsAndBracketsWhenColorsAreOff() {
        // given
        BoardRenderer underTest = new BoardRenderer(new Ansi(false));
        String nl = System.lineSeparator();

        // when: B moved in the last round
        String text = underTest.render(board, Set.of('B'));

        // then
        String expected = "       a  b  c  d " + nl
                + "     +------------+" + nl
                + "   1 | .  .  C  . |" + nl
                + "   2 | A  A  C  . >  EXIT of car A (you)" + nl
                + "   3 < .  . [B][B]|  < EXIT of car B (computer)" + nl
                + "     +------------+" + nl;
        assertEquals(expected, text);
    }

    @Test
    void testRenderShouldPaintHeroCarsGreenAndRedWhenColorsAreOn() {
        // given
        BoardRenderer underTest = new BoardRenderer(new Ansi(true));

        // when
        String text = underTest.render(board, Set.of());

        // then
        assertTrue(text.contains("\u001B[1;97;42m A \u001B[0m"));
        assertTrue(text.contains("\u001B[1;97;41m B \u001B[0m"));
    }

    @Test
    void testPaintShouldReturnPlainTextWhenNoCodesAreGiven() {
        // given
        Ansi underTest = new Ansi(true);

        // when
        String text = underTest.paint("x");

        // then
        assertEquals("x", text);
    }
}
