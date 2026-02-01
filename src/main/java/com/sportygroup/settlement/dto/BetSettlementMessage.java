package com.sportygroup.settlement.dto;

import java.math.BigDecimal;

public record BetSettlementMessage(
        Long betId,
        Long userId,
        String eventId,
        String eventName,
        String outcome,
        BigDecimal betAmount,
        BigDecimal payout
) {}
