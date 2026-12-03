package hu.nye.progtech.rushhour.ui;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

import hu.nye.progtech.rushhour.command.Command;
import hu.nye.progtech.rushhour.model.GamePhase;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.HighScore;
import hu.nye.progtech.rushhour.model.Move;

/**
 * The View of MVC: every line the player sees is printed here, and every line
 * the player types is read here. No game logic in this class.
 */
public class ConsoleView {

    private final Scanner input;
    private final PrintStream output;
    private final Ansi ansi;
    private final BoardRenderer renderer;

    /** Creates the view on the given input and output (System.in / System.out in the real game). */
    public ConsoleView(Scanner input, PrintStream output, Ansi ansi) {
        this.input = input;
        this.output = output;
        this.ansi = ansi;
        this.renderer = new BoardRenderer(ansi);
    }

    // ---------- reading ----------

    /** Asks the player's name; "Player" if nothing is typed. */
    public String askName() {
        output.print("  Your name: ");
        return readLine().map(String::strip).filter(name -> !name.isEmpty()).orElse("Player");
    }

    /** Prints the prompt and reads one command; empty when the input has ended. */
    public Optional<String> readCommand(GameState state) {
        String prompt = state.getPhase() == GamePhase.PLAYING
                ? "Round " + state.getRound() + " | " + state.getPlayerName() + " > "
                : "Game over | new / load / scores / quit > ";
        output.print(ansi.paint(prompt, Ansi.BOLD, Ansi.CYAN));
        return readLine();
    }

    private Optional<String> readLine() {
        return input.hasNextLine() ? Optional.of(input.nextLine()) : Optional.empty();
    }

    // ---------- game screens ----------

    /** Title screen with the goal of the game. */
    public void showWelcome() {
        output.println(ansi.paint("""
                  +==============================================+
                  |             R U S H    H O U R               |
                  +==============================================+""", Ansi.BOLD, Ansi.YELLOW));
        output.println("  You drive car " + ansi.paint(" A ", Ansi.BOLD, Ansi.WHITE_TEXT, Ansi.GREEN_BACKGROUND)
                + " out on the RIGHT (>), the computer drives car "
                + ansi.paint(" B ", Ansi.BOLD, Ansi.WHITE_TEXT, Ansi.RED_BACKGROUND) + " out on the LEFT (<).");
        output.println("  You may move ANY car, even the computer's. Type 'help' for the commands.");
    }

    /** Draws the board; the cars moved in the last round are in brackets. */
    public void showBoard(GameState state) {
        Set<Character> moved = state.getLastMoves().stream().map(Move::vehicleId).collect(Collectors.toSet());
        output.println();
        output.print(renderer.render(state.getBoard(), moved));
        if (!moved.isEmpty()) {
            output.println(ansi.paint("     [X] = moved in the last round", Ansi.DIM));
        }
    }

    /** One line about a move, e.g. "Anna     : car A -> right 2". */
    public void showMove(String who, Move move) {
        String direction = move.direction().name().toLowerCase(Locale.ROOT);
        output.printf("  %-10s: car %s -> %s %d%n", who, move.vehicleId(), direction, move.distance());
    }

    /** Lists the possible moves of each car, in the same form the player types them. */
    public void showLegalMoves(Map<Character, List<Move>> movesByCar) {
        output.println("  Possible moves:");
        movesByCar.forEach((car, moves) -> {
            if (!moves.isEmpty()) {
                output.println("    " + moves.stream().map(Move::toString).collect(Collectors.joining("   ")));
            }
        });
    }

    /** The available commands with their syntax. */
    public void showHelp(List<Command> commands) {
        output.println("  Commands:");
        commands.forEach(command -> output.printf("    %-22s %s%n", command.getSyntax(), command.getDescription()));
    }

    /** The high score table. */
    public void showHighScores(List<HighScore> scores) {
        output.println("  +----+----------------------+------+");
        output.println("  |  # | Player               | Wins |");
        output.println("  +----+----------------------+------+");
        for (int i = 0; i < scores.size(); i++) {
            output.printf("  | %2d | %-20s | %4d |%n", i + 1, scores.get(i).name(), scores.get(i).wins());
        }
        if (scores.isEmpty()) {
            output.println("  |    | no games played yet  |      |");
        }
        output.println("  +----+----------------------+------+");
    }

    /** Big end-of-game banner. */
    public void showWinner(String playerName, boolean humanWon) {
        String text = humanWon ? "CONGRATULATIONS " + playerName + ", YOU WON!" : "THE COMPUTER WON. Try again!";
        String line = "*".repeat(text.length() + 8);
        String colour = humanWon ? Ansi.GREEN : Ansi.RED;
        output.println();
        output.println(ansi.paint("  " + line, Ansi.BOLD, colour));
        output.println(ansi.paint("  *   " + text + "   *", Ansi.BOLD, colour));
        output.println(ansi.paint("  " + line, Ansi.BOLD, colour));
    }

    public void showMessage(String message) {
        output.println("  " + message);
    }

    public void showError(String message) {
        output.println(ansi.paint("  ! " + message, Ansi.BOLD, Ansi.RED));
    }

    public void showGoodbye() {
        output.println("  Bye! Thanks for playing.");
    }
}
