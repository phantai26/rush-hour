package hu.nye.progtech.rushhour.command;

import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GameState;

/**
 * Leaves the program: the game loop stops after this command.
 */
public class QuitCommand extends Command {

    /** Creates the command. */
    public QuitCommand() {
        super("quit", "leave the game", "quit|exit|q", ANY_PHASE);
    }

    @Override
    public void apply(GameState state, Matcher input) {
        state.requestExit();
    }
}
