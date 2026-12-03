package hu.nye.progtech.rushhour.persistence;

import java.util.List;

import hu.nye.progtech.rushhour.model.HighScore;

/**
 * Stores how many games each player has won. An interface, so the game does not
 * depend on the database (and tests can use a Mockito mock instead).
 */
public interface HighScoreRepository {

    /** Records a finished game of the player; adds the player if it is new. */
    void saveResult(String playerName, boolean won);

    /** The best players, most wins first. */
    List<HighScore> findTop(int limit);
}
