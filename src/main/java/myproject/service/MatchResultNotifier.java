package myproject.service;

import myproject.model.bet.Bet;
import myproject.model.enums.BetStatus;
import myproject.model.enums.OutcomeType;
import myproject.model.event.SportEvent;
import myproject.repository.BetRepository;
import myproject.repository.EventRepository;
import myproject.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiConsumer;

public class MatchResultNotifier {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final BetRepository betRepository;
    private final BiConsumer<Long, String> messageSender;

    public MatchResultNotifier(UserRepository userRepository,
                               EventRepository eventRepository,
                               BetRepository betRepository,
                               BiConsumer<Long, String> messageSender) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.betRepository = betRepository;
        this.messageSender = messageSender;
    }

    public void onMatchFinished(SportEvent finishedEvent) {
        List<Bet> pendingBets = betRepository.findByEventIdAndStatus(finishedEvent.getId(), BetStatus.PENDING);
        if (pendingBets.isEmpty()) {
            return;
        }

        eventRepository.save(finishedEvent);
        OutcomeType actualWinner = finishedEvent.determineWinner();

        for (Bet bet : pendingBets) {
            if (bet.getChosenOutcome() == actualWinner) {
                bet.setStatus(BetStatus.WON);
                BigDecimal payout = bet.calculatePotentialPayout();

                userRepository.findById(bet.getUserId()).ifPresent(user -> {
                    user.deposit(payout);
                    userRepository.save(user);
                });

                sendNotification(bet.getUserId(),
                        "🎉 <b>Ваша ставка сыграла!</b>\n" +
                        "Матч: <b>" + finishedEvent.getTeamA() + " — " + finishedEvent.getTeamB() + "</b>\n" +
                        "Выигрыш: <b>+" + payout + " монет</b>");
            } else {
                bet.setStatus(BetStatus.LOST);
                sendNotification(bet.getUserId(),
                        "😔 <b>Ставка не сыграла</b>\n" +
                        "Матч: <b>" + finishedEvent.getTeamA() + " — " + finishedEvent.getTeamB() + "</b>");
            }
            betRepository.save(bet);
        }
    }

    private void sendNotification(long userId, String text) {
        if (messageSender != null) {
            messageSender.accept(userId, text);
        }
    }
}
