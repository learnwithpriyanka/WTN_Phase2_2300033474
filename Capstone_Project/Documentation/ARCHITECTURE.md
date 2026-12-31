# Architecture

![System overview: gateway, service ownership and Kafka delivery](architecture.svg)

The overview is also available as a [standalone SVG](architecture.svg). The diagrams below show the private REST calls and booking sequence in detail.

## Requested technology stack

- **React 19 + TypeScript:** dashboard, forms, browser routing, API integration.
- **Spring Cloud Gateway:** reactive request routing, JWT validation and relay, same-origin browser checks.
- **Spring Boot 3.5 / Java 21:** seven independently deployable business services.
- **MySQL 8.4 / InnoDB:** persistent service-owned relational schemas, transactions, unique constraints, row-level inventory locks.
- **Apache Kafka:** event messaging, durable producer outboxes, replay-safe in-app notifications.

Supporting libraries (Spring Security, Spring JDBC, Spring Kafka, BCrypt, Java ZXing) implement these features within the requested stack. Docker Compose is a local deployment tool, not a substitute application platform.

```mermaid
flowchart TB
    UI[React frontend: dashboard, forms, routing]
    GW[Spring Cloud API Gateway: JWT validation]
    UI -->|same-origin REST + HTTP-only JWT cookie| GW
    GW --> A[AuthService]
    GW --> E[EventService]
    GW --> O[OrganizerService]
    GW --> T[TicketService]
    GW --> P[PaymentService]
    GW --> C[CheckInService]
    GW --> N[NotificationService]
    A --> DA[(MySQL: auth)]
    E --> DE[(MySQL: events)]
    O --> DO[(MySQL: organizers)]
    T --> DT[(MySQL: tickets)]
    P --> DP[(MySQL: payments)]
    C --> DC[(MySQL: checkins)]
    N --> DN[(MySQL: notifications)]
    A & E & T & P & C -->|transactional outbox| K[Apache Kafka]
    K -->|at-least-once events| N
    T -->|reserve / confirm inventory| E
    P -->|finalize booking| T
    C -->|validate unique ticket| T
    C -->|verify event ownership| E
    O -->|compose reports through REST| E & T & C
```

## Ownership and tables

| Schema | Tables |
|---|---|
| `evently_auth` | `app_users`, `event_outbox` |
| `evently_events` | `categories`, `events`, `reservations`, `event_outbox` |
| `evently_organizers` | `organizer_profiles`, `event_outbox` |
| `evently_tickets` | `bookings`, `tickets`, `event_outbox` |
| `evently_payments` | `payments`, `event_outbox` |
| `evently_checkins` | `checkins`, `event_outbox` |
| `evently_notifications` | `notifications`, `event_outbox` |

One MySQL server hosts seven logical databases for local development. They can be moved to separate MySQL instances through each service’s datasource settings. Cross-service identifiers are logical references, not cross-database foreign keys. Booking snapshots retain the event details agreed at purchase.

Dates are normalized ISO-8601 UTC strings with fixed millisecond precision. They sort chronologically and serialize directly to the browser. Every event also stores an IANA display timezone. Price/total/fee columns are integer paise, never floating-point database amounts.

## Booking / payment flow

```mermaid
sequenceDiagram
    actor Student
    participant UI as React
    participant G as Spring Cloud Gateway
    participant T as TicketService
    participant E as EventService / MySQL
    participant P as PaymentService
    participant K as Kafka
    participant N as NotificationService
    Student->>UI: Select conference and ticket quantity
    UI->>G: POST /api/bookings (idempotency key)
    G->>G: Validate JWT
    G->>T: Relay authenticated request
    T->>E: Reserve quantity with booking ID
    E->>E: SELECT event FOR UPDATE; check capacity
    E-->>T: 15-minute reservation + authoritative price
    T->>T: Persist pending booking and event snapshot
    T-->>UI: Booking and expiry
    UI->>G: POST /api/payments/checkout
    G->>P: Validated request
    P->>P: Persist one processing payment per booking
    P->>T: Finalize booking with stable payment ID
    T->>E: Confirm reservation idempotently
    T->>T: MySQL transaction: mark paid + QR tickets + outbox
    T-->>P: Confirmed booking
    P->>P: Persist success + payment outbox
    P-->>UI: Sandbox success; no real charge
    T->>K: Publish committed booking event (retry on failure)
    K->>N: Deliver booking confirmation
    N->>N: INSERT IGNORE notification by unique event ID
    UI->>G: GET /api/bookings/:id
    G->>T: Request ticket PNGs
    T-->>UI: Separate scannable QR per guest
```

