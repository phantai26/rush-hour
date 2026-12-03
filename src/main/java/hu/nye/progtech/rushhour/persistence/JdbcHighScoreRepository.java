package hu.nye.progtech.rushhour.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import hu.nye.progtech.rushhour.model.HighScore;

/**
 * JDBC implementation of the high score table (used with an embedded H2 database).
 */
public class JdbcHighScoreRepository implements HighScoreRepository {

    private static final String CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS player (name VARCHAR(100) PRIMARY KEY, wins INT NOT NULL)";
    private static final String ADD_WINS = "UPDATE player SET wins = wins + ? WHERE name = ?";
    private static final String INSERT = "INSERT INTO player (name, wins) VALUES (?, ?)";
    private static final String SELECT_TOP = "SELECT name, wins FROM player ORDER BY wins DESC, name LIMIT ?";

    private final DatabaseConfig config;

    /**
     * Connects to the database and creates the table if needed.
     *
     * @param config connection settings (from {@code application.properties})
     */
    public JdbcHighScoreRepository(DatabaseConfig config) {
        this.config = config;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        } catch (SQLException e) {
            throw new DataAccessException("Cannot create the player table", e);
        }
    }

    /** Every operation opens its own connection and closes it at the end (try-with-resources). */
    private Connection connect() throws SQLException {
        return config.connect();
    }

    @Override
    public void saveResult(String playerName, boolean won) {
        int wins = won ? 1 : 0;
        try (Connection connection = connect();
             PreparedStatement update = connection.prepareStatement(ADD_WINS)) {
            update.setInt(1, wins);
            update.setString(2, playerName);
            if (update.executeUpdate() == 0) {
                // no such player yet: insert it
                try (PreparedStatement insert = connection.prepareStatement(INSERT)) {
                    insert.setString(1, playerName);
                    insert.setInt(2, wins);
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot save the result of " + playerName, e);
        }
    }

    @Override
    public List<HighScore> findTop(int limit) {
        try (Connection connection = connect();
             PreparedStatement query = connection.prepareStatement(SELECT_TOP)) {
            query.setInt(1, limit);
            List<HighScore> scores = new ArrayList<>();
            try (ResultSet result = query.executeQuery()) {
                while (result.next()) {
                    scores.add(new HighScore(result.getString("name"), result.getInt("wins")));
                }
            }
            return scores;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot read the high scores", e);
        }
    }
}
