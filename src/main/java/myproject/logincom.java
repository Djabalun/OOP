package myproject;

import myproject.service.BotDataService;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class logincom implements BotCommand {

    private final BotDataService dataService;

    public logincom(BotDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public String getCommandName() {
        return "/login";
    }

    @Override
    public String getCommandDescription() {
        return "Регистрация в системе или обновление профиля (можно указать ник: (/login <ник>))";
    }

    @Override
    public void execute(long chatId, TelegramClient telegramClient, String[] args) {
        String username = (args != null && args.length > 0) ? args[0] : null;

        String responseText = dataService.registerOrRelogin(chatId, username);

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(responseText)
                .parseMode("HTML")
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            System.out.println("Ошибка при выполнении команды /login");
            e.printStackTrace();
        }
    }
}
