package hu.nye.progtech.rushhour.model;

/**
 * The life cycle of a game. Every command says in which phases it may be used.
 * <pre>
 *   PLAYING --(a hero car leaves the board)--&gt; GAME_ENDED --(new / load)--&gt; PLAYING
 * </pre>
 */
public enum GamePhase {
    /** The players are moving in turns. */
    PLAYING,
    /** Somebody has won; only new game, load, scores, help and quit are allowed. */
    GAME_ENDED
}
