package myproject.repository.sqlite;

import myproject.model.enums.EventStatus;
import myproject.model.enums.OutcomeType;
import myproject.model.event.EsportsMatch;
import myproject.model.event.FootballMatch;
import myproject.model.event.SportEvent;
import myproject.repository.EventRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class SqliteEventRepository implements EventRepository {
    private final DatabaseManager dbManager;

    public SqliteEventRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void save(SportEvent event) {
        String sql = """
            INSERT INTO events (id, event_type, discipline, best_of, team_a, team_b, start_time, status, odds_a, odds_draw, odds_b)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                status = excluded.status,
                odds_a = excluded.odds_a,
                odds_draw = excluded.odds_draw,
                odds_b = excluded.odds_b;
            """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, event.getId());

            if (event instanceof EsportsMatch esports) {
                pstmt.setString(2, "ESPORTS");
                pstmt.setString(3, esports.getDiscipline());
                pstmt.setInt(4, esports.getBestOf());
            } else {
                pstmt.setString(2, "FOOTBALL");
                pstmt.setNull(3, Types.VARCHAR);
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setString(5, event.getTeamA());
            pstmt.setString(6, event.getTeamB());
            pstmt.setString(7, event.getStartTime().toString());
            pstmt.setString(8, event.getStatus().name());

            Map<OutcomeType, Double> odds = event.getOdds();
            pstmt.setDouble(9, odds.getOrDefault(OutcomeType.TEAM_A_WIN, 1.0));
            if (odds.containsKey(OutcomeType.DRAW)) {
                pstmt.setDouble(10, odds.get(OutcomeType.DRAW));
            } else {
                pstmt.setNull(10, Types.REAL);
            }
            pstmt.setDouble(11, odds.getOrDefault(OutcomeType.TEAM_B_WIN, 1.0));

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения матча в SQLite", e);
        }
    }

    @Override
    public Optional<SportEvent> findById(String id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRowToEvent(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска матча по ID", e);
        }
    }

    @Override
    public List<SportEvent> findAll() {
        String sql = "SELECT * FROM events ORDER BY start_time ASC";
        List<SportEvent> list = new ArrayList<>();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToEvent(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка загрузки списка матчей", e);
        }
    }

    private SportEvent mapRowToEvent(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String type = rs.getString("event_type");
        String teamA = rs.getString("team_a");
        String teamB = rs.getString("team_b");
        LocalDateTime startTime = LocalDateTime.parse(rs.getString("start_time"));
        EventStatus status = EventStatus.valueOf(rs.getString("status"));

        Map<OutcomeType, Double> odds = new HashMap<>();
        odds.put(OutcomeType.TEAM_A_WIN, rs.getDouble("odds_a"));
        odds.put(OutcomeType.TEAM_B_WIN, rs.getDouble("odds_b"));
        double drawOdds = rs.getDouble("odds_draw");
        if (!rs.wasNull()) {
            odds.put(OutcomeType.DRAW, drawOdds);
        }

        SportEvent event;
        if ("ESPORTS".equals(type)) {
            String discipline = rs.getString("discipline");
            int bestOf = rs.getInt("best_of");
            event = new EsportsMatch(id, discipline, teamA, teamB, bestOf, startTime, odds);
        } else {
            event = new FootballMatch(id, teamA, teamB, startTime, odds);
        }
        event.setStatus(status);
        return event;
    }
}
