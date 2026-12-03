package hu.nye.progtech.rushhour.command;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Lists every legal move of every car, to help the player.
 */
public class HintCommand extends Command {

    private final GameRules rules;
    private final ConsoleView view;

    /** Creates the command. */
    public HintCommand(GameRules rules, ConsoleView view) {
        super("moves", "list every possible move", "moves|hint", WHILE_PLAYING);
        this.rules = rules;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) {
        Board board = state.getBoard();
        Map<Character, List<Move>> movesByCar = board.vehicles().values().stream()
                .collect(Collectors.toMap(Vehicle::id, car -> rules.legalMoves(board, car),
                        (first, second) -> first, TreeMap::new));
        view.showLegalMoves(movesByCar);
    }
}
