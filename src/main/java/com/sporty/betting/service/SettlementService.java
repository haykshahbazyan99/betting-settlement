package com.sporty.betting.service;

import com.sporty.betting.domain.Bet;
import com.sporty.betting.domain.BetSettlement;
import com.sporty.betting.domain.BetStatus;
import com.sporty.betting.domain.EventOutcome;
import com.sporty.betting.messaging.SettlementPublisher;
import com.sporty.betting.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final BetRepository betRepository;
    private final SettlementPublisher settlementPublisher;

    public void settleBetsForOutcome(EventOutcome outcome) {
        List<Bet> openBets = betRepository.findByEventIdAndStatus(
                outcome.eventId(), BetStatus.OPEN);

        if (openBets.isEmpty()) {
            log.info("No open bets to settle for event {}. Nothing to do.",
                    outcome.eventId());
            return;
        }

        log.info("Found {} open bet(s) to settle for event {}",
                openBets.size(), outcome.eventId());

        for (Bet bet : openBets) {
            BetStatus result = decideOutcome(bet, outcome);
            log.info("Bet {} (user {}) -> {} [picked winner {}, actual winner {}]",
                    bet.getBetId(), bet.getUserId(), result,
                    bet.getEventWinnerId(), outcome.eventWinnerId());

            BetSettlement settlement = new BetSettlement(
                    bet.getBetId(), bet.getUserId(), result);
            settlementPublisher.publish(settlement);
        }
    }

    private BetStatus decideOutcome(Bet bet, EventOutcome outcome) {
        boolean won = bet.getEventWinnerId().equals(outcome.eventWinnerId());
        return won ? BetStatus.WON : BetStatus.LOST;
    }
}