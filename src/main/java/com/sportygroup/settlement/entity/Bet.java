package com.sportygroup.settlement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bets")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long betId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String eventMarketId;

    @Column(nullable = false)
    private String eventWinnerId;

    @Column(nullable = false)
    private BigDecimal betAmount;

    public Long getBetId() { return betId; }
    public void setBetId(Long betId) { this.betId = betId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventMarketId() { return eventMarketId; }
    public void setEventMarketId(String eventMarketId) { this.eventMarketId = eventMarketId; }
    public String getEventWinnerId() { return eventWinnerId; }
    public void setEventWinnerId(String eventWinnerId) { this.eventWinnerId = eventWinnerId; }
    public BigDecimal getBetAmount() { return betAmount; }
    public void setBetAmount(BigDecimal betAmount) { this.betAmount = betAmount; }
}
