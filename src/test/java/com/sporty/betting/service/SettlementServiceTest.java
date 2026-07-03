package com.sporty.betting.service;

import com.sporty.betting.domain.Bet;
import com.sporty.betting.domain.BetSettlement;
import com.sporty.betting.domain.BetStatus;
import com.sporty.betting.domain.EventOutcome;
import com.sporty.betting.messaging.SettlementPublisher;
import com.sporty.betting.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private SettlementPublisher settlementPublisher;

    @InjectMocks
    private SettlementService settlementService;

    @Test
    void settlesWinningAndLosingBetsCorrectly() {
        EventOutcome outcome = new EventOutcome(123L, "Team A vs Team B", 10L);

        Bet winningBet = new Bet(1L, 101L, 123L, 500L, 10L, new BigDecimal("50.00"), BetStatus.OPEN);
        Bet losingBet = new Bet(2L, 102L, 123L, 500L, 20L, new BigDecimal("75.00"), BetStatus.OPEN);

        when(betRepository.findByEventIdAndStatus(123L, BetStatus.OPEN))
                .thenReturn(List.of(winningBet, losingBet));

        settlementService.settleBetsForOutcome(outcome);

        ArgumentCaptor<BetSettlement> captor = ArgumentCaptor.forClass(BetSettlement.class);
        verify(settlementPublisher, times(2)).publish(captor.capture());

        List<BetSettlement> published = captor.getAllValues();
        assertThat(published).extracting(BetSettlement::betId, BetSettlement::result)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple(1L, BetStatus.WON),
                        org.assertj.core.groups.Tuple.tuple(2L, BetStatus.LOST)
                );
    }

    @Test
    void doesNothingWhenNoOpenBetsExist() {
        EventOutcome outcome = new EventOutcome(999L, "Empty Event", 5L);

        when(betRepository.findByEventIdAndStatus(999L, BetStatus.OPEN))
                .thenReturn(List.of());

        settlementService.settleBetsForOutcome(outcome);

        verify(settlementPublisher, never()).publish(org.mockito.ArgumentMatchers.any());
    }
}