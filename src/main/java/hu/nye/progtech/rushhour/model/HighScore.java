package hu.nye.progtech.rushhour.model;

/**
 * One line of the high score table.
 *
 * @param name player name
 * @param wins number of games won
 */
public record HighScore(String name, int wins) {
}
