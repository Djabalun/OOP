package myproject;

import myproject.model.enums.OutcomeType;
import myproject.model.event.EsportsMatch;
import myproject.model.event.FootballMatch;
import myproject.model.event.SportEvent;
import myproject.model.user.User;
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
    private BotDataService service;

    @BeforeEach
    public void setUp() {
        dbPath = tempDir.resolve("test_bot.db").toString();
        dbManager = new DatabaseManager(dbPath);
        userRepository = new SqliteUserRepository(dbManager);
        eventRepository = new SqliteEventRepository(dbManager);
        service = new BotDataService(userRepository, eventRepository);
    }

    @Test
    public void testRegistrationNameEquivalenceClasses() {
        service.registerOrRelogin(101L, "Alex");
        assertEquals("Alex", service.getUser(101L).getUsername());

        service.registerOrRelogin(102L, null);
        assertEquals("Player_102", service.getUser(102L).getUsername());

        service.registerOrRelogin(103L, "   ");
        assertEquals("Player_103", service.getUser(103L).getUsername());
    }

    @Test
    public void testMultipleLoginsAndPersistenceAfterRestart() {
        long userId = 555L;

        service.registerOrRelogin(userId, "Novice");
        User user = service.getUser(userId);
        assertNotNull(user);
        assertEquals(new BigDecimal("1000.00"), user.getBalance());

        user.deposit(new BigDecimal("500.00"));
        userRepository.save(user);

        service.registerOrRelogin(userId, "ProPlayer");
        assertEquals("ProPlayer", service.getUser(userId).getUsername());
        assertEquals(new BigDecimal("1500.00"), service.getUser(userId).getBalance());

        // Имитация полного перезапуска бота: создаем новые экземпляры поверх того же файла БД
        DatabaseManager restartedDb = new DatabaseManager(dbPath);
        BotDataService restartedService = new BotDataService(
                new SqliteUserRepository(restartedDb),
                new SqliteEventRepository(restartedDb)
        );

        User loadedAfterRestart = restartedService.getUser(userId);
        assertNotNull(loadedAfterRestart);
        assertEquals("ProPlayer", loadedAfterRestart.getUsername());
        assertEquals(new BigDecimal("1500.00"), loadedAfterRestart.getBalance());
    }

    @Test
    public void testSqlitePolymorphicEventsStorage() {
        List<SportEvent> initialEvents = eventRepository.findAll();
        assertEquals(3, initialEvents.size());

        long footballCount = initialEvents.stream().filter(e -> e instanceof FootballMatch).count();
        long esportsCount = initialEvents.stream().filter(e -> e instanceof EsportsMatch).count();
        assertEquals(1, footballCount);
        assertEquals(2, esportsCount);

        EsportsMatch customMatch = new EsportsMatch(
                "cs_custom", "CS2", "G2", "FaZe", 5,
                LocalDateTime.now().plusHours(10),
                Map.of(OutcomeType.TEAM_A_WIN, 1.90, OutcomeType.TEAM_B_WIN, 1.90)
        );
        eventRepository.save(customMatch);

        SportEvent loaded = eventRepository.findById("cs_custom").orElse(null);
        assertNotNull(loaded);
        assertTrue(loaded instanceof EsportsMatch);
        assertEquals("CS2", ((EsportsMatch) loaded).getDiscipline());
        assertEquals(5, ((EsportsMatch) loaded).getBestOf());
    }

    @Test
    public void testMatchNumberBoundaryValues() {
        assertFalse(service.getMatchDetailsByNumber(1).contains("не найден"));
        assertFalse(service.getMatchDetailsByNumber(3).contains("не найден"));

        assertTrue(service.getMatchDetailsByNumber(0).contains("не найден"));
        assertTrue(service.getMatchDetailsByNumber(4).contains("не найден"));
        assertTrue(service.getMatchDetailsByNumber(-5).contains("не найден"));
    }

    @Test
    public void testDatabaseFailureHandling() {
        assertThrows(RuntimeException.class, () -> {
            new DatabaseManager("/invalid_non_existent_folder/broken.db");
        });
    }

}
