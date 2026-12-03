package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Player;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.persistence.BoardTextFormat;
import org.junit.jupiter.api.Test;

/**
 * The single rules are tested in {@link MoveValidatorTest}; here we test what GameRules builds on them.
 */
class GameRulesTest {

    private final GameRules underTest = new GameRules();

    private static Board board(String... rows) {
        return BoardTextFormat.fromLines(List.of(rows));
    }

    @Test
    void testLegalMovesShouldStopAtTheEdgeWhenCarIsNotAHero() {
        // given: C can go down 1, then the board ends; it can never go up
        Board board = board(
                "C...",
                "C...",
                "....");

        // when
        List<Move> moves = underTest.legalMoves(board, board.vehicle('C').orElseThrow());

        // then
        assertEquals(List.of(new Move('C', Direction.DOWN, 1)), moves);
    }

    @Test
    void testLegalMovesShouldIncludeExitMoveWhenHeroCanReachItsExit() {
        // given: A can move right 1 or 2, and 3 means driving out through its exit
        Board board = board(
                "AA..",
                "....");

        // when
        List<Move> moves = underTest.legalMoves(board, board.vehicle('A').orElseThrow());

        // then
        assertEquals(List.of(new Move('A', Direction.RIGHT, 1), new Move('A', Direction.RIGHT, 2),
                new Move('A', Direction.RIGHT, 3)), moves);
    }

    @Test
    void testLegalMovesShouldNotIncludeExitWhenEdgeIsNotTheHerosExit() {
        // given: B exits on the left, so it may not leave on the right
        Board board = board("..BB");

        // when
        List<Move> moves = underTest.legalMoves(board, board.vehicle('B').orElseThrow());

        // then
        assertEquals(List.of(new Move('B', Direction.LEFT, 1), new Move('B', Direction.LEFT, 2),
                new Move('B', Direction.LEFT, 3)), moves);
    }

    @Test
    void testApplyShouldReturnMovedBoardWhenMoveIsLegal() {
        // given
        Board board = board("AA..", "BB..");

        // when
        Board result = underTest.apply(board, new Move('A', Direction.RIGHT, 2));

        // then
        assertEquals(new Position(0, 2), result.vehicle('A').orElseThrow().position());
        assertEquals(Optional.empty(), underTest.winner(result));
    }

    @Test
    void testApplyShouldRemoveHeroAndDeclareWinnerWhenHeroExits() {
        // given
        Board board = board("..AA", "BB..");

        // when
        Board result = underTest.apply(board, new Move('A', Direction.RIGHT, 1));

        // then
        assertTrue(result.vehicle('A').isEmpty());
        assertEquals(Optional.of(Player.HUMAN), underTest.winner(result));
    }

    @Test
    void testApplyShouldThrowInvalidMoveExceptionWhenValidatorRejectsTheMove() {
        // given: C blocks A
        Board board = board("AAC.", "..C.");
        Move move = new Move('A', Direction.RIGHT, 1);

        // when
        InvalidMoveException exception = assertThrows(InvalidMoveException.class, () -> underTest.apply(board, move));

        // then
        assertEquals("Car C blocks the way at c1", exception.getMessage());
    }

    @Test
    void testRequirePlayableShouldNotThrowWhenBothHeroesAreHorizontal() {
        // given
        Board board = board("AA..", "..BB");

        // when / then
        assertDoesNotThrow(() -> underTest.requirePlayable(board));
    }

    @Test
    void testRequirePlayableShouldThrowExceptionWhenHeroIsMissingOrVertical() {
        // given
        Board withoutB = board("AA..");
        Board verticalB = board("AAB.", "..B.");

        // when / then
        assertThrows(IllegalArgumentException.class, () -> underTest.requirePlayable(withoutB));
        assertThrows(IllegalArgumentException.class, () -> underTest.requirePlayable(verticalB));
    }
}
