package myproject.model.event;

import myproject.model.enums.EventStatus;
import myproject.model.enums.OutcomeType;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public abstract class SportEvent {
    private final String id;
    private final String teamA;
    private final String teamB;
    private final LocalDateTime startTime;
    private EventStatus status;
    private final Map<OutcomeType, Double> odds;

    protected SportEvent(String id, String teamA, String teamB, LocalDateTime startTime, Map<OutcomeType, Double> odds) {
        this.id = id;
        this.teamA = teamA;
        this.teamB = teamB;
        this.startTime = startTime;
        this.status = EventStatus.UPCOMING;
        this.odds = odds != null ? new HashMap<>(odds) : new HashMap<>();
    }

    public abstract OutcomeType determineWinner();

    public String getId() { return id; }
    public String getTeamA() { return teamA; }
    public String getTeamB() { return teamB; }
    public LocalDateTime getStartTime() { return startTime; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
    public Map<OutcomeType, Double> getOdds() { return new HashMap<>(odds); }
}