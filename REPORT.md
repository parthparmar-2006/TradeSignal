# TradeSignal End-to-End Report (Learning Edition)

Project: TradeSignal
Goal: High-throughput market monitoring system that ingests real-time crypto prices and triggers user-defined logic when price conditions are met.

## 1) Big Picture Architecture

Flow:
User -> REST API -> Database <- Scheduler (Fetcher/Evaluator) -> External API (Binance)

Why this design:
- REST API: Simple, predictable interface for users to create and manage alerts.
- Database: Persist alerts so they survive restarts and can be queried reliably.
- Scheduler: Background worker that checks prices on a fixed interval.
- External API: Pulls real-time prices (Binance) for evaluation.

Key benefits:
- Separation of concerns: Each layer has one job.
- Extensibility: You can swap price providers later without changing logic.
- Maintainability: Clear boundaries between API, data, and background tasks.

## 2) Core Concepts Used (And Why)

### Spring Boot
- Why: Rapid setup for production-grade services with sensible defaults.
- What it gives you: Auto-configured web server, dependency injection, config management.

### REST API
- Why: Standard way for clients to create, read, and update resources.
- Endpoints implemented:
  - POST /api/v1/alerts: create an alert
  - GET /api/v1/alerts: list alerts (filter by status)
  - DELETE /api/v1/alerts/{id}: cancel (soft-delete)

### DTOs (Data Transfer Objects)
- Why: Keep API models separate from database entities.
- Benefit: Safer changes to database schema without breaking clients.

### Validation (Jakarta Validation)
- Why: Protect the API from bad input (example: negative price).
- Example: @Positive on targetPrice ensures price is > 0.

### JPA/Hibernate (Data Layer)
- Why: Map Java objects to database rows automatically.
- Key idea: The MarketAlert entity becomes a table row.

### Scheduling
- Why: Alerts need to be evaluated in the background without user action.
- How: @Scheduled method runs every N seconds (configurable).

### RestClient
- Why: Modern, type-safe HTTP client in Spring Boot.
- Used to call Binance price endpoint.

### MapStruct
- Why: Clean, automatic mapping between DTOs and entities.
- It generates code at build-time to reduce boilerplate.

### Soft Delete
- Why: Do not lose history; mark alerts as CANCELLED instead of deleting.

## 3) Code Walkthrough (What Was Built)

### A) Data Model
Entity: MarketAlert
- id: Long
- symbol: String (example: BTCUSDT)
- targetPrice: BigDecimal
- condition: GREATER_THAN or LESS_THAN
- status: CREATED, TRIGGERED, CANCELLED
- createdAt: LocalDateTime

Why BigDecimal:
- Currency requires precision. Double introduces rounding errors.

### B) Repository
MarketAlertRepository extends JpaRepository
- findByStatus(AlertStatus status)
- findByStatus(AlertStatus status, Pageable pageable)

Why:
- Provides easy filtering for scheduler and API.

### C) API Layer
Controller: MarketAlertController
- POST creates alert (status set to CREATED)
- GET lists alerts (optional status filter)
- DELETE cancels alert (status set to CANCELLED)

### D) Service Layer
MarketAlertService
- createAlert: validate, map, save
- getAlerts: paging + optional filter
- cancelAlert: soft delete

Why service layer:
- Keeps controller thin and business logic centralized.

### E) Integration Layer
PriceProvider interface
- getPrice(String symbol)

BinancePriceProvider implementation
- calls Binance public API
- converts JSON response into BigDecimal

Why interface:
- You can swap Binance with Coinbase later without touching evaluator.

### F) Scheduler (Evaluation Engine)
AlertEvaluator
- runs every 10s
- fetches all CREATED alerts
- groups by symbol (fewer API calls)
- fetches current price per symbol
- triggers matching alerts
- saves updated alerts in batch

Why grouping by symbol:
- Efficiency: One API call per symbol instead of per alert.

## 4) Configuration

application.properties:
- H2 in-memory database setup
- Scheduler interval and thread pool size
- Binance API base URL and path

Why H2:
- Fast and simple for local development.
- Can switch to PostgreSQL later.

## 5) Common Questions (Learning Focus)

Q: Why use a scheduler instead of checking prices on demand?
A: Alerts need continuous monitoring. Scheduler handles this automatically.

Q: What happens if Binance is down?
A: The scheduler logs a warning and continues. It does not crash.

Q: Why not delete alerts?
A: You want history and auditability. Soft delete keeps the record.

Q: Why DTOs and MapStruct?
A: It keeps API models clean and reduces manual mapping code.

## 6) How To Run

1) Build:
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./mvnw clean compile

2) Run:
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./mvnw spring-boot:run

3) Test API:
POST /api/v1/alerts
{
  "symbol": "BTCUSDT",
  "targetPrice": 50000.00,
  "condition": "GREATER_THAN"
}

GET /api/v1/alerts
GET /api/v1/alerts?status=CREATED
DELETE /api/v1/alerts/{id}

## 7) Next Steps For Learning

- Add PostgreSQL profile and Docker Compose
- Add unit tests for service and controller
- Add retry logic for API calls
- Add event publishing on trigger (Spring Events)
- Add authentication and rate limiting

---
End of report.
