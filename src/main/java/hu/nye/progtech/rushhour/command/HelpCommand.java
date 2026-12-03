package hu.nye.progtech.rushhour.command;

import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Lists the commands that can be used right now.
 */
public class HelpCommand extends Command {

    private final CommandRegistry registry;
    private final ConsoleView view;

    /** Creates the command. */
    public HelpCommand(CommandRegistry registry, ConsoleView view) {
        super("help", "show this list", "help|\\?", ANY_PHASE);
        this.registry = registry;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) {
        view.showHelp(registry.availableIn(state.getPhase()));
    }
}
