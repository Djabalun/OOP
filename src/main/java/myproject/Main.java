package myproject;
import java.net.InetSocketAddress;
import java.net.Proxy;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;

public class Main {
	public static void main(String[] args) {
		String botToken = System.getenv("BOT_TOKEN");
		
		 Proxy proxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("127.0.0.1", 10808));

	        OkHttpClient okHttpClient = new OkHttpClient.Builder()
	                .proxy(proxy)
	                .build();

		try (TelegramBotsLongPollingApplication botsApplication = new TelegramBotsLongPollingApplication()) {

			botsApplication.registerBot(botToken, new MyEmptyBot(botToken));

			System.out.println("Бот успешно запущен...");

			Thread.currentThread().join();

		} catch (Exception e) {
			System.out.println("Ошибка при запуске бота.");
			e.printStackTrace();
		}
	}
}
