package hu.nye.progtech.rushhour.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * The very simple AI required this semester: pick a random vehicle, and if it can
 * move, pick one of its moves at random; otherwise try another vehicle.
 */
public class ComputerPlayer {

    private final GameRules rules;
    private final Random random;

    /**
     * Creates the AI.
     *
     * @param rules  the game rules
     * @param random source of randomness (a fixed seed makes tests repeatable)
     */
    public ComputerPlayer(GameRules rules, Random random) {
        this.rules = rules;
        this.random = random;
    }

    /** Chooses a move, or empty if no vehicle can move at all. */
    public Optional<Move> chooseMove(Board board) {
        // shuffling = "pick random vehicles until one can move", but it can never loop forever
        List<Vehicle> vehicles = new ArrayList<>(board.vehicles().values());
        Collections.shuffle(vehicles, random);
        return vehicles.stream()
                .map(vehicle -> rules.legalMoves(board, vehicle))
                .filter(moves -> !moves.isEmpty())
                .findFirst()
                .map(moves -> moves.get(random.nextInt(moves.size())));
    }
}
