package hu.nye.progtech.rushhour.model;

import java.util.Objects;

/**
 * Snapshot of a game that is written to / read from a file: not only the board,
 * but the whole game state. (It is always the player's turn when saving.)
 *
 * @param playerName name of the human player (empty if the file does not contain it)
 * @param round      the current round, at least 1
 * @param board      the board state
 */
public record SavedGame(String playerName, int round, Board board) {

    /** Validates the fields. */
    public SavedGame {
        Objects.requireNonNull(playerName, "playerName");
        Objects.requireNonNull(board, "board");
        if (round < 1) {
            throw new IllegalArgumentException("Round must be at least 1");
        }
    }
}
