package hu.nye.progtech.rushhour.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * One full round: the player's move, then the computer's answer.
 * Example input: {@code A R 2} = slide car A to the right by 2 cells.
 */
public class MoveCommand extends Command {

    private final GameRules rules;
    private final ComputerPlayer computer;
    private final ConsoleView view;

    /** Creates the command. */
    public MoveCommand(GameRules rules, ComputerPlayer computer, ConsoleView view) {
        super("<car> <U|D|L|R> [n]", "slide a car n cells (default 1), e.g. A R 2",
                "([a-z])\\s+(u|d|l|r|up|down|left|right)(?:\\s+(\\d{1,2}))?", WHILE_PLAYING);
        this.rules = rules;
        this.computer = computer;
        this.view = view;
    }

    @Override
    public void apply(GameState state, Matcher input) {
        List<Move> roundMoves = new ArrayList<>();

        // 1. the player's move (an illegal move throws an exception and the player may try again)
        Move playerMove = toMove(input);
        state.setBoard(rules.apply(state.getBoard(), playerMove));
        roundMoves.add(playerMove);
        view.showMove(state.getPlayerName(), playerMove);

        // 2. the computer answers, unless the player has just won
        if (rules.winner(state.getBoard()).isEmpty()) {
            Optional<Move> answer = computer.chooseMove(state.getBoard());
            if (answer.isPresent()) {
                state.setBoard(rules.apply(state.getBoard(), answer.get()));
                roundMoves.add(answer.get());
                view.showMove(GameState.COMPUTER_NAME, answer.get());
            } else {
                view.showMessage("The computer cannot move.");
            }
        }

        // 3. show the result of the round
        state.finishRound(roundMoves);
        view.showBoard(state);
    }

    private static Move toMove(Matcher input) {
        char vehicleId = Character.toUpperCase(input.group(1).charAt(0));
        Direction direction = Direction.fromText(input.group(2));
        int distance = input.group(3) == null ? 1 : Integer.parseInt(input.group(3));
        return new Move(vehicleId, direction, distance);
    }
}
