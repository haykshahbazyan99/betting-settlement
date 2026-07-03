package com.sporty.betting.domain;

public record EventOutcome(
        Long eventId,
        String eventName,
        Long eventWinnerId
) {
}
