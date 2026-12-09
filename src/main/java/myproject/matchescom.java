package myproject;

import myproject.service.BotDataService;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class matchescom implements BotCommand {

    private final BotDataService dataService;

    public matchescom(BotDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public String getCommandName() {
        return "/matches";
    }

    @Override
    public String getCommandDescription() {
        return "Просмотр списка матчей (/matches), а также доп. инфа (/matches <номер>)";
    }

    @Override
    public void execute(long chatId, TelegramClient telegramClient, String[] args) {
        String responseText;

        if (args == null || args.length == 0) {
            responseText = dataService.getMatchesListText();
        } else {
            try {
                int matchNumber = Integer.parseInt(args[0]);
                responseText = dataService.getMatchDetailsByNumber(matchNumber);
            } catch (NumberFormatException e) {
                responseText = "⚠️ Пожалуйста, укажите корректный номер матча цифрой. Например: <code>/matches 1</code>";
            }
        }

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(responseText)
                .parseMode("HTML")
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            System.out.println("Ошибка при выполнении команды /matches");
            e.printStackTrace();
        }
    }
}
