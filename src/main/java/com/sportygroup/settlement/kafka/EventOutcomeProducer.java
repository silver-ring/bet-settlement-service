package com.sportygroup.settlement.kafka;

import com.sportygroup.settlement.dto.EventOutcomeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventOutcomeProducer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeProducer.class);

    private final KafkaTemplate<String, EventOutcomeRequest> kafkaTemplate;
    private final String topic;

    public EventOutcomeProducer(KafkaTemplate<String, EventOutcomeRequest> kafkaTemplate,
                                @Value("${app.kafka.topic.event-outcomes}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void send(EventOutcomeRequest outcome) {
        kafkaTemplate.send(topic, outcome.eventId(), outcome);
        log.info("Published event outcome to Kafka: eventId={}", outcome.eventId());
    }
}
