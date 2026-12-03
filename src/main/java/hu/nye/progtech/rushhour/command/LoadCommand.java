package hu.nye.progtech.rushhour.command;

import java.io.IOException;
import java.nio.file.Path;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.SavedGame;
import hu.nye.progtech.rushhour.persistence.GameFileStore;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Loads a saved game or a board and continues playing from there.
 */
public class LoadCommand extends Command {

    private final GameFileStore files;
    private final GameRules rules;
    private final ConsoleView view;

    /** Creates the command. */
    public LoadCommand(GameFileStore files, GameRules rules, ConsoleView view) {
        super("load <file>", "load a saved game or a board", "load\\s+(\\S+)", ANY_PHASE);
        this.files = files;
        this.rules = rules;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) throws IOException {
        Path file = Path.of(input.group(1));
        SavedGame saved = files.load(file);
        rules.requirePlayable(saved.board());
        state.continueGame(saved);
        view.showMessage("Game loaded from " + file);
        view.showBoard(state);
    }
}
