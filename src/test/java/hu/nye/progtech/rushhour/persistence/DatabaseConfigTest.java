package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class DatabaseConfigTest {

    @Test
    void testLoadShouldReadSettingsWhenDefaultFileIsOnTheClasspath() {
        // given: src/main/resources/application.properties

        // when
        DatabaseConfig config = DatabaseConfig.load();

        // then
        assertEquals("jdbc:h2:./rushhour-db", config.url());
        assertEquals("sa", config.user());
        assertEquals("", config.password());
    }

    @Test
    void testLoadShouldThrowExceptionWhenFileIsMissing() {
        // given
        String missing = "/no-such-file.properties";

        // when / then
        assertThrows(IllegalStateException.class, () -> DatabaseConfig.load(missing));
    }

    @Test
    void testLoadShouldThrowExceptionWhenUrlIsMissing() {
        // given: src/test/resources/no-url.properties has a user but no db.url
        String withoutUrl = "/no-url.properties";

        // when / then
        assertThrows(IllegalStateException.class, () -> DatabaseConfig.load(withoutUrl));
    }

    @Test
    void testToStringShouldHideThePasswordWhenConfigIsPrinted() {
        // given
        DatabaseConfig underTest = new DatabaseConfig("jdbc:h2:mem:x", "sa", "secret");

        // when
        String text = underTest.toString();

        // then
        assertFalse(text.contains("secret"));
        assertTrue(text.contains("password=***"));
    }

    @Test
    void testConnectShouldOpenWorkingConnectionWhenSettingsAreValid() throws SQLException {
        // given
        DatabaseConfig underTest = new DatabaseConfig("jdbc:h2:mem:connect", "sa", "");

        // when
        try (Connection connection = underTest.connect()) {

            // then
            assertTrue(connection.isValid(1));
        }
    }
}
