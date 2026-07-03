package com.sporty.betting.service;

import com.sporty.betting.domain.EventOutcome;
import com.sporty.betting.messaging.EventOutcomeProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventOutcomeService {

    private final EventOutcomeProducer producer;

    public void publishOutcome(EventOutcome outcome) {
        log.info("Received request to publish outcome for event {}", outcome.eventId());
        producer.publish(outcome);
    }
}