package myproject;

import myproject.model.enums.OutcomeType;
import myproject.model.event.FootballMatch;
import myproject.model.event.SportEvent;
import myproject.model.user.User;
import myproject.provider.MatchDataProvider;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;
import myproject.repository.sqlite.DatabaseManager;
import myproject.repository.sqlite.SqliteEventRepository;
import myproject.repository.sqlite.SqliteUserRepository;
import myproject.service.BotDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BotDataServiceTest {

    @TempDir
    Path tempDir;

    private String dbPath;
    private DatabaseManager dbManager;
    private UserRepository userRepository;
    private EventRepository eventRepository;

    @BeforeEach
    public void setUp() {
        dbPath = tempDir.resolve("test_bot.db").toString();
        dbManager = new DatabaseManager(dbPath);
        userRepository = new SqliteUserRepository(dbManager);
        eventRepository = new SqliteEventRepository(dbManager);
    }

    @Test
    public void testDynamicMatchesSyncAndUpsert() {
        List<SportEvent> apiResponse = new ArrayList<>();
        apiResponse.add(new FootballMatch(
                "api_match_1", "Arsenal", "Chelsea",
                LocalDateTime.now().plusHours(4),
                Map.of(OutcomeType.TEAM_A_WIN, 2.10, OutcomeType.DRAW, 3.30, OutcomeType.TEAM_B_WIN, 3.50)
        ));

        MatchDataProvider fakeProvider = () -> apiResponse;
        BotDataService service = new BotDataService(userRepository, eventRepository, List.of(fakeProvider));

        assertEquals(1, eventRepository.findAll().size());
        assertEquals(2.10, eventRepository.findById("api_match_1").get().getOdds().get(OutcomeType.TEAM_A_WIN));

        // Имитируем изменение коэффициентов во внешнем API и повторный вызов /update
        apiResponse.clear();
        apiResponse.add(new FootballMatch(
                "api_match_1", "Arsenal", "Chelsea",
                LocalDateTime.now().plusHours(4),
                Map.of(OutcomeType.TEAM_A_WIN, 1.65, OutcomeType.DRAW, 3.80, OutcomeType.TEAM_B_WIN, 4.90)
        ));
        apiResponse.add(new FootballMatch(
                "api_match_2", "Liverpool", "Man City",
                LocalDateTime.now().plusHours(6),
                Map.of(OutcomeType.TEAM_A_WIN, 2.40, OutcomeType.DRAW, 3.40, OutcomeType.TEAM_B_WIN, 2.80)
        ));

        int updated = service.syncMatchesFromProviders();
        assertEquals(2, updated);

        // В базе должно стать ровно 2 матча (первый обновился, а не задублировался)
        assertEquals(2, eventRepository.findAll().size());
        assertEquals(1.65, eventRepository.findById("api_match_1").get().getOdds().get(OutcomeType.TEAM_A_WIN));
    }

    @Test
    public void testFallbackToMockMatchesWhenApiFails() {
        MatchDataProvider emptyProvider = List::of;
        BotDataService service = new BotDataService(userRepository, eventRepository, List.of(emptyProvider));

        assertEquals(3, eventRepository.findAll().size());
    }

    @Test
    public void testMultipleLoginsAndPersistenceAfterRestart() {
        BotDataService service = new BotDataService(userRepository, eventRepository, List.of());
        long userId = 555L;

        service.registerOrRelogin(userId, "Novice");
        User user = service.getUser(userId);
        user.deposit(new BigDecimal("500.00"));
        userRepository.save(user);

        service.registerOrRelogin(userId, "ProPlayer");

        DatabaseManager restartedDb = new DatabaseManager(dbPath);
        BotDataService restartedService = new BotDataService(
                new SqliteUserRepository(restartedDb),
                new SqliteEventRepository(restartedDb),
                List.of()
        );

        User loaded = restartedService.getUser(userId);
        assertNotNull(loaded);
        assertEquals("ProPlayer", loaded.getUsername());
        assertEquals(new BigDecimal("1500.00"), loaded.getBalance());
    }

    @Test
    public void testDatabaseFailureHandling() {
        assertThrows(RuntimeException.class, () -> {
            new DatabaseManager("/invalid_non_existent_folder/broken.db");
        });
    }
}
