package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.BoardTextFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Every rule is tested on its own: the exception type AND its message must be right.
 * The board used by all tests:
 * <pre>
 *     a b c d
 *   1 A A . F
 *   2 . . . F
 *   3 B B . .
 * </pre>
 */
class MoveValidatorTest {

    private MoveValidator underTest;
    private Board board;

    @BeforeEach
    void setUp() {
        underTest = new MoveValidator();
        board = BoardTextFormat.fromLines(List.of(
                "AA.F",
                "...F",
                "BB.."));
    }

    /** Runs the validator, expects an InvalidMoveException and returns its message. */
    private String rejectionOf(Move move) {
        InvalidMoveException exception = assertThrows(InvalidMoveException.class,
                () -> underTest.validate(board, move));
        return exception.getMessage();
    }

    @Test
    void testValidateShouldAcceptMoveWhenPathIsFree() {
        // given
        Move move = new Move('A', Direction.RIGHT, 1);

        // when / then
        assertDoesNotThrow(() -> underTest.validate(board, move));
        assertTrue(underTest.isValid(board, new Move('F', Direction.DOWN, 1)));
    }

    @Test
    void testValidateShouldAcceptExitWhenHeroDrivesOutThroughItsOwnExit() {
        // given: B stands at the left edge, its exit is on the left
        Move move = new Move('B', Direction.LEFT, 1);

        // when
        boolean valid = underTest.isValid(board, move);

        // then
        assertTrue(valid);
    }

    @Test
    void testValidateShouldThrowExceptionWhenCarDoesNotExist() {
        // given
        Move move = new Move('Z', Direction.UP, 1);

        // when
        String message = rejectionOf(move);

        // then
        assertEquals("There is no car Z on the board", message);
    }

    @Test
    void testValidateShouldThrowExceptionWhenDirectionIsNotOnTheAxis() {
        // given: A is horizontal, F is vertical
        Move carADown = new Move('A', Direction.DOWN, 1);
        Move carFLeft = new Move('F', Direction.LEFT, 1);

        // when / then
        assertEquals("Car A is horizontal: use L or R", rejectionOf(carADown));
        assertEquals("Car F is vertical: use U or D", rejectionOf(carFLeft));
    }

    @Test
    void testValidateShouldThrowExceptionWhenAnotherCarBlocksTheWay() {
        // given: c1 is free, d1 is F
        Move move = new Move('A', Direction.RIGHT, 2);

        // when
        String message = rejectionOf(move);

        // then
        assertEquals("Car F blocks the way at d1", message);
    }

    @Test
    void testValidateShouldThrowExceptionWhenCarWouldLeaveTheBoardOnTheWrongSide() {
        // given: A's exit is on the right, F is not a hero, B's exit is on the left
        Move carALeft = new Move('A', Direction.LEFT, 1);
        Move carFUp = new Move('F', Direction.UP, 1);
        Move carBRight = new Move('B', Direction.RIGHT, 3);

        // when / then
        assertEquals("Car A cannot leave the board on that side", rejectionOf(carALeft));
        assertEquals("Car F cannot leave the board on that side", rejectionOf(carFUp));
        assertEquals("Car B cannot leave the board on that side", rejectionOf(carBRight));
    }

    @Test
    void testValidateShouldThrowExceptionWhenExitMoveIsTooLong() {
        // given: B drives out after 1 cell, so 2 is too far
        Move move = new Move('B', Direction.LEFT, 2);

        // when
        String message = rejectionOf(move);

        // then
        assertEquals("Too far: car B drives out after 1 cell(s), type B L 1", message);
        assertFalse(underTest.isValid(board, move));
    }
}
