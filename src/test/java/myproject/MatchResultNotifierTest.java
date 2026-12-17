package myproject;

import myproject.model.bet.Bet;
import myproject.model.enums.OutcomeType;
import myproject.model.event.FootballMatch;
import myproject.model.user.User;
import myproject.repository.BetRepository;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;
import myproject.repository.sqlite.DatabaseManager;
import myproject.repository.sqlite.SqliteBetRepository;
import myproject.repository.sqlite.SqliteEventRepository;
import myproject.repository.sqlite.SqliteUserRepository;
import myproject.service.MatchResultNotifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MatchResultNotifierTest {

    @TempDir
    Path tempDir;

    private UserRepository userRepo;
    private EventRepository eventRepo;
    private BetRepository betRepo;
    private MatchResultNotifier notifier;
    private Map<Long, String> notifications;
    private FootballMatch match;

    @BeforeEach
    public void setUp() {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("notifier_test.db").toString());
        userRepo = new SqliteUserRepository(db);
        eventRepo = new SqliteEventRepository(db);
        betRepo = new SqliteBetRepository(db);
        notifications = new HashMap<>();

        notifier = new MatchResultNotifier(userRepo, eventRepo, betRepo,
                (userId, text) -> notifications.put(userId, text));

        match = new FootballMatch("m_1", "Real Madrid", "Barcelona", LocalDateTime.now().plusHours(1),
                Map.of(OutcomeType.TEAM_A_WIN, 2.50, OutcomeType.DRAW, 3.00, OutcomeType.TEAM_B_WIN, 2.80));
        eventRepo.save(match);
    }

    @Test
    public void testWinningBetIncreasesUserBalance() {
        userRepo.save(new User(10L, "Winner", new BigDecimal("700.00")));
        betRepo.save(new Bet("b_win", 10L, "m_1", OutcomeType.TEAM_A_WIN, new BigDecimal("300.00"), 2.50));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);

        assertEquals(new BigDecimal("1450.00"), userRepo.findById(10L).get().getBalance());
    }

    @Test
    public void testWinningBetSendsWinNotification() {
        userRepo.save(new User(10L, "Winner", new BigDecimal("700.00")));
        betRepo.save(new Bet("b_win", 10L, "m_1", OutcomeType.TEAM_A_WIN, new BigDecimal("300.00"), 2.50));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);

        assertTrue(notifications.get(10L).contains("Ваша ставка сыграла"));
        assertTrue(notifications.get(10L).contains("+750.00"));
    }

    @Test
    public void testLosingBetKeepsUserBalanceUnchanged() {
        userRepo.save(new User(20L, "Loser", new BigDecimal("800.00")));
        betRepo.save(new Bet("b_lose", 20L, "m_1", OutcomeType.TEAM_B_WIN, new BigDecimal("200.00"), 2.80));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);

        assertEquals(new BigDecimal("800.00"), userRepo.findById(20L).get().getBalance());
    }

    @Test
    public void testLosingBetSendsLossNotification() {
        userRepo.save(new User(20L, "Loser", new BigDecimal("800.00")));
        betRepo.save(new Bet("b_lose", 20L, "m_1", OutcomeType.TEAM_B_WIN, new BigDecimal("200.00"), 2.80));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);

        assertTrue(notifications.get(20L).contains("Ставка не сыграла"));
    }

    @Test
    public void testMatchWithoutBetsSendsNoNotifications() {
        match.finishMatch(1, 1);
        notifier.onMatchFinished(match);

        assertTrue(notifications.isEmpty());
    }

    @Test
    public void testRepeatedCallDoesNotPayTwice() {
        userRepo.save(new User(10L, "Winner", new BigDecimal("700.00")));
        betRepo.save(new Bet("b_win", 10L, "m_1", OutcomeType.TEAM_A_WIN, new BigDecimal("300.00"), 2.50));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);
        notifier.onMatchFinished(match);

        assertEquals(new BigDecimal("1450.00"), userRepo.findById(10L).get().getBalance());
    }

    @Test
    public void testRepeatedCallDoesNotSendDuplicateNotification() {
        userRepo.save(new User(10L, "Winner", new BigDecimal("700.00")));
        betRepo.save(new Bet("b_win", 10L, "m_1", OutcomeType.TEAM_A_WIN, new BigDecimal("300.00"), 2.50));

        match.finishMatch(2, 0);
        notifier.onMatchFinished(match);
        notifications.clear();

        notifier.onMatchFinished(match);

        assertTrue(notifications.isEmpty());
    }
}
