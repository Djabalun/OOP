package myproject;

import myproject.provider.MatchDataProvider;
import myproject.provider.TheOddsApiProvider;
import myproject.repository.BetRepository;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;
import myproject.repository.sqlite.DatabaseManager;
import myproject.repository.sqlite.SqliteBetRepository;
import myproject.repository.sqlite.SqliteEventRepository;
import myproject.repository.sqlite.SqliteUserRepository;
import myproject.service.BotDataService;
import myproject.service.MatchResultNotifier;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyEmptyBot implements LongPollingSingleThreadUpdateConsumer {

    private TelegramClient telegramClient;
    private final Map<String, BotCommand> commands = new HashMap<>();
    private final DatabaseManager dbManager = new DatabaseManager("bot_database.db");
    private final BotDataService dataService;

    public MyEmptyBot(String botToken) {
        this.telegramClient = new OkHttpTelegramClient(botToken);

        String oddsApiKey = System.getenv("ODDS_API_KEY");
        List<MatchDataProvider> providers = List.of(
                new TheOddsApiProvider(oddsApiKey, "soccer_epl")
        );

        UserRepository userRepo = new SqliteUserRepository(dbManager);
        EventRepository eventRepo = new SqliteEventRepository(dbManager);
        BetRepository betRepo = new SqliteBetRepository(dbManager);

        this.dataService = new BotDataService(userRepo, eventRepo, betRepo, providers);

        MatchResultNotifier notifier = new MatchResultNotifier(userRepo, eventRepo, betRepo, (userId, html) -> {
            SendMessage msg = SendMessage.builder()
                    .chatId(userId)
                    .text(html)
                    .parseMode("HTML")
                    .build();
            try {
                this.telegramClient.execute(msg);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        });
        this.dataService.setNotifier(notifier);

        registerCommand(new logincom(dataService));
        registerCommand(new matchescom(dataService));
        registerCommand(new updatecom(dataService));
        registerCommand(new betcom(dataService));
        registerCommand(new authorscom());
        registerCommand(new aboutcom());
        commands.put("/help", new helpcom(commands));
    }

    private void registerCommand(BotCommand cmd) {
        commands.put(cmd.getCommandName(), cmd);
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText().trim();
            long chatId = update.getMessage().getChatId();

            String[] parts = messageText.split("\\s+");
            String commandName = parts[0].toLowerCase();

            String[] args = new String[parts.length - 1];
            System.arraycopy(parts, 1, args, 0, args.length);

            BotCommand command = commands.get(commandName);

            if (command != null) {
                command.execute(chatId, telegramClient, args);
            } else {
                sendNotification(chatId,
                        "Неизвестная команда. Воспользуйтесь командой '/help', чтобы узнать возможности бота");
            }
        }
    }

    private void sendNotification(long chatId, String text) {
        SendMessage message = SendMessage.builder().chatId(chatId).text(text).build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    public void setTelegramClient(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }
}
