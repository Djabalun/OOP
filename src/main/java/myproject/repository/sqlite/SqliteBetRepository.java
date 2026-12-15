package myproject.repository.sqlite;

import myproject.model.bet.Bet;
import myproject.model.enums.BetStatus;
import myproject.model.enums.OutcomeType;
import myproject.repository.BetRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqliteBetRepository implements BetRepository {
    private final DatabaseManager dbManager;

    public SqliteBetRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void save(Bet bet) {
        String sql = """
            INSERT INTO bets (id, user_id, event_id, chosen_outcome, amount, fixed_odds, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET status = excluded.status;
            """;
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, bet.getId());
            pstmt.setLong(2, bet.getUserId());
            pstmt.setString(3, bet.getEventId());
            pstmt.setString(4, bet.getChosenOutcome().name());
            pstmt.setString(5, bet.getAmount().toPlainString());
            pstmt.setDouble(6, bet.getFixedOdds());
            pstmt.setString(7, bet.getStatus().name());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения ставки в SQLite", e);
        }
    }

    @Override
    public List<Bet> findByEventIdAndStatus(String eventId, BetStatus status) {
        String sql = "SELECT * FROM bets WHERE event_id = ? AND status = ?";
        List<Bet> result = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, eventId);
            pstmt.setString(2, status.name());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Bet bet = new Bet(
                        rs.getString("id"),
                        rs.getLong("user_id"),
                        rs.getString("event_id"),
                        OutcomeType.valueOf(rs.getString("chosen_outcome")),
                        new BigDecimal(rs.getString("amount")),
                        rs.getDouble("fixed_odds")
                );
                bet.setStatus(BetStatus.valueOf(rs.getString("status")));
                result.add(bet);
            }
            return result;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска ставок по событию", e);
        }
    }
}
