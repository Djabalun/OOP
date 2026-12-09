package myproject.provider;

import myproject.model.event.SportEvent;
import java.util.List;

public interface MatchDataProvider {
    List<SportEvent> fetchUpcomingMatches();
}
