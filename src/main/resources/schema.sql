CREATE TABLE bets (
    bet_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    event_id        VARCHAR(50)     NOT NULL,
    event_market_id VARCHAR(50)     NOT NULL,
    event_winner_id VARCHAR(50)     NOT NULL,
    bet_amount      DECIMAL(10,2)   NOT NULL
);

CREATE INDEX idx_bets_event_id ON bets(event_id);
