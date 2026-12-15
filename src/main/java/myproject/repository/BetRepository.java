package myproject.repository;

import myproject.model.bet.Bet;
import myproject.model.enums.BetStatus;
import java.util.List;

public interface BetRepository {
    void save(Bet bet);
    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);
}
