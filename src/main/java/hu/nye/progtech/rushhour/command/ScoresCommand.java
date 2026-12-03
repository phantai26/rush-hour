package hu.nye.progtech.rushhour.command;

import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Shows the high score table from the database.
 */
public class ScoresCommand extends Command {

    /** How many players the table shows. */
    public static final int TOP = 10;

    private final HighScoreRepository scores;
    private final ConsoleView view;

    /** Creates the command. */
    public ScoresCommand(HighScoreRepository scores, ConsoleView view) {
        super("scores", "show the high score table", "scores|top", ANY_PHASE);
        this.scores = scores;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) {
        view.showHighScores(scores.findTop(TOP));
    }
}
