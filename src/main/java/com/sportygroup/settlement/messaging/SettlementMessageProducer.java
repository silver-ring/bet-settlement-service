package com.sportygroup.settlement.messaging;

import com.sportygroup.settlement.dto.BetSettlementMessage;

public interface SettlementMessageProducer {
    void send(BetSettlementMessage message);
}
