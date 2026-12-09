package myproject.model.event;

import myproject.model.enums.EventStatus;
import myproject.model.enums.OutcomeType;
import java.time.LocalDateTime;
import java.util.Map;

public class EsportsMatch extends SportEvent {
    private final String discipline;
    private final int bestOf;
    private int mapsWonA;
    private int mapsWonB;

    public EsportsMatch(String id, String discipline, String teamA, String teamB, int bestOf, LocalDateTime startTime, Map<OutcomeType, Double> odds) {
        super(id, teamA, teamB, startTime, odds);
        this.discipline = discipline;
        this.bestOf = bestOf;
    }

    public void finishMatch(int mapsWonA, int mapsWonB) {
        this.mapsWonA = mapsWonA;
        this.mapsWonB = mapsWonB;
        setStatus(EventStatus.FINISHED);
    }

    @Override
    public OutcomeType determineWinner() {
        if (getStatus() != EventStatus.FINISHED) {
            throw new IllegalStateException("Киберспортивный матч еще не завершен");
        }
        if (mapsWonA > mapsWonB) return OutcomeType.TEAM_A_WIN;
        if (mapsWonB > mapsWonA) return OutcomeType.TEAM_B_WIN;
        return OutcomeType.DRAW;
    }

    public String getDiscipline() { return discipline; }
    public int getBestOf() { return bestOf; }
}