package myproject.model.bet;

import myproject.model.enums.BetStatus;
import myproject.model.enums.OutcomeType;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Bet {
    private final String id;
    private final long userId;
    private final String eventId;
    private final OutcomeType chosenOutcome;
    private final BigDecimal amount;
    private final double fixedOdds;
    private BetStatus status;

    public Bet(String id, long userId, String eventId, OutcomeType chosenOutcome, BigDecimal amount, double fixedOdds) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.chosenOutcome = chosenOutcome;
        this.amount = amount;
        this.fixedOdds = fixedOdds;
        this.status = BetStatus.PENDING;
    }

    public BigDecimal calculatePotentialPayout() {
        return amount.multiply(BigDecimal.valueOf(fixedOdds)).setScale(2, RoundingMode.HALF_UP);
    }

    public String getId() { return id; }
    public long getUserId() { return userId; }
    public String getEventId() { return eventId; }
    public OutcomeType getChosenOutcome() { return chosenOutcome; }
    public BigDecimal getAmount() { return amount; }
    public double getFixedOdds() { return fixedOdds; }
    public BetStatus getStatus() { return status; }
    public void setStatus(BetStatus status) { this.status = status; }
}
