# Evently · Event Management and Ticket Booking System

**Project 16** · **Roll number:** `2300033474` · [Live demo](Documentation/DEMO.md) · [Screenshots](Screenshots/README.md) · [Architecture](Documentation/ARCHITECTURE.md) · [API](Documentation/API.md) · [Tests](Documentation/VERIFICATION.md)

An organizer needs to publish an event, control the number of seats sold, and see how many guests arrive. A student needs to find the event, reserve tickets and receive a pass for each guest. Evently keeps reservations, payment status and entry records together in one workflow. Each pass allows one admission. The organizer can compare sales with attendance and download CSV reports.

**Stack:** React 19 and TypeScript → Spring Cloud Gateway with JWT validation → seven Spring Boot 3.5 services on Java 21 → MySQL 8.4 and Apache Kafka 3.9.1. React is bundled into the gateway. Node.js runs the frontend build and test tools only.

**Local demonstration:** Payments simulate success or decline without collecting financial details. Passes are for the demo. Notifications appear in the application through Kafka.

## Start the application

Use Docker Desktop with Linux containers and Compose v2 or later. Allow about 8 GB of memory for Docker and internet access for the initial build. Run these commands in **`Capstone_Project`**. The host ports are `4000` (web and API), `3307` (MySQL) and `29092` (Kafka). If Evently is already running on these ports, use that instance or stop it from its original directory before starting this copy.

### Windows PowerShell

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose build gateway
docker compose up -d --no-build
```

Alternatively, `powershell -File scripts/start.ps1` performs these steps. The gateway build packages all eight Java applications into one image. Compose starts each one in a separate container.

### macOS or Linux

```sh
[ -f .env ] || cp .env.example .env
docker compose build gateway
docker compose up -d --no-build
```

Open **[http://localhost:4000/api/health](http://localhost:4000/api/health)**. Startup can take a few minutes. When `status` is `ok` and all seven services are listed, visit **[http://localhost:4000](http://localhost:4000)**. A temporary `503` during startup is expected. MySQL and Kafka initialize automatically. `kafka-storage-init` exits with status `0` after preparing the volume.

### Demo accounts

With `SEED_DEMO=true`, these local accounts use the password **`Demo123!`**.

| Role | Email | Try this |
|---|---|---|
| Organizer | `maya@evently.local` | Publish a conference, check in attendees and export reports |
| Student / attendee | `alex@evently.local` | Find the conference, buy two demo tickets and download the passes |
| Administrator | `admin@evently.local` | Review all events and manage unused categories |

You can also register fresh attendee and organizer accounts. The [walkthrough](Documentation/DEMO.md) explains how to keep the two sessions open together.

## Source and supporting files

| Path | Purpose |
|---|---|
| [Frontend](Frontend/) | React pages, shared types, Vite, browser tests and the live HTTP test |
| [Backend](Backend/) | Maven reactor, gateway, seven services, shared Java code and tests |
| [Database](Database/README.md) | Consolidated schema SQL and read-only verification queries |
| [Postman](Postman/README.md) | Importable 32-request collection with response checks and dynamic variables |
| [Documentation](Documentation/ARCHITECTURE.md) | Diagrams, design, API contracts, testing, results and presentation guide |
| [Screenshots](Screenshots/README.md) | Ten captures from the live application, including a mobile viewport |
| [infra](infra/) and [compose.yaml](compose.yaml) | MySQL provisioning, Kafka broker, private service network and Java entrypoint |

## Services and access

| Service | Container port | Responsibility |
|---|---:|---|
| Spring Cloud Gateway | 4000 | Serve React, validate JWTs, check request origins and route `/api` |
| AuthService | 4101 | Registration, login, BCrypt passwords and profile changes |
| EventService | 4102 | Categories, drafts, publishing, search, filtering and seat reservations |
| OrganizerService | 4103 | Organizer profiles, sales and attendance reports, CSV exports |
| TicketService | 4104 | Bookings, confirmation and unique QR PNGs |
| PaymentService | 4105 | Sandbox decline, retry, confirmation and receipt history |
| CheckInService | 4106 | Ownership and ticket checks, duplicate prevention, arrival list |
| NotificationService | 4107 | Consume Kafka events and persist in-app notifications and read state |

The business services are private to the Compose network. Each owns a MySQL schema and database user. The browser sends its two-hour JWT in an HTTP-only cookie. The gateway validates it, and services enforce roles and record ownership. Public registration cannot create administrators.

## Verification and development

See [test commands and prerequisites](Documentation/TESTING.md) and the [verification record](Documentation/VERIFICATION.md). For local development, install JDK 21 and Node.js 22 or later. The Maven launchers download Maven 3.9.16 and check the download checksum.

```powershell
# From Capstone_Project, with .env configured and the full stack stopped:
docker compose up -d mysql kafka
powershell -File scripts/run-backend.ps1
```

In a second terminal, run `npm ci` and `npm run dev` in `Frontend/` and open `http://localhost:5173`. Vite proxies `/api` to the gateway. For a standalone gateway build, run `npm run build` in `Frontend/` before `./mvnw.cmd -B package` in `Backend/` (on macOS/Linux use `sh ./mvnw -B package`).

## Operations and limitations

- `docker compose ps -a` shows service state. Use `docker compose logs --tail=100 gateway auth event ticket payment checkin notification` for diagnostics. `docker compose stop` preserves both named volumes. To resume, run `docker compose up -d --no-build`.
- If MySQL's host port is occupied, set `DB_PORT` in `.env` to a free port. The container still uses `3306`. MySQL initialization runs once per volume. Changing an example password after startup does not update existing MySQL users.
- A booking reserves 1–5 seats for up to 15 minutes. The server calculates a 5% fee. Amounts named `*Cents` are integer INR paise (₹1 = 100 paise). Each booking uses one lead attendee identity. Refunds of paid bookings are outside this demo.
- The camera needs device permission and localhost or HTTPS. Manual entry works with the printed number. Saved events stay on the current device. Cover photographs and web fonts require internet access.
- Use the example credentials only for a local classroom demonstration. Logout clears the cookie; previously issued JWTs remain valid until expiry. A public deployment would require HTTPS, secret rotation, broker access control, backups and operational testing. See [consistency and security limits](Documentation/ARCHITECTURE.md).
