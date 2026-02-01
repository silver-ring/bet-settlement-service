package com.sportygroup.settlement.service;

import com.sportygroup.settlement.dto.BetSettlementMessage;
import com.sportygroup.settlement.dto.EventOutcomeRequest;
import com.sportygroup.settlement.entity.Bet;
import com.sportygroup.settlement.messaging.SettlementMessageProducer;
import com.sportygroup.settlement.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetSettlementServiceTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private SettlementMessageProducer settlementProducer;

    @InjectMocks
    private BetSettlementService betSettlementService;

    @Test
    void settleEvent_winningBet_sendsWinMessage() {
        Bet bet = createBet(1L, 1001L, "E-001", "M-001", "TEAM-A", new BigDecimal("50.00"));
        when(betRepository.findByEventId("E-001")).thenReturn(List.of(bet));

        EventOutcomeRequest outcome = new EventOutcomeRequest("E-001", "Final", "TEAM-A");
        betSettlementService.settleEvent(outcome);

        ArgumentCaptor<BetSettlementMessage> captor = ArgumentCaptor.forClass(BetSettlementMessage.class);
        verify(settlementProducer).send(captor.capture());

        BetSettlementMessage msg = captor.getValue();
        assertThat(msg.betId()).isEqualTo(1L);
        assertThat(msg.outcome()).isEqualTo("WIN");
        assertThat(msg.payout()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void settleEvent_losingBet_sendsLossMessage() {
        Bet bet = createBet(2L, 1002L, "E-001", "M-001", "TEAM-B", new BigDecimal("100.00"));
        when(betRepository.findByEventId("E-001")).thenReturn(List.of(bet));

        EventOutcomeRequest outcome = new EventOutcomeRequest("E-001", "Final", "TEAM-A");
        betSettlementService.settleEvent(outcome);

        ArgumentCaptor<BetSettlementMessage> captor = ArgumentCaptor.forClass(BetSettlementMessage.class);
        verify(settlementProducer).send(captor.capture());

        BetSettlementMessage msg = captor.getValue();
        assertThat(msg.outcome()).isEqualTo("LOSS");
        assertThat(msg.payout()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void settleEvent_noBetsFound_doesNotSend() {
        when(betRepository.findByEventId("UNKNOWN")).thenReturn(Collections.emptyList());

        betSettlementService.settleEvent(new EventOutcomeRequest("UNKNOWN", "Game", "X"));

        verifyNoInteractions(settlementProducer);
    }

    @Test
    void settleEvent_multipleBets_sendsMessageForEach() {
        Bet winBet = createBet(1L, 1001L, "E-001", "M-001", "TEAM-A", new BigDecimal("50.00"));
        Bet loseBet = createBet(2L, 1002L, "E-001", "M-001", "TEAM-B", new BigDecimal("100.00"));
        when(betRepository.findByEventId("E-001")).thenReturn(List.of(winBet, loseBet));

        betSettlementService.settleEvent(new EventOutcomeRequest("E-001", "Final", "TEAM-A"));

        verify(settlementProducer, times(2)).send(any(BetSettlementMessage.class));
    }

    private Bet createBet(Long id, Long userId, String eventId, String marketId, String winnerId, BigDecimal amount) {
        Bet bet = new Bet();
        bet.setBetId(id);
        bet.setUserId(userId);
        bet.setEventId(eventId);
        bet.setEventMarketId(marketId);
        bet.setEventWinnerId(winnerId);
        bet.setBetAmount(amount);
        return bet;
    }
}
