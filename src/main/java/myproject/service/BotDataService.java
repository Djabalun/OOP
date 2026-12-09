package myproject.service;

import myproject.model.enums.OutcomeType;
import myproject.model.event.EsportsMatch;
import myproject.model.event.FootballMatch;
import myproject.model.event.SportEvent;
import myproject.model.user.User;
import myproject.provider.MatchDataProvider;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BotDataService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM в HH:mm");
    private final List<MatchDataProvider> providers;

    public BotDataService(UserRepository userRepository, EventRepository eventRepository, List<MatchDataProvider> providers) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.providers = providers != null ? providers : List.of();
        
        // Пытаемся загрузить реальные матчи при старте; если API недоступно — заполняем тестовыми
        int loaded = syncMatchesFromProviders();
        if (loaded == 0 && eventRepository.findAll().isEmpty()) {
            seedInitialMatchesIfEmpty();
        }
    }
    
    public int syncMatchesFromProviders() {
        int updatedCount = 0;
        for (MatchDataProvider provider : providers) {
            List<SportEvent> freshMatches = provider.fetchUpcomingMatches();
            for (SportEvent match : freshMatches) {
                eventRepository.save(match); // В SQLite выполнит INSERT для новых и UPDATE для существующих!
                updatedCount++;
            }
        }
        return updatedCount;
    }

    private void seedInitialMatchesIfEmpty() {
        if (eventRepository.findAll().isEmpty()) {
            eventRepository.save(new FootballMatch(
                "fb_1", "Real Madrid", "Barcelona",
                LocalDateTime.now().plusHours(3),
                Map.of(OutcomeType.TEAM_A_WIN, 2.15, OutcomeType.DRAW, 3.40, OutcomeType.TEAM_B_WIN, 2.95)
            ));
            eventRepository.save(new EsportsMatch(
                "cs_1", "CS2", "Team Spirit", "NAVI", 3,
                LocalDateTime.now().plusHours(5),
                Map.of(OutcomeType.TEAM_A_WIN, 1.85, OutcomeType.TEAM_B_WIN, 1.95)
            ));
            eventRepository.save(new EsportsMatch(
                "dota_1", "Dota 2", "Team Liquid", "Team Spirit", 3,
                LocalDateTime.now().plusDays(1),
                Map.of(OutcomeType.TEAM_A_WIN, 2.10, OutcomeType.TEAM_B_WIN, 1.72)
            ));
        }
    }

    public String registerOrRelogin(long telegramId, String username) {
        String safeName = (username != null && !username.isBlank()) ? username : "Player_" + telegramId;
        Optional<User> existingOpt = userRepository.findById(telegramId);

        if (existingOpt.isPresent()) {
            User existingUser = existingOpt.get();
            existingUser.setUsername(safeName);
            userRepository.save(existingUser);
            return "🔄 <b>Вы успешно перелогинились!</b>\n\n" +
                   "🆔 ID: <code>" + existingUser.getTelegramId() + "</code>\n" +
                   "👤 Ник: <b>" + existingUser.getUsername() + "</b>\n" +
                   "💰 Баланс: <b>" + existingUser.getBalance() + " монет</b>";
        } else {
            User newUser = new User(telegramId, safeName, new BigDecimal("1000.00"));
            userRepository.save(newUser);
            return "✅ <b>Регистрация завершена!</b>\n\n" +
                   "🆔 ID: <code>" + newUser.getTelegramId() + "</code>\n" +
                   "👤 Ник: <b>" + newUser.getUsername() + "</b>\n" +
                   "🎁 Стартовый баланс: <b>" + newUser.getBalance() + " монет</b>";
        }
    }

    public String getMatchesListText() {
        List<SportEvent> events = eventRepository.findAll();
        StringBuilder sb = new StringBuilder("🏆 <b>Актуальные матчи:</b>\n\n");
        for (int i = 0; i < events.size(); i++) {
            SportEvent e = events.get(i);
            String icon = (e instanceof EsportsMatch) ? "🎮" : "⚽";
            sb.append("<b>").append(i + 1).append(".</b> ")
              .append(icon).append(" ").append(e.getTeamA()).append(" — ").append(e.getTeamB()).append("\n");
        }
        sb.append("\n💡 <i>Чтобы увидеть коэффициенты, введите команду с номером, например:</i> <code>/matches 1</code>");
        return sb.toString();
    }

    public String getMatchDetailsByNumber(int number) {
        List<SportEvent> events = eventRepository.findAll();
        int index = number - 1;
        if (index < 0 || index >= events.size()) {
            return "⚠️ Матч с номером <b>" + number + "</b> не найден. Введите <code>/matches</code>, чтобы увидеть список.";
        }
        return formatMatchCard(events.get(index));
    }

    private String formatMatchCard(SportEvent event) {
        String header = (event instanceof EsportsMatch esports)
                ? "🎮 <b>Киберспорт | " + esports.getDiscipline() + " (Bo" + esports.getBestOf() + ")</b>"
                : "⚽ <b>Спорт | Футбол</b>";

        Map<OutcomeType, Double> odds = event.getOdds();
        StringBuilder sb = new StringBuilder();
        sb.append(header).append("\n\n");
        sb.append("🆚 <b>").append(event.getTeamA()).append(" — ").append(event.getTeamB()).append("</b>\n");
        sb.append("🕒 Начало: <code>").append(event.getStartTime().format(FORMATTER)).append("</code>\n\n");
        sb.append("📊 <b>Коэффициенты:</b>\n");
        sb.append("• П1 (").append(event.getTeamA()).append("): <b>").append(odds.get(OutcomeType.TEAM_A_WIN)).append("</b>\n");
        if (odds.containsKey(OutcomeType.DRAW)) {
            sb.append("• Ничья (X): <b>").append(odds.get(OutcomeType.DRAW)).append("</b>\n");
        }
        sb.append("• П2 (").append(event.getTeamB()).append("): <b>").append(odds.get(OutcomeType.TEAM_B_WIN)).append("</b>");
        return sb.toString();
    }

    public User getUser(long telegramId) {
        return userRepository.findById(telegramId).orElse(null);
    }
}