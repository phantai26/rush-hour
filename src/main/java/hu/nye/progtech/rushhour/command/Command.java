package hu.nye.progtech.rushhour.command;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import hu.nye.progtech.rushhour.model.GamePhase;
import hu.nye.progtech.rushhour.model.GameState;

/**
 * Command design pattern: every thing the player can type is one subclass.
 * A command knows
 * <ul>
 *   <li>its syntax (a regular expression),</li>
 *   <li>in which game phases it is allowed,</li>
 *   <li>what it does ({@link #apply}).</li>
 * </ul>
 * Adding a new command = writing one new subclass; nothing else has to change.
 */
public abstract class Command {

    /** Allowed in every phase. */
    protected static final Set<GamePhase> ANY_PHASE = EnumSet.allOf(GamePhase.class);
    /** Allowed only while the game is running. */
    protected static final Set<GamePhase> WHILE_PLAYING = EnumSet.of(GamePhase.PLAYING);

    private final String syntax;
    private final String description;
    private final Pattern pattern;
    private final Set<GamePhase> allowedPhases;

    /**
     * Creates a command.
     *
     * @param syntax        how the user types it (shown in the help)
     * @param description   what it does (shown in the help)
     * @param regex         regular expression of the whole input line (case-insensitive)
     * @param allowedPhases phases in which the command can be used
     */
    protected Command(String syntax, String description, String regex, Set<GamePhase> allowedPhases) {
        this.syntax = syntax;
        this.description = description;
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        this.allowedPhases = allowedPhases;
    }

    /** Tries to match the input line; the matcher holds the arguments (regex groups). */
    public Optional<Matcher> match(String input) {
        Matcher matcher = pattern.matcher(input.strip());
        return matcher.matches() ? Optional.of(matcher) : Optional.empty();
    }

    public boolean isApplicableIn(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    public String getSyntax() {
        return syntax;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Executes the command.
     *
     * @param state the game state to read and change
     * @param input the matched input line; {@code input.group(1)} is the first argument
     * @throws IOException              if a file operation fails
     * @throws IllegalArgumentException if the input is not valid (e.g. an illegal move)
     */
    public abstract void apply(GameState state, Matcher input) throws IOException;
}
