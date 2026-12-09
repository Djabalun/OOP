package myproject.model.event;

import myproject.model.enums.EventStatus;
import myproject.model.enums.OutcomeType;
import java.time.LocalDateTime;
import java.util.Map;

public class FootballMatch extends SportEvent {
    private int scoreA;
    private int scoreB;

    public FootballMatch(String id, String teamA, String teamB, LocalDateTime startTime, Map<OutcomeType, Double> odds) {
        super(id, teamA, teamB, startTime, odds);
    }

    public void finishMatch(int scoreA, int scoreB) {
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        setStatus(EventStatus.FINISHED);
    }

    @Override
    public OutcomeType determineWinner() {
        if (getStatus() != EventStatus.FINISHED) {
            throw new IllegalStateException("Матч еще не завершен");
        }
        if (scoreA > scoreB) return OutcomeType.TEAM_A_WIN;
        if (scoreB > scoreA) return OutcomeType.TEAM_B_WIN;
        return OutcomeType.DRAW;
    }

    public int getScoreA() { return scoreA; }
    public int getScoreB() { return scoreB; }
}