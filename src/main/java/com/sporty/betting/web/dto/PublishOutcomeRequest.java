package com.sporty.betting.web.dto;

public record PublishOutcomeRequest(
        Long eventId,
        String eventName,
        Long eventWinnerId
) {
}