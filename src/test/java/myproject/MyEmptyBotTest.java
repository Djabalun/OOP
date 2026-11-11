package myproject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

import static org.junit.jupiter.api.Assertions.*;

public class MyEmptyBotTest {

    private MyEmptyBot bot;
    private FakeTelegramClient fakeClient;

    @BeforeEach
    public void setUp() {
        fakeClient = new FakeTelegramClient();
        bot = new MyEmptyBot("123456:fake_token");
        bot.setTelegramClient(fakeClient); 
    }

    @Test
    public void testConsume_sp() {
        Update update = createMockUpdate("   /about    ");

        bot.consume(update);

        assertNotNull(fakeClient.getLastSentMessage(), "Бот должен был ответить!");
        String response = fakeClient.getLastSentMessage().getText();
        assertTrue(response.contains("реализует букмекерские услуги"), 
            "Бот должен успешно распознать команду, несмотря на пробелы");
    }

    @Test
   
    public void testConsume_wdc() {
        Update update = createMockUpdate("/ABOUT");

        bot.consume(update);

        assertNotNull(fakeClient.getLastSentMessage(), "Бот должен был ответить!");
        String response = fakeClient.getLastSentMessage().getText();
        assertTrue(response.contains("Этот бот является учебным и реализует букмекерские услуги"), 
            "Бот должен распознать команду в любом регистре");
    }


    @Test
    public void testConsume_wot() {
        Update update = new Update();
        Message message = new Message();
        update.setMessage(message); 

        assertDoesNotThrow(() -> bot.consume(update), "Бот упал с ошибкой при получении пустого сообщения!");
        assertNull(fakeClient.getLastSentMessage(), "Бот не должен ничего отвечать на пустое сообщение");
    }
    
    @Test
    public void testConsume_uncom() {
        Update update = createMockUpdate("/roflo");

        bot.consume(update);

        assertNotNull(fakeClient.getLastSentMessage(), "Бот должен был отправить уведомление!");
        String response = fakeClient.getLastSentMessage().getText();
        
        assertTrue(response.contains("Неизвестная команда"), "Бот должен сообщить об ошибке");
        assertTrue(response.contains("/help"), "Бот должен предложить вызвать справку");
    }


    private Update createMockUpdate(String text) {
        Update update = new Update();
        Message message = new Message();
        message.setText(text);
        message.setChat(org.telegram.telegrambots.meta.api.objects.chat.Chat.builder().id(12345L).type("private").build());
        update.setMessage(message);
        return update;
    }
}