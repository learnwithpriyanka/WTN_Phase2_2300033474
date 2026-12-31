# API reference

Base URL: `http://localhost:4000/api`. JSON request/response bodies unless exporting CSV. Browser clients use the HTTP-only JWT cookie. API clients may send `Authorization: Bearer <JWT>`; the normal login flow issues the token as `Set-Cookie`.

Error shape: `{ "error": "Human-readable message", "code": "OPTIONAL_CODE" }`.

## AuthService

| Method | Path | Access |
|---|---|---|
| POST | `/auth/register` | Public |
| POST | `/auth/login` | Public |
| POST | `/auth/logout` | Public; clears cookie |
| GET | `/auth/session` | Public; returns user or null |
| GET | `/auth/config` | Public; demo flag and sandbox mode |
| GET | `/auth/me` | Signed in |
| PATCH | `/auth/me` | Signed in; `{ "name": "New Name" }` |

```json
{
  "name": "Student Example",
  "email": "student@example.com",
  "password": "AtLeast8Characters!",
  "role": "attendee"
}
```

Registration roles: `attendee`, `organizer`. `admin` is never accepted from public registration. Passwords require 8–72 characters and at most 72 UTF-8 bytes (BCrypt limit).

Login body: `{ "email": "alex@evently.local", "password": "Demo123!" }`.

Updating the profile name also refreshes the JWT cookie, so new events use the updated organizer name. An absent or cleared session cookie is unauthenticated: protected endpoints return `401`, while `/auth/session` returns `{ "user": null }`. Logout clears the cookie but does not revoke previously issued JWTs before their two-hour expiration.

## EventService

| Method | Path | Access |
|---|---|---|
| GET | `/events` | Public; future, published events |
| GET | `/events/:id` | Public if published; owner/admin for drafts |
| GET | `/events/managed` | Organizer/admin |
| POST | `/events` | Organizer/admin |
| PUT | `/events/:id` | Event owner/admin |
| DELETE | `/events/:id` | Event owner/admin; marks cancelled |
| GET | `/categories` | Public |
| POST | `/categories` | Organizer/admin |
| DELETE | `/categories/:id` | Admin; only if unused |

Filters: `q`, `category`, `location`, `free=true`, `date=all|week|month`, `sort=date|price|popular`. Results are bounded to 250 upcoming events. `LOCATE` text search treats `%` and `_` as literal characters, not wildcards.

Create/update event body:

```json
{
  "title": "Technical Conference 2027",
  "summary": "A full day of technology, ideas, and student connections.",
  "description": "Join technical talks, practical workshops, and welcoming conversations with students and professionals.",
  "categoryId": "technology",
  "location": "Bengaluru",
  "venue": "Community Conference Centre",
  "address": "123 Community Road, Bengaluru",
  "startsAt": "2027-12-10T04:30:00.000Z",
  "endsAt": "2027-12-10T12:30:00.000Z",
  "timezone": "Asia/Kolkata",
  "priceCents": 100000,
  "capacity": 250,
  "image": "conference",
  "status": "published"
}
```

Choose dates in the future. Image keys: `conference`, `design`, `music`, `workshop`, `startup`, `wellness`, `food`, `community`. Visibility: `published` or `draft`. Category body: `{ "name": "Photography", "color": "#7856ef" }`.

## TicketService

| Method | Path | Access |
|---|---|---|
| POST | `/bookings` | Signed in |
| GET | `/bookings` | Own bookings |
| GET | `/bookings/:id` | Own booking; includes QR tickets after payment |
| POST | `/bookings/:id/cancel` | Own pending booking; releases hold |

```json
{
  "eventId": "event-uuid-from-create-response",
  "quantity": 2,
  "attendeeName": "Student Example",
  "attendeeEmail": "student@example.com",
  "idempotencyKey": "a-fresh-uuid-for-this-booking-request"
}
```

Supply an actual UUID idempotency key (e.g. `crypto.randomUUID()`). Repeat the same key and same fields to retrieve the same booking. Reuse with changed fields returns `409`. A pending booking contains `expiresAt`, server-computed unit price, platform fee, total, and an event snapshot. A paid booking includes one QR PNG data URL and ticket number per guest.

## PaymentService

| Method | Path | Access |
|---|---|---|
| POST | `/payments/checkout` | Booking owner |
| GET | `/payments` | Own payment history |

```json
{
  "bookingId": "booking-uuid",
  "method": "upi",
  "outcome": "success"
}
```

Methods: `upi`, `card`, `netbanking`, `free`. `free` is accepted only if the **server-computed total is zero**. `outcome: "decline"` returns `402 PAYMENT_DECLINED` without generating tickets. Retry `success` with the same booking ID; repeat successful checkout returns the existing payment. No actual bank/card details are accepted or processed.

## CheckInService

| Method | Path | Access |
|---|---|---|
| POST | `/checkins` | Selected event owner/admin |
| GET | `/checkins/:eventId` | Event owner/admin |

```json
{ "eventId": "conference-uuid", "code": "EVENTLY:opaque-ticket-code" }
```

`code` also accepts the printed `EV-…` ticket number. Success returns `201` and attendee details. Errors include `404 INVALID_TICKET`, `409 WRONG_EVENT`, and `409 ALREADY_CHECKED_IN`. Duplicate responses include the original `checkin` and arrival time.

## OrganizerService

| Method | Path | Access |
|---|---|---|
| GET / PUT | `/organizer/profile` | Organizer/admin |
| GET | `/organizer/dashboard` | Own events; admin sees all |
| GET | `/organizer/reports/:eventId` | Event owner/admin |
| GET | `/organizer/export?type=bookings|attendance|events` | Organizer/admin |

Profile body: `{ "organization": "Student Tech Club", "bio": "Building a welcoming technical community.", "website": "https://example.com" }`. Website may be empty; otherwise HTTPS is required.

Exports accept optional `eventId`. Money columns are integer **paise**. Organizer ticket revenue excludes platform fees. Attendance rate uses confirmed tickets, not all pending reservations.

## NotificationService

| Method | Path | Access |
|---|---|---|
| GET | `/notifications` | Own inbox and unread count |
| PATCH | `/notifications/read` | Mark own messages read |

Messages are created **by the Kafka consumer**, not by public notification-creation endpoints. Delivery is asynchronous.

## Operations and internal APIs

- `GET /api/health`: gateway-composed readiness summary for all seven services.
- Each Java service exposes `/actuator/health` and `/health` privately.
- Internal reservation, ticket validation, booking finalization, and report-composition endpoints require `X-Service-Key` and are **not reachable through the gateway**. Never expose the service ports publicly or copy the internal secret into React.
