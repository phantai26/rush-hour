package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.BoardTextFormat;
import org.junit.jupiter.api.Test;

class ComputerPlayerTest {

    private final GameRules rules = new GameRules();

    @Test
    void testChooseMoveShouldReturnLegalMoveWhenOnlyOneCarCanMove() {
        // given: only C can move, all the others are stuck; a fixed seed makes the test repeatable
        Board board = BoardTextFormat.fromLines(List.of(
                "AAXX",
                "YYBB",
                "CC.."));
        ComputerPlayer underTest = new ComputerPlayer(rules, new Random(42));

        // when
        Optional<Move> move = underTest.chooseMove(board);

        // then
        assertTrue(move.isPresent());
        assertEquals('C', move.get().vehicleId());
        assertTrue(rules.legalMoves(board, board.vehicle('C').orElseThrow()).contains(move.get()));
    }

    @Test
    void testChooseMoveShouldReturnEmptyWhenNoCarCanMove() {
        // given: a full board
        Board board = BoardTextFormat.fromLines(List.of(
                "CCD",
                "EED"));
        ComputerPlayer underTest = new ComputerPlayer(rules, new Random(1));

        // when
        Optional<Move> move = underTest.chooseMove(board);

        // then
        assertEquals(Optional.empty(), move);
    }
}
