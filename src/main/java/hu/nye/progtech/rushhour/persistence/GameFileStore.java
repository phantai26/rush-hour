package hu.nye.progtech.rushhour.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.SavedGame;

/**
 * Saves and loads games. The file extension decides the format: {@code .xml} is XML,
 * anything else is text. A text file looks like this ("key=value" lines are optional,
 * so a plain board is also a valid level file):
 * <pre>
 * # Rush Hour game state
 * player=Anna
 * round=3
 * ..C.
 * AAC.
 * ..BB
 * </pre>
 */
public class GameFileStore {

    private static final String DEFAULT_LEVEL = "/levels/default.txt";
    private static final String PLAYER = "player";
    private static final String ROUND = "round";

    /**
     * The built-in level, stored in the resources (so it is inside the jar).
     *
     * @return the default board
     */
    public Board defaultBoard() {
        try (InputStream input = GameFileStore.class.getResourceAsStream(DEFAULT_LEVEL)) {
            if (input == null) {
                throw new IllegalStateException("Missing resource " + DEFAULT_LEVEL);
            }
            return BoardTextFormat.fromLines(new String(input.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Saves the game state.
     *
     * @param file the target file (.xml or text)
     * @param game the state to save
     * @throws IOException if the file cannot be written
     */
    public void save(Path file, SavedGame game) throws IOException {
        if (isXml(file)) {
            XmlGameFormat.write(file, game);
            return;
        }
        List<String> lines = new ArrayList<>();
        lines.add("# Rush Hour game state");
        lines.add(PLAYER + "=" + game.playerName());
        lines.add(ROUND + "=" + game.round());
        lines.addAll(BoardTextFormat.toLines(game.board()));
        Files.write(file, lines);
    }

    /**
     * Loads a game state or a plain level file.
     *
     * @param file the file to read (.xml or text)
     * @return the loaded game; missing values are "" (player) and 1 (round)
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if the content is not valid
     */
    public SavedGame load(Path file) throws IOException {
        if (isXml(file)) {
            return XmlGameFormat.read(file);
        }
        List<String> lines = Files.readAllLines(file);
        Map<String, String> values = lines.stream()
                .filter(line -> line.contains("="))
                .map(line -> line.split("=", 2))
                .collect(Collectors.toMap(pair -> pair[0].strip(), pair -> pair[1].strip(), (first, last) -> last));
        List<String> rows = lines.stream().filter(line -> !line.contains("=")).toList();
        return new SavedGame(values.getOrDefault(PLAYER, ""),
                Integer.parseInt(values.getOrDefault(ROUND, "1")),
                BoardTextFormat.fromLines(rows));
    }

    private static boolean isXml(Path file) {
        return file.toString().toLowerCase(Locale.ROOT).endsWith(".xml");
    }
}
