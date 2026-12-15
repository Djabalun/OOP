package myproject;

import myproject.service.BotDataService;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.math.BigDecimal;

public class betcom implements BotCommand {

    private final BotDataService dataService;

    public betcom(BotDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public String getCommandName() {
        return "/bet";
    }

    @Override
    public String getCommandDescription() {
        return "Сделать ставку: /bet [номер_матча] [1/X/2] [сумма]";
    }

    @Override
    public void execute(long chatId, TelegramClient telegramClient, String[] args) {
        String text;
        if (args == null || args.length < 3) {
            text = "⚠️ Формат: <code>/bet [номер_матча] [1/X/2] [сумма]</code>\nПример: <code>/bet 1 1 200</code>";
        } else {
            try {
                int matchNum = Integer.parseInt(args[0]);
                BigDecimal amount = new BigDecimal(args[2]);
                text = dataService.placeBet(chatId, matchNum, args[1], amount);
            } catch (NumberFormatException e) {
                text = "⚠️ Номер матча и сумма должны быть числами.";
            }
        }

        try {
            telegramClient.execute(SendMessage.builder().chatId(chatId).text(text).parseMode("HTML").build());
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
