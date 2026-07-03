package com.sporty.betting.messaging;

import com.sporty.betting.domain.EventOutcome;
import com.sporty.betting.service.SettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventOutcomeConsumer {

    private final SettlementService settlementService;

    @KafkaListener(
            topics = "${app.kafka.event-outcomes-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onEventOutcome(EventOutcome outcome) {
        log.info("Consumed event outcome from Kafka: {}", outcome);
        settlementService.settleBetsForOutcome(outcome);
    }
}