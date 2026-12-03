package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BoardTextFormatTest {

    @Test
    void testFromLinesShouldRecognizeVehiclesWhenGridIsValid() {
        // given: lowercase letters, a comment and a blank line
        List<String> lines = List.of("# comment", "..C.", "aaC.", "", "....");

        // when
        Board board = BoardTextFormat.fromLines(lines);

        // then
        assertEquals(3, board.rows());
        assertEquals(4, board.cols());
        assertEquals(new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL), board.vehicle('A').orElseThrow());
        assertEquals(new Vehicle('C', new Position(0, 2), 2, Orientation.VERTICAL), board.vehicle('C').orElseThrow());
    }

    @Test
    void testToLinesShouldReturnTheOriginalTextWhenBoardWasReadFromIt() {
        // given
        List<String> lines = List.of("..C.", "AAC.", "BB..");

        // when
        List<String> result = BoardTextFormat.toLines(BoardTextFormat.fromLines(lines));

        // then
        assertEquals(lines, result);
    }

    @Test
    void testFromLinesShouldThrowExceptionWhenInputIsEmpty() {
        // given
        List<String> lines = List.of("", "# only a comment");

        // when / then
        assertThrows(IllegalArgumentException.class, () -> BoardTextFormat.fromLines(lines));
    }

    /**
     * Rows separated by '/': different row lengths, invalid character, one-cell car,
     * broken line, L-shaped car.
     */
    @ParameterizedTest
    @ValueSource(strings = {"AA../...", "AA.#", "A...", "A.A.", "AA../.A.."})
    void testFromLinesShouldThrowExceptionWhenGridIsInvalid(String grid) {
        // given
        List<String> lines = List.of(grid.split("/"));

        // when / then
        assertThrows(IllegalArgumentException.class, () -> BoardTextFormat.fromLines(lines));
    }
}
