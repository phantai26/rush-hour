package hu.nye.progtech.rushhour.model;

import java.util.Objects;

/**
 * Immutable description of one slide: which vehicle, where, how far.
 *
 * @param vehicleId id of the vehicle to move
 * @param direction sliding direction
 * @param distance  number of cells, at least 1 (long moves are allowed)
 */
public record Move(char vehicleId, Direction direction, int distance) {

    /** Validates the fields. */
    public Move {
        Objects.requireNonNull(direction, "direction");
        if (distance < 1) {
            throw new IllegalArgumentException("Distance must be at least 1");
        }
    }

    /** Same format the player types, e.g. "A R 2". */
    @Override
    public String toString() {
        return vehicleId + " " + direction.letter() + " " + distance;
    }
}
