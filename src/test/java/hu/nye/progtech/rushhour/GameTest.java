package hu.nye.progtech.rushhour;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.HighScore;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.DataAccessException;
import hu.nye.progtech.rushhour.persistence.GameFileStore;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.service.ComputerPlayer;
import hu.nye.progtech.rushhour.service.GameRules;
import hu.nye.progtech.rushhour.ui.Ansi;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Plays whole games with fake keyboard input. The computer and the database are Mockito mocks.
 */
@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private ComputerPlayer computer;
    @Mock
    private HighScoreRepository scores;

    @TempDir
    private Path tempDir;

    private Path level;
    private final ByteArrayOutputStream console = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() throws IOException {
        // A is one step from its exit (right), B is one step from its exit (left)
        level = Files.write(tempDir.resolve("level.txt"), List.of("..AA", "BB..", "CC.."));
    }

    /** Runs a game with the given lines as keyboard input and returns everything it printed. */
    private String play(Path levelFile, String... inputLines) {
        Scanner input = new Scanner(String.join(System.lineSeparator(), inputLines));
        PrintStream output = new PrintStream(console, true, StandardCharsets.UTF_8);
        ConsoleView view = new ConsoleView(input, output, new Ansi(false));
        new Game(view, new GameRules(), computer, new GameFileStore(), scores, levelFile).start();
        return console.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testStartShouldSaveHumanWinWhenHeroCarExits() {
        // given
        when(scores.findTop(anyInt())).thenReturn(List.of(new HighScore("Anna", 1)));

        // when
        String printed = play(level, "Anna", "A R 1", "quit");

        // then
        assertTrue(printed.contains("CONGRATULATIONS Anna, YOU WON!"));
        assertTrue(printed.contains("|  1 | Anna                 |    1 |"));
        verify(scores).saveResult("Anna", true);
        verify(scores).saveResult(GameState.COMPUTER_NAME, false);
    }

    @Test
    void testStartShouldSaveComputerWinAndAllowNewGameWhenComputerExits() {
        // given: the player moves C, then the computer drives B out
        when(computer.chooseMove(any())).thenReturn(Optional.of(new Move('B', Direction.LEFT, 1)));

        // when: after the game is over, "moves" is not allowed, but "new" is
        String printed = play(level, "Anna", "C R 1", "moves", "new", "quit");

        // then
        assertTrue(printed.contains("Computer  : car B -> left 1"));
        assertTrue(printed.contains("THE COMPUTER WON."));
        assertTrue(printed.contains("no games played yet"));
        assertTrue(printed.contains("cannot be used now: the game is over"));
        assertTrue(printed.contains("New game started."));
        verify(scores).saveResult("Anna", false);
        verify(scores).saveResult(GameState.COMPUTER_NAME, true);
    }

    @Test
    void testStartShouldShowRoundAndHighlightWhenComputerCannotMove() {
        // given
        when(computer.chooseMove(any())).thenReturn(Optional.empty());

        // when
        String printed = play(level, "Anna", "C R 1", "quit");

        // then
        assertTrue(printed.contains("Anna      : car C -> right 1"));
        assertTrue(printed.contains("The computer cannot move."));
        assertTrue(printed.contains(" . [C][C]"));
        assertTrue(printed.contains("Round 2 | Anna > "));
    }

    @Test
    void testStartShouldShowErrorsAndKeepTurnWhenInputIsInvalid() {
        // given: the level of setUp(), the database mock

        // when: three bad lines, then the winning move
        String printed = play(level, "Anna", "fly away", "C U 1", "A R 0", "A R 1", "q");

        // then
        assertTrue(printed.contains("! Unknown command: 'fly away'"));
        assertTrue(printed.contains("! Car C is horizontal: use L or R"));
        assertTrue(printed.contains("! Distance must be at least 1"));
        verify(scores).saveResult("Anna", true);
    }

    @Test
    void testStartShouldShowHelpAndHintsWithoutSavingWhenPlayerQuitsEarly() {
        // given: an empty name, so the default "Player" is used

        // when
        String printed = play(level, "", "help", "moves", "quit");

        // then
        assertTrue(printed.contains("Round 1 | Player > "));
        assertTrue(printed.contains("Commands:"));
        assertTrue(printed.contains("<car> <U|D|L|R> [n]"));
        assertTrue(printed.contains("Possible moves:"));
        assertTrue(printed.contains("C R 1   C R 2"));
        assertTrue(printed.contains("Bye!"));
        verify(scores, never()).saveResult(anyString(), anyBoolean());
    }

    @Test
    void testStartShouldStopWhenInputEnds() {
        // given: no input at all

        // when
        String printed = play(level);

        // then
        assertTrue(printed.contains("Bye!"));
    }

    @Test
    void testStartShouldUseBuiltInLevelWhenLevelFileIsMissing() {
        // given
        Path missing = tempDir.resolve("missing.txt");

        // when
        String printed = play(missing, "Anna", "quit");

        // then
        assertTrue(printed.contains("the built-in level is used"));
        assertTrue(printed.contains(" a  b  c  d  e  f  g  h  i  j  k  l "));
    }

    @Test
    void testStartShouldRestoreSavedRoundWhenSavedGameIsLoaded() {
        // given: the database fails once, the computer never moves
        Path saved = tempDir.resolve("saved.xml");
        when(scores.findTop(anyInt()))
                .thenThrow(new DataAccessException("db down", null))
                .thenReturn(List.of());
        when(computer.chooseMove(any())).thenReturn(Optional.empty());

        // when: play a round, save, start a new game (round 1), load the save,
        //       show scores (database fails), load a missing file, win
        String printed = play(level, "Anna", "C R 1", "save " + saved, "new", "load " + saved, "scores",
                "load " + tempDir.resolve("nope.txt"), "A R 1", "quit");

        // then: after loading, the game continues in round 2
        assertTrue(printed.contains("Game saved to"));
        assertTrue(printed.contains("Game loaded from"));
        assertTrue(printed.contains("Round 2 | Anna >   ! db down"));
        assertTrue(Files.exists(saved));
        verify(scores).saveResult("Anna", true);
    }

    @Test
    void testStartShouldUsePlayerNameFromFileWhenXmlSaveIsLoaded() throws IOException {
        // given: an XML save of player "Bea"
        Path saved = tempDir.resolve("bea.xml");
        Files.writeString(saved, "<game player=\"Bea\"><row>..AA</row><row>BB..</row></game>");

        // when
        play(level, "Anna", "load " + saved, "A R 1", "quit");

        // then
        verify(scores).saveResult("Bea", true);
    }

    @Test
    void testStartShouldRunCommandsFromFileWhenRunCommandIsUsed() throws IOException {
        // given: a command file with a comment, a nested "run", a move, the winning move and one more line
        when(computer.chooseMove(any())).thenReturn(Optional.empty());
        Path script = Files.write(tempDir.resolve("moves.txt"),
                List.of("# my moves", "run other.txt", "C R 1", "A R 1", "C L 1"));

        // when
        String printed = play(level, "Anna", "run " + script, "run " + tempDir.resolve("none.txt"), "quit");

        // then: 3 commands are run, the nested run is refused, the line after the win is skipped
        assertTrue(printed.contains("Running 4 command(s) from"));
        assertTrue(printed.contains("! 'run' cannot be used inside a command file"));
        assertTrue(printed.contains("> C R 1"));
        assertTrue(printed.contains("the rest of the file is skipped"));
        assertTrue(printed.contains("! " + tempDir.resolve("none.txt")));
        verify(scores).saveResult("Anna", true);
    }
}
