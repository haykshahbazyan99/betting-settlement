package com.sporty.betting.web;

import com.sporty.betting.domain.EventOutcome;
import com.sporty.betting.service.EventOutcomeService;
import com.sporty.betting.web.dto.PublishOutcomeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/event-outcomes")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final EventOutcomeService service;

    @PostMapping
    public ResponseEntity<Void> publish(@RequestBody PublishOutcomeRequest request) {
        EventOutcome outcome = new EventOutcome(
                request.eventId(),
                request.eventName(),
                request.eventWinnerId()
        );
        service.publishOutcome(outcome);
        return ResponseEntity.accepted().build();
    }
}