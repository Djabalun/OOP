package myproject;

import myproject.service.BotDataService;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class updatecom implements BotCommand {

    private final BotDataService dataService;

    public updatecom(BotDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public String getCommandName() {
        return "/update";
    }

    @Override
    public String getCommandDescription() {
        return "Обновить линию матчей и коэффициенты из внешнего API";
    }

    @Override
    public void execute(long chatId, TelegramClient telegramClient, String[] args) {
        int count = dataService.syncMatchesFromProviders();
        String text = count > 0
                ? "🔄 <b>Линия обновлена!</b> Загружено и обновлено матчей: <b>" + count + "</b>.\nВведите <code>/matches</code> для просмотра."
                : "⚠️ Не удалось получить новые матчи от API (используются сохраненные данные из базы).";

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode("HTML")
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
