package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.SavedGame;
import hu.nye.progtech.rushhour.service.GameRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameFileStoreTest {

    private final GameFileStore underTest = new GameFileStore();

    @TempDir
    private Path tempDir;

    @Test
    void testDefaultBoardShouldReturnPlayableBoardWhenResourceIsRead() {
        // given: src/main/resources/levels/default.txt

        // when
        Board board = underTest.defaultBoard();

        // then
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
        new GameRules().requirePlayable(board);
    }

    @Test
    void testSaveAndLoadShouldKeepWholeGameStateWhenFileIsText() throws IOException {
        // given
        Path file = tempDir.resolve("game.txt");
        SavedGame game = new SavedGame("Anna", 3, underTest.defaultBoard());

        // when
        underTest.save(file, game);

        // then: the file is readable by humans and holds player, round and board
        List<String> lines = Files.readAllLines(file);
        assertEquals("player=Anna", lines.get(1));
        assertEquals("round=3", lines.get(2));
        assertEquals(game, underTest.load(file));
    }

    @Test
    void testSaveAndLoadShouldKeepWholeGameStateWhenFileIsXml() throws IOException {
        // given
        Path file = tempDir.resolve("game.XML");
        SavedGame game = new SavedGame("Anna", 5, underTest.defaultBoard());

        // when
        underTest.save(file, game);

        // then
        assertTrue(Files.readString(file).contains("round=\"5\""));
        assertEquals(game, underTest.load(file));
    }

    @Test
    void testLoadShouldUseDefaultsWhenFileContainsOnlyABoard() throws IOException {
        // given: a plain level file (as level.txt) and an XML file without player and round
        Path text = Files.write(tempDir.resolve("level.txt"), List.of("# my level", "AA..", "..BB"));
        Path xml = Files.writeString(tempDir.resolve("level.xml"), "<game><row>AA..</row><row>..BB</row></game>");

        // when
        SavedGame fromText = underTest.load(text);
        SavedGame fromXml = underTest.load(xml);

        // then
        assertEquals("", fromText.playerName());
        assertEquals(1, fromText.round());
        assertEquals(fromText, fromXml);
    }

    @Test
    void testLoadShouldThrowExceptionWhenFileIsMissingOrBroken() throws IOException {
        // given: a missing file, a broken XML and an XML with a forbidden DOCTYPE (XXE attack)
        Path brokenXml = Files.writeString(tempDir.resolve("broken.xml"), "<game><row>AA..");
        Path doctypeXml = Files.writeString(tempDir.resolve("doctype.xml"),
                "<!DOCTYPE game [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><game><row>&x;</row></game>");

        // when / then
        assertThrows(IOException.class, () -> underTest.load(tempDir.resolve("missing.txt")));
        assertThrows(IOException.class, () -> underTest.load(brokenXml));
        assertThrows(IOException.class, () -> underTest.load(doctypeXml));
    }

    @Test
    void testLoadShouldThrowExceptionWhenContentIsInvalid() throws IOException {
        // given: a one-cell car, a round that is not a number
        Path badBoard = Files.write(tempDir.resolve("bad.txt"), List.of("A..."));
        Path badRound = Files.write(tempDir.resolve("round.txt"), List.of("round=two", "AA..", "..BB"));

        // when / then
        assertThrows(IllegalArgumentException.class, () -> underTest.load(badBoard));
        assertThrows(IllegalArgumentException.class, () -> underTest.load(badRound));
        assertThrows(IllegalArgumentException.class, () -> new SavedGame("Anna", 0, underTest.defaultBoard()));
    }
}
