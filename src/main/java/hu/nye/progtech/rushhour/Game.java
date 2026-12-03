package hu.nye.progtech.rushhour;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import hu.nye.progtech.rushhour.command.Command;
import hu.nye.progtech.rushhour.command.CommandRegistry;
import hu.nye.progtech.rushhour.command.HelpCommand;
import hu.nye.progtech.rushhour.command.HintCommand;
import hu.nye.progtech.rushhour.command.LoadCommand;
import hu.nye.progtech.rushhour.command.MoveCommand;
import hu.nye.progtech.rushhour.command.NewGameCommand;
import hu.nye.progtech.rushhour.command.QuitCommand;
import hu.nye.progtech.rushhour.command.SaveCommand;
import hu.nye.progtech.rushhour.command.ScoresCommand;
import hu.nye.progtech.rushhour.command.ScriptCommand;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GamePhase;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Player;
import hu.nye.progtech.rushhour.persistence.DataAccessException;
import hu.nye.progtech.rushhour.persistence.GameFileStore;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The game engine (Controller of MVC). Its loop is very simple:
 * <ol>
 *   <li>read a line,</li>
 *   <li>find the command that matches it and is allowed in the current phase,</li>
 *   <li>run the command,</li>
 *   <li>check whether somebody has won.</li>
 * </ol>
 * What each command does is in the {@code command} package.
 */
public class Game {

    private static final Logger LOG = LoggerFactory.getLogger(Game.class);

    private final ConsoleView view;
    private final GameRules rules;
    private final GameFileStore files;
    private final HighScoreRepository scores;
    private final Path startLevel;
    private final GameState state = new GameState();
    private final CommandRegistry commands = new CommandRegistry();

    /**
     * Creates the game. Every dependency comes from outside (dependency injection),
     * so the tests can give fake input and mock objects.
     */
    public Game(ConsoleView view, GameRules rules, ComputerPlayer computer,
                GameFileStore files, HighScoreRepository scores, Path startLevel) {
        this.view = view;
        this.rules = rules;
        this.files = files;
        this.scores = scores;
        this.startLevel = startLevel;
        commands.register(new MoveCommand(rules, computer, view));
        commands.register(new HintCommand(rules, view));
        commands.register(new SaveCommand(files, view));
        commands.register(new LoadCommand(files, rules, view));
        commands.register(new NewGameCommand(this::loadStartLevel, view));
        commands.register(new ScoresCommand(scores, view));
        commands.register(new ScriptCommand(this::execute, view));
        commands.register(new HelpCommand(commands, view));
        commands.register(new QuitCommand());
    }

    /** Runs the program until the player quits. */
    public void start() {
        view.showWelcome();
        state.setPlayerName(view.askName());
        state.startNewGame(loadStartLevel());
        view.showBoard(state);
        while (!state.isExitRequested()) {
            Optional<String> line = view.readCommand(state);
            if (line.isEmpty()) {
                state.requestExit();
            } else {
                execute(line.get());
            }
        }
        view.showGoodbye();
    }

    /**
     * Runs one input line. Logging: every command on INFO, rejected input on WARN,
     * technical failures (file, database) on ERROR with the stack trace.
     */
    private void execute(String line) {
        LOG.info("{} typed: {}", state.getPlayerName(), line.strip());
        Optional<CommandRegistry.Match> match = commands.find(line);
        if (match.isEmpty()) {
            LOG.warn("Unknown command: {}", line.strip());
            view.showError("Unknown command: '" + line.strip() + "'. Type 'help' to see the commands.");
            return;
        }
        Command command = match.get().command();
        if (!command.isApplicableIn(state.getPhase())) {
            LOG.warn("Command not allowed in phase {}: {}", state.getPhase(), line.strip());
            view.showError("'" + command.getSyntax() + "' cannot be used now: the game is over.");
            return;
        }
        try {
            command.apply(state, match.get().input());
            checkGameOver();
        } catch (IllegalArgumentException e) {
            LOG.warn("Rejected '{}': {}", line.strip(), e.getMessage());
            view.showError(e.getMessage());
        } catch (IOException | DataAccessException e) {
            LOG.error("Command '{}' failed", line.strip(), e);
            view.showError(e.getMessage());
        }
    }

    /** Automatic end-of-game detection: a hero car has left the board. */
    private void checkGameOver() {
        if (state.getPhase() == GamePhase.PLAYING) {
            rules.winner(state.getBoard()).ifPresent(this::endGame);
        }
    }

    private void endGame(Player winner) {
        state.setPhase(GamePhase.GAME_ENDED);
        boolean humanWon = winner == Player.HUMAN;
        LOG.info("Game over, winner: {}", winner);
        view.showWinner(state.getPlayerName(), humanWon);
        scores.saveResult(state.getPlayerName(), humanWon);
        scores.saveResult(GameState.COMPUTER_NAME, !humanWon);
        view.showHighScores(scores.findTop(ScoresCommand.TOP));
        view.showMessage("Type 'new' to play again or 'quit' to leave.");
    }

    /** The level from the level file, or the built-in level if that file is missing or wrong. */
    private Board loadStartLevel() {
        try {
            Board level = files.load(startLevel).board();
            rules.requirePlayable(level);
            return level;
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("Cannot use level file {}: {}", startLevel, e.toString());
            view.showMessage("No valid level file (" + startLevel + "), the built-in level is used.");
            return files.defaultBoard();
        }
    }
}
