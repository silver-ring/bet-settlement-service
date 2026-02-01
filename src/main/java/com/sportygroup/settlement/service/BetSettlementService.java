package com.sportygroup.settlement.service;

import com.sportygroup.settlement.dto.BetSettlementMessage;
import com.sportygroup.settlement.dto.EventOutcomeRequest;
import com.sportygroup.settlement.entity.Bet;
import com.sportygroup.settlement.messaging.SettlementMessageProducer;
import com.sportygroup.settlement.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BetSettlementService {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementService.class);

    private final BetRepository betRepository;
    private final SettlementMessageProducer settlementProducer;

    public BetSettlementService(BetRepository betRepository, SettlementMessageProducer settlementProducer) {
        this.betRepository = betRepository;
        this.settlementProducer = settlementProducer;
    }

    public void settleEvent(EventOutcomeRequest outcome) {
        List<Bet> bets = betRepository.findByEventId(outcome.eventId());

        if (bets.isEmpty()) {
            log.warn("No bets found for eventId={}", outcome.eventId());
            return;
        }

        bets.stream()
                .map(bet -> resolveSettlement(bet, outcome))
                .forEach(settlementProducer::send);
    }

    private BetSettlementMessage resolveSettlement(Bet bet, EventOutcomeRequest outcome) {
        boolean isWin = bet.getEventWinnerId().equals(outcome.eventWinnerId());
        String result = isWin ? "WIN" : "LOSS";
        BigDecimal payout = isWin ? bet.getBetAmount().multiply(BigDecimal.valueOf(2)) : BigDecimal.ZERO;

        return new BetSettlementMessage(
                bet.getBetId(),
                bet.getUserId(),
                outcome.eventId(),
                outcome.eventName(),
                result,
                bet.getBetAmount(),
                payout
        );
    }
}
