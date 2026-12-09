package myproject.provider;

import com.sun.net.httpserver.HttpServer;
import myproject.model.enums.OutcomeType;
import myproject.model.event.SportEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TheOddsApiProviderTest {

    private HttpServer mockServer;
    private String baseUrl;

    @BeforeEach
    public void startServer() throws IOException {
        mockServer = HttpServer.create(new InetSocketAddress(0), 0);
        int port = mockServer.getAddress().getPort();
        baseUrl = "http://localhost:" + port;
    }

    @AfterEach
    public void stopServer() {
        if (mockServer != null) {
            mockServer.stop(0);
        }
    }

    private void stubResponse(int statusCode, String body) {
        mockServer.createContext("/v4/sports/soccer_epl/odds/", exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(statusCode, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        mockServer.start();
    }

    @Test
    public void testValidJsonAndEmptyBookmakersFiltering() {
        // Уязвимое место: первый матч с пустым списком букмекеров (как в реальном ответе API), второй — валидный
        String json = """
            [
              {
                "id": "empty_match",
                "commence_time": "2026-12-15T18:00:00Z",
                "home_team": "Team Empty",
                "away_team": "Team Zero",
                "bookmakers": []
              },
              {
                "id": "valid_match_1",
                "commence_time": "2026-12-15T20:00:00Z",
                "home_team": "Arsenal",
                "away_team": "Chelsea",
                "bookmakers": [
                  {
                    "key": "unibet",
                    "markets": [
                      {
                        "key": "h2h",
                        "outcomes": [
                          {"name": "Arsenal", "price": 1.95},
                          {"name": "Chelsea", "price": 3.80},
                          {"name": "Draw", "price": 3.50}
                        ]
                      }
                    ]
                  }
                ]
              }
            ]
            """;
        stubResponse(200, json);

        TheOddsApiProvider provider = new TheOddsApiProvider("test_key", "soccer_epl", baseUrl);
        List<SportEvent> matches = provider.fetchUpcomingMatches();

        assertEquals(1, matches.size());
        SportEvent match = matches.get(0);
        assertEquals("valid_match_1", match.getId());
        assertEquals("Arsenal", match.getTeamA());
        assertEquals(1.95, match.getOdds().get(OutcomeType.TEAM_A_WIN));
        assertEquals(3.50, match.getOdds().get(OutcomeType.DRAW));
    }

    @Test
    public void testApiRateLimitOrServerErrorDoesNotCrash() {
        // Уязвимое место: API вернул 429 (закончились кредиты) или 500
        stubResponse(429, "{\"message\": \"Quota exceeded\"}");

        TheOddsApiProvider provider = new TheOddsApiProvider("test_key", "soccer_epl", baseUrl);
        List<SportEvent> matches = assertDoesNotThrow(provider::fetchUpcomingMatches);
        assertTrue(matches.isEmpty());
    }

    @Test
    public void testMalformedJsonHandling() {
        // Уязвимое место: сервер вернул битый JSON или HTML
        stubResponse(200, "<html>Broken Gateway</html>");

        TheOddsApiProvider provider = new TheOddsApiProvider("test_key", "soccer_epl", baseUrl);
        List<SportEvent> matches = assertDoesNotThrow(provider::fetchUpcomingMatches);
        assertTrue(matches.isEmpty());
    }

    @Test
    public void testMissingApiKey() {
        TheOddsApiProvider provider = new TheOddsApiProvider("", "soccer_epl", baseUrl);
        assertTrue(provider.fetchUpcomingMatches().isEmpty());
    }
}
