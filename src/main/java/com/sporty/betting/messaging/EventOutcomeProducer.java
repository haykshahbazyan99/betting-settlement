package com.sporty.betting.messaging;

import com.sporty.betting.domain.EventOutcome;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventOutcomeProducer {

    private final KafkaTemplate<String, EventOutcome> kafkaTemplate;
    private final String topic;

    public EventOutcomeProducer(
            KafkaTemplate<String, EventOutcome> kafkaTemplate,
            @Value("${app.kafka.event-outcomes-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(EventOutcome outcome) {
        log.info("Publishing event outcome to topic '{}': {}", topic, outcome);
        kafkaTemplate.send(topic, String.valueOf(outcome.eventId()), outcome);
    }
}