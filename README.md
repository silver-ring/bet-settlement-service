# Bet Settlement Service

A Spring Boot application that simulates sports betting event outcome handling and bet settlement via Kafka and RocketMQ.

## Architecture

```
POST /api/v1/events/outcomes
        │
        ▼
  Kafka Producer ──► [event-outcomes topic] ──► Kafka Consumer
                                                      │
                                                      ▼
                                              BetSettlementService
                                              (query bets by eventId,
                                               determine WIN/LOSS)
                                                      │
                                                      ▼
                                          RocketMQ Producer (mocked)
                                          logs to [bet-settlements]
```

## Prerequisites

- Java 21
- Docker & Docker Compose

## How to Run

### 1. Start Kafka

```bash
docker compose up -d
```

### 2. Start the Application

```bash
./gradlew bootRun
```

The application starts on `http://localhost:8080`.

### 3. Run Tests

```bash
./gradlew test
```

Tests use an embedded Kafka broker — no Docker needed.

## API Usage

### Publish an Event Outcome

```bash
curl -X POST http://localhost:8080/api/v1/events/outcomes \
  -H "Content-Type: application/json" \
  -d '{"eventId":"E-001","eventName":"Champions League Final","eventWinnerId":"TEAM-A"}'
```

**Response:** `202 Accepted`
```json
{"status":"accepted","eventId":"E-001"}
```

## Pre-seeded Test Data

The H2 in-memory database is pre-loaded with these bets:

| Bet ID | User ID | Event ID | Market ID | Winner ID | Amount |
|--------|---------|----------|-----------|-----------|--------|
| 1      | 1001    | E-001    | M-001     | TEAM-A    | 50.00  |
| 2      | 1002    | E-001    | M-001     | TEAM-B    | 100.00 |
| 3      | 1003    | E-001    | M-001     | TEAM-A    | 25.00  |
| 4      | 1001    | E-002    | M-002     | TEAM-C    | 75.00  |
| 5      | 1004    | E-002    | M-002     | TEAM-D    | 200.00 |

### Example: Post outcome for E-001 with winner TEAM-A

Expected log output:
```
[RocketMQ] Sending to topic 'bet-settlements': betId=1, userId=1001, eventId=E-001, outcome=WIN, betAmount=50.00, payout=100.00
[RocketMQ] Sending to topic 'bet-settlements': betId=2, userId=1002, eventId=E-001, outcome=LOSS, betAmount=100.00, payout=0
[RocketMQ] Sending to topic 'bet-settlements': betId=3, userId=1003, eventId=E-001, outcome=WIN, betAmount=25.00, payout=50.00
```

## H2 Console

Available at `http://localhost:8080/h2-console` when the app is running.

- JDBC URL: `jdbc:h2:mem:betsdb`
- Username: `sa`
- Password: *(empty)*

## Design Decisions

- **RocketMQ is mocked** via a `SettlementMessageProducer` interface with a logging implementation. Swapping to a real RocketMQ producer requires only a new implementation class.
- **Java records** used for DTOs — immutable and concise.
- **BigDecimal** for monetary amounts.
- **202 Accepted** response since processing is asynchronous via Kafka.

## Stopping

```bash
# Stop the application (Ctrl+C or kill the process)
# Stop Kafka
docker compose down
```
