package hu.nye.progtech.rushhour.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Immutable vehicle: a straight line of {@code length} cells. Moving a vehicle
 * creates a new object instead of changing this one.
 *
 * @param id          one-letter name shown on the board (A and B are the hero cars)
 * @param position    the top-left cell of the vehicle
 * @param length      number of cells, at least 2
 * @param orientation fixed axis of the vehicle
 */
public record Vehicle(char id, Position position, int length, Orientation orientation) {

    /** Validates the fields (a record's compact constructor runs before the fields are set). */
    public Vehicle {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(orientation, "orientation");
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle " + id + " must be at least 2 cells long");
        }
    }

    /** The occupied cells, starting from the top-left one. */
    public List<Position> cells() {
        Direction step = orientation == Orientation.HORIZONTAL ? Direction.RIGHT : Direction.DOWN;
        return IntStream.range(0, length)
                .mapToObj(i -> position.moved(step, i))
                .toList();
    }

    /** The leading cell when the vehicle moves in the given direction. */
    public Position front(Direction direction) {
        List<Position> cells = cells();
        return direction.isForward() ? cells.get(length - 1) : cells.get(0);
    }

    /** Can this vehicle slide in the given direction at all (is it on its axis)? */
    public boolean canMove(Direction direction) {
        return direction.orientation() == orientation;
    }

    /** A copy of this vehicle shifted by {@code distance} cells. */
    public Vehicle moved(Direction direction, int distance) {
        return new Vehicle(id, position.moved(direction, distance), length, orientation);
    }
}
