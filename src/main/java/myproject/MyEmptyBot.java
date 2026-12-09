package myproject;

import myproject.provider.TheOddsApiProvider;
import myproject.repository.sqlite.DatabaseManager;
import myproject.service.BotDataService;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import myproject.repository.sqlite.SqliteEventRepository;
import myproject.repository.sqlite.SqliteUserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import myproject.provider.MatchDataProvider;

public class MyEmptyBot implements LongPollingSingleThreadUpdateConsumer {

	private TelegramClient telegramClient;
	private final Map<String, BotCommand> commands = new HashMap<>();
	private final DatabaseManager dbManager = new DatabaseManager("bot_database.db");
	String oddsApiKey = System.getenv("ODDS_API_KEY");
	List<MatchDataProvider> providers = List.of(
	        new TheOddsApiProvider(oddsApiKey, "soccer_epl") // Английская Премьер-лига
	);

	private final BotDataService dataService = new BotDataService(
	        new SqliteUserRepository(dbManager),
	        new SqliteEventRepository(dbManager),
	        providers
	);



	public MyEmptyBot(String botToken) {
		this.telegramClient = new OkHttpTelegramClient(botToken);

		BotCommand loginCommand = new logincom(dataService);
		BotCommand matchesCommand = new matchescom(dataService);
		BotCommand updateCommand = new updatecom(dataService);

		commands.put(loginCommand.getCommandName(), loginCommand);
		commands.put(matchesCommand.getCommandName(), matchesCommand);

		commands.put("/authors", new authorscom());
		commands.put("/about", new aboutcom());
		commands.put("/help", new helpcom(commands));
		commands.put(updateCommand.getCommandName(), updateCommand);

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
			System.out.println("Не удалось отправить сообщение пользователю.");
			e.printStackTrace();
		}
	}

	public void setTelegramClient(TelegramClient telegramClient) {
		this.telegramClient = telegramClient;
	}
}
