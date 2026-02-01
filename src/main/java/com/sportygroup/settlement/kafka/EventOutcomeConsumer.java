package com.sportygroup.settlement.kafka;

import com.sportygroup.settlement.dto.EventOutcomeRequest;
import com.sportygroup.settlement.service.BetSettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventOutcomeConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeConsumer.class);

    private final BetSettlementService betSettlementService;

    public EventOutcomeConsumer(BetSettlementService betSettlementService) {
        this.betSettlementService = betSettlementService;
    }

    @KafkaListener(topics = "${app.kafka.topic.event-outcomes}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(EventOutcomeRequest outcome) {
        log.info("Received event outcome from Kafka: eventId={}", outcome.eventId());
        betSettlementService.settleEvent(outcome);
    }
}
