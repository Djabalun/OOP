package myproject.provider;

import myproject.model.event.SportEvent;
import java.util.List;

public interface MatchDataProvider {
    List<SportEvent> fetchUpcomingMatches();
    default List<SportEvent> fetchFinishedMatches() {
        return List.of();
    }
}
