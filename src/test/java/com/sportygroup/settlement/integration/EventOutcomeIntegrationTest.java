package com.sportygroup.settlement.integration;

import com.sportygroup.settlement.dto.BetSettlementMessage;
import com.sportygroup.settlement.dto.EventOutcomeRequest;
import com.sportygroup.settlement.messaging.SettlementMessageProducer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = {"event-outcomes"})
class EventOutcomeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CapturingSettlementProducer capturingProducer;

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public CapturingSettlementProducer capturingSettlementProducer() {
            return new CapturingSettlementProducer();
        }
    }

    static class CapturingSettlementProducer implements SettlementMessageProducer {
        private final List<BetSettlementMessage> captured = new ArrayList<>();

        @Override
        public void send(BetSettlementMessage message) {
            captured.add(message);
        }

        public List<BetSettlementMessage> getCaptured() { return captured; }
        public void clear() { captured.clear(); }
    }

    @Test
    void fullFlow_postOutcome_settlementMessagesProduced() throws Exception {
        capturingProducer.clear();

        mockMvc.perform(post("/api/v1/events/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId":"E-001","eventName":"Champions League Final","eventWinnerId":"TEAM-A"}
                                """))
                .andExpect(status().isAccepted());

        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            assertThat(capturingProducer.getCaptured()).hasSize(3);
        });

        long wins = capturingProducer.getCaptured().stream()
                .filter(m -> "WIN".equals(m.outcome())).count();
        long losses = capturingProducer.getCaptured().stream()
                .filter(m -> "LOSS".equals(m.outcome())).count();

        assertThat(wins).isEqualTo(2);
        assertThat(losses).isEqualTo(1);
    }

    @Test
    void postOutcome_invalidRequest_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/events/outcomes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"eventId":"","eventName":"","eventWinnerId":""}
                                """))
                .andExpect(status().isBadRequest());
    }
}
