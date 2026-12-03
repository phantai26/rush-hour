package hu.nye.progtech.rushhour.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GamePhase;

/**
 * The list of all commands. It finds the command that matches an input line.
 */
public class CommandRegistry {

    private final List<Command> commands = new ArrayList<>();

    /**
     * A command together with its matched input.
     *
     * @param command the command that recognised the line
     * @param input   the regex matcher holding the arguments
     */
    public record Match(Command command, Matcher input) {
    }

    public void register(Command command) {
        commands.add(command);
    }

    /** The first command whose syntax matches the line, if any. */
    public Optional<Match> find(String line) {
        return commands.stream()
                .flatMap(command -> command.match(line).map(input -> new Match(command, input)).stream())
                .findFirst();
    }

    /** Commands that can be used in the given phase (for the help screen). */
    public List<Command> availableIn(GamePhase phase) {
        return commands.stream()
                .filter(command -> command.isApplicableIn(phase))
                .toList();
    }
}
