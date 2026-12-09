package myproject.repository.sqlite;

import myproject.model.user.User;
import myproject.repository.UserRepository;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class SqliteUserRepository implements UserRepository {
    private final DatabaseManager dbManager;

    public SqliteUserRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void save(User user) {
        String sql = """
            INSERT INTO users (telegram_id, username, balance)
            VALUES (?, ?, ?)
            ON CONFLICT(telegram_id) DO UPDATE SET
                username = excluded.username,
                balance = excluded.balance;
            """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, user.getTelegramId());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getBalance().toPlainString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения пользователя в SQLite", e);
        }
    }

    @Override
    public Optional<User> findById(long telegramId) {
        String sql = "SELECT telegram_id, username, balance FROM users WHERE telegram_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, telegramId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                long id = rs.getLong("telegram_id");
                String username = rs.getString("username");
                BigDecimal balance = new BigDecimal(rs.getString("balance"));
                return Optional.of(new User(id, username, balance));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска пользователя в SQLite", e);
        }
    }
}