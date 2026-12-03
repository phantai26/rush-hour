package hu.nye.progtech.rushhour.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

import hu.nye.progtech.rushhour.model.GamePhase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CommandTest {

    // only the syntax is tested here, so the move command needs no real dependencies
    private final MoveCommand move = new MoveCommand(null, null, null);
    private final QuitCommand quit = new QuitCommand();

    @Test
    void testMatchShouldExtractArgumentsWhenMoveSyntaxIsValid() {
        // given
        String line = "  a Right 12 ";

        // when
        Matcher input = move.match(line).orElseThrow();

        // then
        assertEquals("a", input.group(1));
        assertEquals("Right", input.group(2));
        assertEquals("12", input.group(3));
        assertNull(move.match("C d").orElseThrow().group(3));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A", "AB R 1", "A X 1", "A R two", "A R 123", "quit"})
    void testMatchShouldReturnEmptyWhenMoveSyntaxIsWrong(String line) {
        // given: a line that is not a move

        // when
        Optional<Matcher> input = move.match(line);

        // then
        assertTrue(input.isEmpty());
    }

    @Test
    void testIsApplicableInShouldReturnFalseWhenPhaseIsNotAllowed() {
        // given: move is allowed only while playing, quit always

        // when / then
        assertTrue(move.isApplicableIn(GamePhase.PLAYING));
        assertFalse(move.isApplicableIn(GamePhase.GAME_ENDED));
        assertTrue(quit.isApplicableIn(GamePhase.GAME_ENDED));
    }

    @Test
    void testFindShouldReturnMatchingCommandWhenLineFitsItsSyntax() {
        // given
        CommandRegistry underTest = new CommandRegistry();
        underTest.register(move);
        underTest.register(quit);

        // when / then
        assertInstanceOf(QuitCommand.class, underTest.find("EXIT").orElseThrow().command());
        assertInstanceOf(MoveCommand.class, underTest.find("b l").orElseThrow().command());
        assertTrue(underTest.find("dance").isEmpty());
    }

    @Test
    void testAvailableInShouldListOnlyAllowedCommandsWhenGameHasEnded() {
        // given
        CommandRegistry underTest = new CommandRegistry();
        underTest.register(move);
        underTest.register(quit);

        // when
        List<Command> available = underTest.availableIn(GamePhase.GAME_ENDED);

        // then
        assertEquals(List.of(quit), available);
    }
}
