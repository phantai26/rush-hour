package hu.nye.progtech.rushhour.command;

import java.util.function.Supplier;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Starts the game again from the starting level.
 */
public class NewGameCommand extends Command {

    private final Supplier<Board> startBoard;
    private final ConsoleView view;

    /**
     * Creates the command.
     *
     * @param startBoard gives the starting board (a lambda / method reference)
     * @param view       the console
     */
    public NewGameCommand(Supplier<Board> startBoard, ConsoleView view) {
        super("new", "start a new game", "new|restart", ANY_PHASE);
        this.startBoard = startBoard;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) {
        state.startNewGame(startBoard.get());
        view.showMessage("New game started.");
        view.showBoard(state);
    }
}
