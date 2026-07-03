# Sports Betting Settlement Trigger Service

A backend service that simulates sports betting event outcome handling and bet
settlement using **Kafka** and **RocketMQ**. When an event outcome is published,
the system matches it against open bets, decides each bet's result (won/lost),
and settles them.

## Flow

```
POST /api/v1/event-outcomes
      -> Kafka topic: event-outcomes
      -> Kafka consumer
      -> SettlementService (match open bets, decide WON/LOST)
      -> RocketMQ topic: bet-settlements
      -> RocketMQ consumer (update bet status in DB)
```

## Tech stack

- Java 21, Spring Boot 3.4.1, Maven
- Spring Kafka (event-outcomes pipeline)
- RocketMQ (bet-settlements pipeline) — see "RocketMQ" section below
- Spring Data JPA + H2 (in-memory database)
- Lombok

## Prerequisites

- JDK 21
- Maven (or use the included `mvnw` wrapper)
- Docker Desktop (for the Kafka broker)

## How to run

1. Start Kafka (from the project root):

   ```bash
   docker compose up -d
   ```

   Confirm it is healthy:

   ```bash
   docker ps          # kafka container should be "Up"
   ```

2. Start the application:

   ```bash
   mvn spring-boot:run
   ```

   Or run `BettingSettlementApplication` from your IDE.

3. Stop Kafka when finished:

   ```bash
   docker compose down
   ```

## How to use

### Publish an event outcome

`POST http://localhost:8080/api/v1/event-outcomes`

Request body:

```json
{
  "eventId": 123,
  "eventName": "Team A vs Team B",
  "eventWinnerId": 10
}
```

Response: `202 Accepted` (the outcome is accepted for asynchronous processing).

Example with curl:

```bash
curl -X POST http://localhost:8080/api/v1/event-outcomes \
  -H "Content-Type: application/json" \
  -d '{"eventId":123,"eventName":"Team A vs Team B","eventWinnerId":10}'
```

### Seeded data

Bets are pre-loaded on startup via `src/main/resources/data.sql` (there is no
place-a-bet endpoint — the assignment assumes bets already exist). The seed is
designed to exercise every path against the outcome above (event 123, winner 10):

| Bet | Event | Picked winner | Initial status | Expected result                          |
|-----|-------|---------------|----------------|------------------------------------------|
| 1   | 123   | 10            | OPEN           | WON                                      |
| 2   | 123   | 20            | OPEN           | LOST                                     |
| 3   | 123   | 10            | OPEN           | WON (different market, still settles)    |
| 4   | 999   | 10            | OPEN           | untouched (different event)              |
| 5   | 123   | 10            | WON            | untouched (already settled — idempotency)|

### Inspecting the database

H2 web console: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:bettingdb`
- User: `sa`
- Password: *(blank)*

Run `SELECT * FROM BETS;` to see bet statuses before/after publishing an outcome.

## Architecture

Layered monolith. Dependencies point inward only:

```
web -> service -> messaging + repository -> domain
```

- **`web`** — REST controller and request DTO (HTTP edge only).
- **`service`** — business logic: matching and won/lost decisions.
- **`messaging`** — broker adapters: Kafka producer/consumer, settlement
  publisher, settlement consumer.
- **`repository`** — Spring Data JPA access to H2.
- **`domain`** — data shapes: entities (`Bet`), enums (`BetStatus`), and
  messages (`EventOutcome`, `BetSettlement`).

## Key design decisions

- **Records for messages, classes for entities.** `EventOutcome` and
  `BetSettlement` are immutable records (messages are created and sent, never
  mutated). `Bet` is a mutable JPA entity because its status changes on
  settlement.
- **`BigDecimal` for money.** `betAmount` uses `BigDecimal`, not `double`, to
  avoid floating-point rounding errors on monetary values.
- **`BetStatus` enum stored as STRING.** `@Enumerated(EnumType.STRING)` keeps
  the DB readable and robust against enum reordering (ORDINAL would corrupt on
  reorder).
- **Idempotency via status filter.** Settlement queries only OPEN bets
  (`findByEventIdAndStatus(eventId, OPEN)`). Re-publishing the same outcome finds
  no open bets and safely does nothing — no double settlement.
- **Graceful no-match handling.** An outcome for an event with no open bets is
  logged and returns normally; it is a valid scenario, not an error.
- **Swappable settlement publisher.** `SettlementService` depends on the
  `SettlementPublisher` interface, not a concrete broker. See below.
- **Separate API DTO and internal message.** `PublishOutcomeRequest` (API
  contract) is distinct from `EventOutcome` (internal message) so the API and
  message format can evolve independently.

## RocketMQ

The `bet-settlements` side is implemented behind a `SettlementPublisher`
interface with two possible implementations:

- **`LoggingSettlementPublisher` (active).** Logs the payload (as the assignment
  permits: *"use mocks for the RocketMQ producer, just log the payload"*) and
  routes the settlement to the consumer in-process via a Spring application
  event, so the **full flow — including the settlement consumer and the DB
  update — runs end to end without RocketMQ infrastructure**.
- **Real RocketMQ (swap-in).** Because the service depends only on the
  interface, switching to a real RocketMQ producer/consumer is a single
  `@Primary` change with no impact on the service or the settlement logic.

This satisfies the assignment's RocketMQ requirement while keeping the solution
100% executable with only Kafka + Docker running.

## Tests

```bash
mvn test
```

`SettlementServiceTest` unit-tests the core logic with mocked collaborators
(no infrastructure required):

- winning and losing bets are settled with the correct result;
- when no open bets exist, nothing is published.

## Assumptions

- **Settlement rule.** The brief does not define how a bet settles. Assumed
  rule: a bet's `eventWinnerId` matching the outcome's `eventWinnerId` = WON,
  otherwise LOST.
- **Bets pre-exist.** No bet-placement endpoint (not in scope); bets are seeded.
- **Single Kafka partition / broker.** Fine for local dev; production would use
  multiple partitions and brokers.

## Possible improvements (out of scope for a time-boxed exercise)

- Real RocketMQ broker in Docker (interface and mock already in place).
- Bean-validation on the request DTO (`@NotNull`, etc.).
- Persistent database + schema migrations (Flyway/Liquibase) instead of H2 +
  `ddl-auto: create`.
- Explicit consumer-side idempotency keys for at-least-once delivery guarantees.
- Integration test with embedded Kafka (`spring-kafka-test`).
- OpenAPI/Swagger UI if the API surface grows beyond a single endpoint.
