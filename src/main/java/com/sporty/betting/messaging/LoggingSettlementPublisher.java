package com.sporty.betting.messaging;

import com.sporty.betting.domain.BetSettlement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class LoggingSettlementPublisher implements SettlementPublisher {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void publish(BetSettlement settlement) {
        log.info("[MOCK RocketMQ producer] Publishing to 'bet-settlements': {}", settlement);
        eventPublisher.publishEvent(settlement);
    }
}