package hu.nye.progtech.rushhour.command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GamePhase;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Runs the commands written in a text file, one per line, exactly as if the player
 * had typed them. Useful to replay or demonstrate a game. Example file:
 * <pre>
 * # my opening
 * F D 1
 * E U 1
 * </pre>
 */
public class ScriptCommand extends Command {

    private final Consumer<String> executor;
    private final ConsoleView view;

    /**
     * Creates the command.
     *
     * @param executor runs one input line (the game engine's own method)
     * @param view     the console
     */
    public ScriptCommand(Consumer<String> executor, ConsoleView view) {
        super("run <file>", "run the commands written in a text file", "run\\s+(\\S+)", ANY_PHASE);
        this.executor = executor;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) throws IOException {
        Path file = Path.of(input.group(1));
        List<String> lines = Files.readAllLines(file).stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        view.showMessage("Running " + lines.size() + " command(s) from " + file);
        for (String line : lines) {
            if (state.isExitRequested()) {
                return;
            }
            if (match(line).isPresent()) {
                view.showError("'run' cannot be used inside a command file");
                continue;
            }
            view.showMessage("> " + line);
            GamePhase before = state.getPhase();
            executor.accept(line);
            if (before == GamePhase.PLAYING && state.getPhase() == GamePhase.GAME_ENDED) {
                view.showMessage("The game is over, the rest of the file is skipped.");
                return;
            }
        }
    }
}
