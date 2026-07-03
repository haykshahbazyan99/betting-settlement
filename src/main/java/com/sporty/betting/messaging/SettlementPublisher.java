package com.sporty.betting.messaging;

import com.sporty.betting.domain.BetSettlement;

public interface SettlementPublisher {

    void publish(BetSettlement settlement);
}