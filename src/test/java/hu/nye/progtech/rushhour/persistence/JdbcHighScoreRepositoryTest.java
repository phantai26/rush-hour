package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import hu.nye.progtech.rushhour.model.HighScore;
import org.junit.jupiter.api.Test;

/**
 * Uses a real, in-memory H2 database: no file is created, and every test has its own database.
 */
class JdbcHighScoreRepositoryTest {

    private static DatabaseConfig newDatabase(String name) {
        return new DatabaseConfig("jdbc:h2:mem:" + name + ";DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Test
    void testFindTopShouldOrderPlayersByWinsWhenSeveralResultsAreSaved() {
        // given
        JdbcHighScoreRepository underTest = new JdbcHighScoreRepository(newDatabase("order"));
        underTest.saveResult("Bob", true);
        underTest.saveResult("Anna", true);
        underTest.saveResult("Anna", true);
        underTest.saveResult("Carl", false);
        underTest.saveResult("Bob", false);

        // when
        List<HighScore> all = underTest.findTop(10);
        List<HighScore> best = underTest.findTop(1);

        // then
        assertEquals(List.of(new HighScore("Anna", 2), new HighScore("Bob", 1), new HighScore("Carl", 0)), all);
        assertEquals(List.of(new HighScore("Anna", 2)), best);
    }

    @Test
    void testFindTopShouldReturnEmptyListWhenNoGamesWerePlayed() {
        // given
        JdbcHighScoreRepository underTest = new JdbcHighScoreRepository(newDatabase("empty"));

        // when
        List<HighScore> scores = underTest.findTop(10);

        // then
        assertEquals(List.of(), scores);
    }

    @Test
    void testRepositoryShouldThrowDataAccessExceptionWhenDatabaseIsUnreachable() {
        // given
        DatabaseConfig wrongUrl = new DatabaseConfig("jdbc:unknown:db", "", "");

        // when / then
        assertThrows(DataAccessException.class, () -> new JdbcHighScoreRepository(wrongUrl));
    }
}
