package myproject;

import myproject.model.bet.Bet;
import myproject.model.enums.BetStatus;
import myproject.model.enums.OutcomeType;
import myproject.repository.BetRepository;
import myproject.repository.sqlite.DatabaseManager;
import myproject.repository.sqlite.SqliteBetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SqliteBetRepositoryTest {

    @TempDir
    Path tempDir;

    private String dbPath;
    private BetRepository betRepo;

    @BeforeEach
    public void setUp() {
        dbPath = tempDir.resolve("repo_test.db").toString();
        betRepo = new SqliteBetRepository(new DatabaseManager(dbPath));
    }

    @Test
    public void testSaveAndFindPendingBet() {
        Bet bet = new Bet("b_1", 100L, "event_1", OutcomeType.TEAM_A_WIN, new BigDecimal("250.00"), 1.85);
        betRepo.save(bet);

        List<Bet> found = betRepo.findByEventIdAndStatus("event_1", BetStatus.PENDING);
        assertEquals(1, found.size());
        assertEquals("b_1", found.get(0).getId());
        assertEquals(new BigDecimal("250.00"), found.get(0).getAmount());
    }

    @Test
    public void testUpdateBetStatusWithoutDuplicates() {
        Bet bet = new Bet("b_2", 100L, "event_1", OutcomeType.DRAW, new BigDecimal("100.00"), 3.20);
        betRepo.save(bet);

        bet.setStatus(BetStatus.WON);
        betRepo.save(bet);

        assertTrue(betRepo.findByEventIdAndStatus("event_1", BetStatus.PENDING).isEmpty());
        assertEquals(1, betRepo.findByEventIdAndStatus("event_1", BetStatus.WON).size());
    }

    @Test
    public void testPersistenceAfterDatabaseRestart() {
        betRepo.save(new Bet("b_persist", 777L, "event_X", OutcomeType.TEAM_A_WIN, new BigDecimal("500.00"), 2.0));

        BetRepository restartedRepo = new SqliteBetRepository(new DatabaseManager(dbPath));
        List<Bet> loaded = restartedRepo.findByEventIdAndStatus("event_X", BetStatus.PENDING);
        assertEquals(1, loaded.size());
        assertEquals(777L, loaded.get(0).getUserId());
    }
}
