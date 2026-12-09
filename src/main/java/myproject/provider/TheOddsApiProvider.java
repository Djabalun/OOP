package myproject.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import myproject.model.enums.OutcomeType;
import myproject.model.event.FootballMatch;
import myproject.model.event.SportEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheOddsApiProvider implements MatchDataProvider {

    private final String apiKey;
    private final String sportKey; // Например: "soccer_epl" (АПЛ) или "soccer_uefa_champs_league"
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TheOddsApiProvider(String apiKey, String sportKey) {
        this.apiKey = apiKey;
        this.sportKey = sportKey;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<SportEvent> fetchUpcomingMatches() {
        List<SportEvent> result = new ArrayList<>();
        if (apiKey == null || apiKey.isBlank()) {
            return result;
        }

        String host = "https://" + "api" + ".the-odds-api.com";
        String path = "/v4/sports/" + sportKey + "/odds/";
        String query = "?regions=eu&markets=h2h&oddsFormat=decimal&apiKey=" + apiKey;
        String url = host + path + query;



        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("Ошибка API (код " + response.statusCode() + "): " + response.body());
                return result;
            }

            JsonNode rootArray = objectMapper.readTree(response.body());
            for (JsonNode matchNode : rootArray) {
                String id = matchNode.get("id").asText();
                String homeTeam = matchNode.get("home_team").asText();
                String awayTeam = matchNode.get("away_team").asText();

                // Переводим время из UTC в локальный часовой пояс
                String commenceTimeStr = matchNode.get("commence_time").asText();
                LocalDateTime startTime = OffsetDateTime.parse(commenceTimeStr)
                        .atZoneSameInstant(ZoneId.systemDefault())
                        .toLocalDateTime();

                Map<OutcomeType, Double> odds = extractOdds(matchNode, homeTeam, awayTeam);
                if (!odds.isEmpty()) {
                    result.add(new FootballMatch(id, homeTeam, awayTeam, startTime, odds));
                }
            }
        } catch (Exception e) {
            System.err.println("Не удалось загрузить матчи из внешнего API: ");
            e.printStackTrace();
        }

        return result;
    }

    private Map<OutcomeType, Double> extractOdds(JsonNode matchNode, String homeTeam, String awayTeam) {
        Map<OutcomeType, Double> odds = new HashMap<>();
        JsonNode bookmakers = matchNode.get("bookmakers");
        if (bookmakers != null && bookmakers.isArray() && !bookmakers.isEmpty()) {
            JsonNode markets = bookmakers.get(0).get("markets");
            if (markets != null && markets.isArray() && !markets.isEmpty()) {
                JsonNode outcomes = markets.get(0).get("outcomes");
                for (JsonNode outcome : outcomes) {
                    String name = outcome.get("name").asText();
                    double price = outcome.get("price").asDouble();

                    if (name.equals(homeTeam)) {
                        odds.put(OutcomeType.TEAM_A_WIN, price);
                    } else if (name.equals(awayTeam)) {
                        odds.put(OutcomeType.TEAM_B_WIN, price);
                    } else if ("Draw".equalsIgnoreCase(name)) {
                        odds.put(OutcomeType.DRAW, price);
                    }
                }
            }
        }
        return odds;
    }
}
