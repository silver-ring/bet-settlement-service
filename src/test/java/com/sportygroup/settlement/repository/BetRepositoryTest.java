package com.sportygroup.settlement.repository;

import com.sportygroup.settlement.entity.Bet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BetRepositoryTest {

    @Autowired
    private BetRepository betRepository;

    @Test
    void findByEventId_shouldReturnMatchingBets() {
        List<Bet> bets = betRepository.findByEventId("E-001");

        assertThat(bets).hasSize(3);
        assertThat(bets).allMatch(b -> b.getEventId().equals("E-001"));
    }

    @Test
    void findByEventId_shouldReturnEmptyForUnknownEvent() {
        List<Bet> bets = betRepository.findByEventId("UNKNOWN");

        assertThat(bets).isEmpty();
    }
}
