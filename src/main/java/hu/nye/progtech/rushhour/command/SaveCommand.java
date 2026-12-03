package hu.nye.progtech.rushhour.command;

import java.io.IOException;
import java.nio.file.Path;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.SavedGame;
import hu.nye.progtech.rushhour.persistence.GameFileStore;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Saves the game state (player, round, board): {@code save game.txt} or {@code save game.xml}.
 */
public class SaveCommand extends Command {

    private final GameFileStore files;
    private final ConsoleView view;

    /** Creates the command. */
    public SaveCommand(GameFileStore files, ConsoleView view) {
        super("save <file>", "save the game as text (game.txt) or XML (game.xml)", "save\\s+(\\S+)", WHILE_PLAYING);
        this.files = files;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) throws IOException {
        Path file = Path.of(input.group(1));
        files.save(file, new SavedGame(state.getPlayerName(), state.getRound(), state.getBoard()));
        view.showMessage("Game saved to " + file);
    }
}
