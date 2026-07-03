package com.sporty.betting.messaging;

import com.sporty.betting.domain.Bet;
import com.sporty.betting.domain.BetSettlement;
import com.sporty.betting.repository.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class BetSettlementConsumer {

    private final BetRepository betRepository;

    @EventListener
    @Transactional
    public void onBetSettlement(BetSettlement settlement) {
        log.info("[Settlement consumer] Received settlement: {}", settlement);

        Optional<Bet> maybeBet = betRepository.findById(settlement.betId());

        if (maybeBet.isEmpty()) {
            log.warn("Bet {} not found. Cannot settle.", settlement.betId());
            return;
        }

        Bet bet = maybeBet.get();
        bet.setStatus(settlement.result());
        betRepository.save(bet);

        log.info("Bet {} settled as {} and persisted.",
                bet.getBetId(), settlement.result());
    }
}