### Consistency safeguards

- EventService locks the **event row** before any reserve/confirm/release/capacity change. Available inventory = capacity − confirmed quantities − unexpired reserved quantities.
- TicketService enforces `UNIQUE(userId, idempotencyKey)` and verifies that a repeated request has identical booking details.
- PaymentService enforces `UNIQUE(bookingId)`. A retry uses the same payment ID. It never trusts a client-supplied amount.
- Ticket finalization locks the booking row and is idempotent for the same payment ID. Tickets and the booking-confirmation outbox row commit together.
- A cross-service network interruption can leave a payment as `processing`. Retrying checkout recovers a reservation already confirmed by EventService. Unconfirmed holds expire automatically.
- This is a retryable local workflow, **not a distributed ACID transaction**. An abandoned ambiguous confirmation may require operator reconciliation; no background payment reconciler is claimed.

## Kafka messaging

| Topic | Producer | Notification |
|---|---|---|
| `evently.user.registered` | AuthService | Welcome message |
| `evently.event.created` | EventService | Organizer event-created update |
| `evently.booking.confirmed` | TicketService | QR passes ready |
| `evently.payment.succeeded` | PaymentService | Explicit sandbox receipt |
| `evently.attendee.checked-in` | CheckInService | Arrival confirmation |

All topics use three partitions and replication factor one for the **single-broker local** setup. `NotificationService` uses consumer group `evently-notifications-v1`.

Envelope:

```json
{
  "id": "unique-event-uuid",
  "type": "evently.booking.confirmed",
  "aggregateId": "booking-uuid",
  "userId": "attendee-uuid",
  "occurredAt": "2027-01-18T10:30:00.000Z",
  "data": {
    "bookingId": "booking-uuid",
    "eventId": "conference-uuid",
    "title": "Technical Conference",
    "quantity": 2
  }
}
```

The producer writes an outbox row in its existing MySQL transaction. A scheduler publishes committed rows and marks them delivered **after broker acknowledgement**. A crash between acknowledgement and the database update can redeliver an event; NotificationService’s unique `eventId` prevents duplicate inbox messages. This is **at-least-once transport with idempotent consumption**, not an exactly-once claim.

Notification consumer database failures retry without acknowledging the record. Poison-message quarantine, operational replay tooling, retention policies, Kafka TLS/ACLs, replication, and outbox cleanup are deployment extensions, not silently simulated features.

## JWT and trust boundaries

1. AuthService verifies BCrypt credentials and issues a signed HS256 JWT through Spring Security/Nimbus. Claims include subject, role, name, email, issuer, issue/expiry time, and token ID.
2. The token is stored in a `SameSite=Lax`, `HttpOnly` cookie. Set `COOKIE_SECURE=true` when using HTTPS. It is never stored in localStorage.
3. Spring Cloud Gateway validates signature, issuer, and expiry before protected API routes. It also accepts standard `Authorization: Bearer` API clients.
4. Gateway converts the validated cookie token into the downstream Authorization header and strips client-supplied internal/user-identity headers.
5. Each Spring Boot service validates JWTs again and applies explicit role/ownership checks. The JWT issuer role is never accepted from a request body.
6. `/internal/**` is not routed by the gateway. Private service endpoints also require the shared `X-Service-Key` credential.
7. Browser mutations with an unapproved Origin are rejected at the gateway. This origin guard is part of cookie-authenticated CSRF protection; do not remove it when deploying behind a proxy. Set the exact allowed public origin.
8. SQL is parameterized. CSV exports escape quotes and neutralize spreadsheet formula prefixes. QR payloads contain an opaque, unique bearer code, not attendee personal information.

HS256 is appropriate for this contained educational deployment, where all services are trusted to share a signing secret. Production separation should use established asymmetric JWT issuance/key rotation and service identity management. Logout removes the browser cookie; there is no distributed token denylist or refresh-token service in this project.

## Check-in

CheckInService first verifies the authenticated organizer owns the selected event, then asks TicketService to validate the pass. Wrong-event and unpaid/unknown passes are rejected. A MySQL **unique constraint on `ticketId`** prevents concurrent duplicate admissions. Only a successful check-in transaction emits the Kafka arrival event.

The camera scanner uses the browser camera and JavaScript ZXing; the server generates the codes with Java ZXing. Camera permission and localhost/HTTPS are required. Manual ticket-number entry is always available.
