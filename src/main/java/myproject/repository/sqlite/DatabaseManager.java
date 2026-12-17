package myproject.repository.sqlite;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private final String url;

    public DatabaseManager(String dbFileName) {
        this.url = "jdbc:sqlite:" + dbFileName;
        initTables();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void initTables() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                telegram_id INTEGER PRIMARY KEY,
                username TEXT NOT NULL,
                balance TEXT NOT NULL
            );
            """;

        String createEventsTable = """
            CREATE TABLE IF NOT EXISTS events (
                id TEXT PRIMARY KEY,
                event_type TEXT NOT NULL,
                discipline TEXT,
                best_of INTEGER,
                team_a TEXT NOT NULL,
                team_b TEXT NOT NULL,
                start_time TEXT NOT NULL,
                status TEXT NOT NULL,
                odds_a REAL NOT NULL,
                odds_draw REAL,
                odds_b REAL NOT NULL
            );
            """;

        String createBetsTable = """
            CREATE TABLE IF NOT EXISTS bets (
                id TEXT PRIMARY KEY,
                user_id INTEGER NOT NULL,
                event_id TEXT NOT NULL,
                chosen_outcome TEXT NOT NULL,
                amount TEXT NOT NULL,
                fixed_odds REAL NOT NULL,
                status TEXT NOT NULL
            );
            """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createEventsTable);
            stmt.execute(createBetsTable);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации таблиц SQLite", e);
        }
    }
}
