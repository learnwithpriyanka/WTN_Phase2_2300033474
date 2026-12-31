# Test suites

From `Capstone_Project`, use `Frontend/` for npm and Playwright, `Backend/` for Maven, and the capstone root for Docker Compose. Run `npm ci` in `Frontend/` once before local UI testing.

The desktop and mobile UI tests use fixtures. The HTTP, live browser and Postman suites require the running Spring Boot services, MySQL and Kafka.

| Command | What it checks | Dependencies |
|---|---|---|
| `npm run build` | TypeScript types and production React bundle | Node.js 22+ |
| `.\mvnw.cmd -B verify` | 28 Java unit/gateway HTTP tests and eight executable application jars | JDK 21+, initial Maven downloads |
| `.\mvnw.cmd -B verify -Pintegration-tests` | Above plus three tests using real, disposable MySQL and Apache Kafka containers | Docker Linux engine |
| `npm test` | Eight browser tests: discovery/saving, demo sign-in, checkout/pass display, event creation; desktop and mobile | Playwright Chromium |
| `npm run test:integration` | Full HTTP workflow against all seven running services through the gateway | Complete running Compose stack |
| `npm run test:live` | Browser registration, organizer publishing, student purchase, QR download, Kafka notification, duplicate check-in rejection, and CSV reports | Complete running Compose stack + Playwright Chromium |
| [Postman collection](../Postman/README.md) | 32 ordered requests covering the organizer, student, payment, notification, check-in and reporting workflow | Running Compose stack and Postman Desktop or Newman |
| `npm audit` | npm dependency advisory check | Registry network access |

On macOS/Linux replace `.\mvnw.cmd` with `sh ./mvnw`. Run `npx playwright install chromium` once before the browser suites.

## Boundaries

- **Java gateway HTTP tests:** Start the real Spring Cloud Gateway and Spring Security pipeline on a random port. Deliberate downstream HTTP stubs isolate JWT-cookie validation, Bearer relay, removal of internal headers, public/protected routes, expired sessions, browser-origin checks, request-size rejection, and health aggregation. These tests are not database tests.
- **MySQL/Kafka tests:** Testcontainers creates fresh `mysql:8.4` and `apache/kafka:3.9.1` containers. The tests demonstrate that concurrent reservations cannot oversell a one-seat event, confirmation is idempotent, expired holds cannot be confirmed, and a committed MySQL outbox event reaches a real Kafka consumer. Containers are removed automatically; existing application volumes are not touched. Tests explicitly report skipped if Docker is absent.
- **UI fixture tests:** `Frontend/tests/browser/fixtures.ts` intercepts API responses inside each browser page. The app still renders normally, but these tests do **not** validate any backend. Their Vite server uses isolated port `5193`; it is stopped when the suite exits.
- **HTTP and live browser tests:** Use the actual React/Spring/MySQL/Kafka deployment. They do not intercept or mock APIs. Both create clearly named sample accounts and events with unique suffixes and leave those sample records in the application. They never remove pre-existing user data.
- **QR verification:** The Java test decodes an actual generated PNG and checks the payload. Live browser testing checks the generated PNG loads at its expected size and downloads successfully. The HTTP suite submits the QR payload and printed ticket numbers to the real admission endpoint. A physical camera and actual device permissions still need manual testing.
- **Payments:** Every tested payment is a sandbox success or decline. No credentials, real financial information, or payment provider is used.

## Useful diagnostics

```powershell
docker compose ps -a
docker compose logs --tail=100 gateway auth event ticket payment checkin notification
docker compose logs --tail=100 mysql kafka
```

Java reports are under each module’s `target/surefire-reports/`; database/broker test results are under `Backend/event-service/target/failsafe-reports/`. Browser failures save screenshots and traces under `Frontend/test-results/`. Run the trace viewer from `Frontend/`.

```powershell
npx playwright show-trace test-results/<failed-test>/trace.zip
```

To target a non-default gateway address, set `TEST_BASE_URL` before the HTTP or live suite. For example, in PowerShell:

```powershell
$env:TEST_BASE_URL='http://localhost:4000'
npm run test:integration
npm run test:live
```

If MySQL’s host port is occupied, change `DB_PORT` in `.env`, not another project’s container or database. A successful, exited `kafka-storage-init` container is normal; it initializes ownership of Evently’s own Kafka volume.
