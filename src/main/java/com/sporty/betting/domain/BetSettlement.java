package com.sporty.betting.domain;

public record BetSettlement(
        Long betId,
        Long userId,
        BetStatus result
) {
}