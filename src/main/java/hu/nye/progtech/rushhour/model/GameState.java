package hu.nye.progtech.rushhour.model;

import java.util.List;

/**
 * Everything that changes while the program runs, kept in ONE place.
 * (The board itself is immutable: a move replaces it with a new board.)
 */
public class GameState {

    /** Name shown for the computer player. */
    public static final String COMPUTER_NAME = "Computer";

    private Board board;
    private String playerName = "Player";
    private GamePhase phase = GamePhase.PLAYING;
    private int round = 1;
    private List<Move> lastMoves = List.of();
    private boolean exitRequested;

    /** Starts a new game on the given board (round 1, nothing moved yet). */
    public void startNewGame(Board startBoard) {
        board = startBoard;
        phase = GamePhase.PLAYING;
        round = 1;
        lastMoves = List.of();
    }

    /** Continues a saved game from where it was left. */
    public void continueGame(SavedGame saved) {
        startNewGame(saved.board());
        round = saved.round();
        if (!saved.playerName().isBlank()) {
            playerName = saved.playerName();
        }
    }

    /** Closes a round: remembers its moves (to highlight them) and counts the round. */
    public void finishRound(List<Move> moves) {
        lastMoves = List.copyOf(moves);
        round++;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public int getRound() {
        return round;
    }

    public List<Move> getLastMoves() {
        return lastMoves;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void requestExit() {
        exitRequested = true;
    }
}
