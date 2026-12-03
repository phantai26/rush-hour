package hu.nye.progtech.rushhour.service;

import java.util.Arrays;
import java.util.Optional;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Player;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * All sliding rules of Rush Hour, checked one by one. Every broken rule has its
 * own, clear error message:
 * <ol>
 *   <li>the car must exist,</li>
 *   <li>a car moves only along its own axis (no rotation),</li>
 *   <li>every cell on the way must be free (no jumping over or overlapping),</li>
 *   <li>a car may not leave the board, except a hero car through its own exit.</li>
 * </ol>
 */
public class MoveValidator {

    /**
     * Checks a move.
     *
     * @param board the current board
     * @param move  the move to check
     * @throws InvalidMoveException with the reason, if the move breaks a rule
     */
    public void validate(Board board, Move move) {
        // rule 1: the car exists
        Vehicle car = board.vehicle(move.vehicleId())
                .orElseThrow(() -> new InvalidMoveException("There is no car " + move.vehicleId() + " on the board"));

        // rule 2: only along its axis
        if (!car.canMove(move.direction())) {
            String axis = car.orientation() == Orientation.HORIZONTAL
                    ? "horizontal: use L or R"
                    : "vertical: use U or D";
            throw new InvalidMoveException("Car " + car.id() + " is " + axis);
        }

        // rules 3 and 4: walk the way cell by cell
        Position front = car.front(move.direction());
        for (int step = 1; step <= move.distance(); step++) {
            Position cell = front.moved(move.direction(), step);
            if (!board.contains(cell)) {
                checkExit(car, move, step);
                return;
            }
            Optional<Vehicle> blocker = board.vehicleAt(cell);
            if (blocker.isPresent()) {
                throw new InvalidMoveException("Car " + blocker.get().id() + " blocks the way at " + cell.label());
            }
        }
    }

    /** Same check, answered with true / false instead of an exception. */
    public boolean isValid(Board board, Move move) {
        try {
            validate(board, move);
            return true;
        } catch (InvalidMoveException e) {
            return false;
        }
    }

    /** The car reached the edge of the board after {@code step} cells. */
    private void checkExit(Vehicle car, Move move, int step) {
        if (!isOwnExit(car, move.direction())) {
            throw new InvalidMoveException("Car " + car.id() + " cannot leave the board on that side");
        }
        if (step < move.distance()) {
            throw new InvalidMoveException("Too far: car " + car.id() + " drives out after " + step
                    + " cell(s), type " + new Move(car.id(), move.direction(), step));
        }
    }

    private boolean isOwnExit(Vehicle car, Direction direction) {
        return Arrays.stream(Player.values())
                .anyMatch(player -> player.heroId() == car.id() && player.exitDirection() == direction);
    }
}
