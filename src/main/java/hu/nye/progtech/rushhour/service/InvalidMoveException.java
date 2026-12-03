package hu.nye.progtech.rushhour.service;

/**
 * Thrown by {@link MoveValidator} when a move breaks a rule. The message tells the
 * player exactly which rule, e.g. "Car F blocks the way at d3".
 */
public class InvalidMoveException extends IllegalArgumentException {

    public InvalidMoveException(String message) {
        super(message);
    }
}
