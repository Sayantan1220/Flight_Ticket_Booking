# Flight Ticket Booking System

A Spring Boot REST API for booking flight tickets with strict overbooking prevention.

## Tech Stack

- Java 25, Spring Boot 3.5.0, Maven
- In-memory storage (ConcurrentHashMap)
- Springdoc OpenAPI (Swagger UI)

---

## How to Run the Service

### Prerequisites

- **Java 25+** installed (`java -version` to verify)
- **Maven 3.9+** installed (`mvn -version` to verify)

### Step-by-Step

1. **Clone the repository**

   ```bash
   git clone <repository-url>
   cd Flight_Ticket_Booking
   ```

2. **Build the project and run tests**

   ```bash
   mvn clean test
   ```

   You should see `BUILD SUCCESS` with all 9 tests passing.

3. **Start the application**

   ```bash
   mvn spring-boot:run
   ```

   The service starts on `http://localhost:8080`.

4. **Open Swagger UI** (optional)

   Navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) in your browser for interactive API documentation.

5. **Stop the service**

   Press `Ctrl + C` in the terminal.

---

## Pre-Seeded Flights

The following flights are available in-memory at startup:

| Flight Number | Route       | Total Seats |
|---------------|-------------|-------------|
| AI-202        | DEL → BOM   | 180         |
| 6E-301        | BLR → DEL   | 150         |
| UK-835        | BOM → GOA   | 120         |
| SG-154        | HYD → DEL   | 160         |
| AI-101        | DEL → JFK   | 300         |

---

## API Reference

### Book a Flight Ticket

```
POST /api/v1/bookings
Content-Type: application/json
```

#### Request Body

| Field          | Type     | Required | Constraints                        |
|----------------|----------|----------|------------------------------------|
| flightNumber   | String   | Yes      | Must not be blank                  |
| passengerName  | String   | Yes      | Must not be blank                  |
| email          | String   | Yes      | Must be a valid email address      |
| travelDate     | String   | Yes      | ISO date (yyyy-MM-dd), today or future |

---

## Sample Requests & Responses

### 1. Successful Booking (201 Created)

**Request:**

```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "AI-202",
    "passengerName": "Rahul Sharma",
    "email": "rahul@example.com",
    "travelDate": "2026-07-15"
  }'
```

**Response:** `201 Created`

```json
{
  "bookingReference": "BK-a3f4e8c1",
  "flightNumber": "AI-202",
  "passengerName": "Rahul Sharma",
  "email": "rahul@example.com",
  "travelDate": "2026-07-15",
  "bookedAt": "2026-06-04T00:30:00.123",
  "status": "CONFIRMED"
}
```

---

### 2. Flight Not Found (404 Not Found)

**Request:**

```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "FAKE-999",
    "passengerName": "Test User",
    "email": "test@example.com",
    "travelDate": "2026-07-15"
  }'
```

**Response:** `404 Not Found`

```json
{
  "timestamp": "2026-06-04T00:31:00.456",
  "status": 404,
  "error": "Not Found",
  "message": "Flight not found: FAKE-999",
  "path": "/api/v1/bookings"
}
```

---

### 3. Flight Fully Booked — Overbooking Prevented (409 Conflict)

**Request** (sent after all seats on the flight are booked):

```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "UK-835",
    "passengerName": "Late Booker",
    "email": "late@example.com",
    "travelDate": "2026-08-01"
  }'
```

**Response:** `409 Conflict`

```json
{
  "timestamp": "2026-06-04T00:32:00.789",
  "status": 409,
  "error": "Conflict",
  "message": "Flight UK-835 is fully booked. No seats available.",
  "path": "/api/v1/bookings"
}
```

---

### 4. Validation Error (400 Bad Request)

**Request** (missing fields, invalid email, past date):

```bash
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "",
    "passengerName": "",
    "email": "not-an-email",
    "travelDate": "2020-01-01"
  }'
```

**Response:** `400 Bad Request`

```json
{
  "timestamp": "2026-06-04T00:33:00.321",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/bookings",
  "fieldErrors": {
    "flightNumber": "Flight number is required",
    "passengerName": "Passenger name is required",
    "email": "Email must be a valid email address",
    "travelDate": "Travel date must be today or in the future"
  }
}
```

---

## Future Improvements

If given more time, the following areas would be enhanced:

1. **Logging** — The current logging is minimal (`log.info` / `log.warn` at key points). Improvements would include:
   - Structured logging with correlation IDs (e.g., MDC-based request tracing)
   - Separate log levels per package via `logback-spring.xml` configuration
   - Request/response logging via a servlet filter for full audit trails
   - Sensitive field masking (e.g., email) in production log output

2. **Database & Transaction Handling for Distributed Systems** — The current in-memory `ConcurrentHashMap` storage is suitable for a single-instance prototype. For production-grade distributed deployments, improvements would include:
   - Replacing in-memory storage with a relational database (e.g., PostgreSQL) using Spring Data JPA
   - Proper `@Transactional` boundaries on the service layer to ensure atomicity of read-check-write operations
   - Optimistic locking (`@Version`) on the `Flight` entity to prevent overbooking across multiple application instances
   - Idempotency keys on the booking API to safely handle retries without duplicate bookings
   - Distributed locking (e.g., Redis-based or database advisory locks) for cross-instance seat reservation coordination
