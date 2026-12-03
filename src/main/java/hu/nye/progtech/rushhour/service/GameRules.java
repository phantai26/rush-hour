package hu.nye.progtech.rushhour.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Player;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * The game logic built on {@link MoveValidator}: listing the possible moves,
 * applying a move and deciding the winner. Stateless: every method gets the board.
 */
public class GameRules {

    private final MoveValidator validator = new MoveValidator();

    /**
     * Every legal move of a car: all candidate moves along its axis that the validator accepts.
     *
     * @param board the current board
     * @param car   the car to move
     * @return the legal moves, shortest first in each direction
     */
    public List<Move> legalMoves(Board board, Vehicle car) {
        int longest = Math.max(board.rows(), board.cols());
        return Arrays.stream(Direction.values())
                .filter(car::canMove)
                .flatMap(direction -> IntStream.rangeClosed(1, longest)
                        .mapToObj(distance -> new Move(car.id(), direction, distance)))
                .filter(move -> validator.isValid(board, move))
                .toList();
    }

    /**
     * Applies a move and returns the new board. A hero car that leaves the board is removed.
     *
     * @param board the current board (not changed)
     * @param move  the move
     * @return the new board
     * @throws InvalidMoveException if the move breaks a rule
     */
    public Board apply(Board board, Move move) {
        validator.validate(board, move);
        Vehicle moved = board.vehicle(move.vehicleId()).orElseThrow().moved(move.direction(), move.distance());
        boolean stillOnBoard = moved.cells().stream().allMatch(board::contains);
        return stillOnBoard ? board.with(moved) : board.without(moved.id());
    }

    /** The winner is the player whose hero car has already left the board. */
    public Optional<Player> winner(Board board) {
        return Arrays.stream(Player.values())
                .filter(player -> board.vehicle(player.heroId()).isEmpty())
                .findFirst();
    }

    /**
     * Checks that a board can be used to start a game: both hero cars exist and lie
     * on the axis of their exit.
     *
     * @param board the board to check
     * @throws IllegalArgumentException if the board is not playable
     */
    public void requirePlayable(Board board) {
        for (Player player : Player.values()) {
            Vehicle hero = board.vehicle(player.heroId())
                    .orElseThrow(() -> new IllegalArgumentException("Missing hero car " + player.heroId()));
            if (!hero.canMove(player.exitDirection())) {
                throw new IllegalArgumentException("Hero car " + hero.id() + " must be horizontal");
            }
        }
    }
}
