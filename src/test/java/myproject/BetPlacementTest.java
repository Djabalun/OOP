package myproject;

import myproject.model.enums.OutcomeType;
import myproject.model.event.EsportsMatch;
import myproject.model.event.FootballMatch;
import myproject.repository.BetRepository;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;
import myproject.repository.sqlite.DatabaseManager;
import myproject.repository.sqlite.SqliteBetRepository;
import myproject.repository.sqlite.SqliteEventRepository;
import myproject.repository.sqlite.SqliteUserRepository;
import myproject.service.BotDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BetPlacementTest {

    @TempDir
    Path tempDir;

    private EventRepository eventRepo;
    private BotDataService service;

    @BeforeEach
    public void setUp() {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("placement_test.db").toString());
        UserRepository userRepo = new SqliteUserRepository(db);
        eventRepo = new SqliteEventRepository(db);
        BetRepository betRepo = new SqliteBetRepository(db);

        eventRepo.save(new FootballMatch("fb_1", "Arsenal", "Liverpool", LocalDateTime.now().plusHours(2),
                Map.of(OutcomeType.TEAM_A_WIN, 2.00, OutcomeType.DRAW, 3.50, OutcomeType.TEAM_B_WIN, 3.60)));
        eventRepo.save(new EsportsMatch("cs_1", "CS2", "Spirit", "NAVI", 3, LocalDateTime.now().plusHours(4),
                Map.of(OutcomeType.TEAM_A_WIN, 1.85, OutcomeType.TEAM_B_WIN, 1.95)));

        service = new BotDataService(userRepo, eventRepo, betRepo, List.of());
    }

    @Test
    public void testValidBetDeductsBalanceAndAddsMark() {
        service.registerOrRelogin(10L, "Player");
        assertFalse(service.getMatchesListText().contains("📌"));

        String reply = service.placeBet(10L, 1, "1", new BigDecimal("300.00"));

        assertTrue(reply.contains("Ставка принята"));
        assertEquals(new BigDecimal("700.00"), service.getUser(10L).getBalance());
        assertTrue(service.getMatchesListText().contains("📌 [Есть ставка]"));
    }

    @Test
    public void testRejectUnregisteredUser() {
        String reply = service.placeBet(999L, 1, "1", new BigDecimal("100.00"));
        assertTrue(reply.contains("зарегистрируйтесь"));
    }

    @Test
    public void testRejectInsufficientFundsAndNegativeAmount() {
        service.registerOrRelogin(10L, "Player");

        assertTrue(service.placeBet(10L, 1, "1", new BigDecimal("1500.00")).contains("Недостаточно средств"));
        assertTrue(service.placeBet(10L, 1, "1", new BigDecimal("-50.00")).contains("больше нуля"));
        assertEquals(new BigDecimal("1000.00"), service.getUser(10L).getBalance());
    }

    @Test
    public void testRejectInvalidOutcomeForEsports() {
        service.registerOrRelogin(10L, "Player");
        String reply = service.placeBet(10L, 2, "X", new BigDecimal("100.00"));
        assertTrue(reply.contains("Некорректный исход"));
    }

    @Test
    public void testRejectBetOnFinishedMatch() {
        service.registerOrRelogin(10L, "Player");
        FootballMatch match = (FootballMatch) eventRepo.findById("fb_1").get();
        match.finishMatch(1, 0);
        eventRepo.save(match);

        String reply = service.placeBet(10L, 1, "1", new BigDecimal("100.00"));
        assertTrue(reply.contains("больше не принимаются"));
    }
}
