package hu.nye.progtech.rushhour;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import hu.nye.progtech.rushhour.persistence.DatabaseConfig;
import hu.nye.progtech.rushhour.persistence.GameFileStore;
import hu.nye.progtech.rushhour.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.Ansi;
import hu.nye.progtech.rushhour.ui.ConsoleView;

/**
 * Entry point. It only builds the objects and starts the game; no game logic here.
 * Usage: {@code java -jar rush-hour.jar [levelFile] [--no-color]} (default level file: level.txt).
 */
public final class Main {

    private Main() {
    }

    /** Starts the application. */
    public static void main(String[] args) {
        System.setProperty("slf4j.internal.verbosity", "WARN");
        List<String> arguments = List.of(args);
        boolean colors = !arguments.contains("--no-color") && System.getenv("NO_COLOR") == null;
        Path level = Path.of(arguments.stream()
                .filter(argument -> !argument.startsWith("--"))
                .findFirst()
                .orElse("level.txt"));

        // read the keyboard in the console's own code page, so names like "Vályi" are not garbled
        String consoleEncoding = System.getProperty("stdout.encoding", Charset.defaultCharset().name());
        Charset consoleCharset = Charset.forName(consoleEncoding);

        GameRules rules = new GameRules();
        ConsoleView view = new ConsoleView(new Scanner(System.in, consoleCharset), System.out, new Ansi(colors));
        Game game = new Game(view, rules, new ComputerPlayer(rules, new Random()),
                new GameFileStore(), new JdbcHighScoreRepository(DatabaseConfig.load()), level);
        game.start();
    }
}
