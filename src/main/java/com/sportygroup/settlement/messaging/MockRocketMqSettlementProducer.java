package com.sportygroup.settlement.messaging;

import com.sportygroup.settlement.dto.BetSettlementMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MockRocketMqSettlementProducer implements SettlementMessageProducer {

    private static final Logger log = LoggerFactory.getLogger(MockRocketMqSettlementProducer.class);

    private final String topic;

    public MockRocketMqSettlementProducer(@Value("${app.rocketmq.topic.bet-settlements}") String topic) {
        this.topic = topic;
    }

    @Override
    public void send(BetSettlementMessage message) {
        log.info("[RocketMQ] Sending to topic '{}': betId={}, userId={}, eventId={}, outcome={}, betAmount={}, payout={}",
                topic, message.betId(), message.userId(), message.eventId(),
                message.outcome(), message.betAmount(), message.payout());
    }
}
