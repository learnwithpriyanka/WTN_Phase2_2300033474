# Verified local run — 30 December 2026

The checks below used the reorganized submission source. The Docker image was built from `Capstone_Project` and started as an isolated Compose project with fresh MySQL and Kafka volumes. Its gateway used test port `4401`; the application default remains `4000`. The frontend and Maven builds ran in a clean working copy of `Frontend/` and `Backend/`.

| Check | Result |
|---|---|
| `npm run build` | Passed TypeScript checking and production React compilation |
| `.\mvnw.cmd -B verify -Pintegration-tests` | **31 passed, 0 failures, 0 skipped**: 28 unit/gateway HTTP tests and 3 real MySQL/Kafka integration tests |
| `npm test` | **8 passed**, covering desktop/mobile UI behavior with explicitly mocked API responses |
| `npm run test:integration` | **49 HTTP response checks passed**, plus business-data assertions against the real deployed services, database, and broker |
| `npm run test:live` | **1 complete browser case study passed**, using the packaged frontend and real APIs without fixtures |
| `npm audit --audit-level=high` | **0 npm vulnerabilities reported**; this check covers the frontend npm dependency tree only |
| `docker compose --env-file .env.example config --quiet` | Passed Compose configuration validation |
| `docker compose --env-file .env.example build gateway` | Built the React bundle and eight executable Java applications in the shared runtime image |
| `GET /api/health` | `status: "ok"`, with all seven business services reporting healthy |
| [Postman collection](../Postman/README.md) via Newman 6.2.3 | **59 assertions passed, 0 failed**. The 32 requests ran in order; two extra reads waited for the Kafka notification. |
| [Schema and verification SQL](../Database/README.md) | The schema ran twice on a fresh MySQL 8.4 instance. Verification returned 7 schemas, 17 tables and one outbox per schema. Aggregate queries also ran against the populated demo. |

## What the real-stack tests demonstrated

- Attendee and organizer registration, JWT-cookie authentication, role restrictions, profile-name updates with fresh JWT claims, and correct `401` behavior after logout.
- Categories, conference publishing and discovery, private drafts, and event-owner checks.
- Server-authoritative prices, 5% fees, inventory holds and release, idempotent booking/payment requests, simulated declines and successful retries, and free registration.
- Separate downloadable QR passes for a two-ticket booking, admission by QR content or printed number, rejection of duplicate and wrong-event tickets, and private CSV reports.
- Real Kafka delivery of booking notifications and persisted notification read state.
- A browser case study with two confirmed tickets, one admission, **₹2,000 simulated ticket revenue**, and **50% attendance**.

The [screenshot gallery](../Screenshots/README.md) records the browser run for sample conference `fae0aa6a`. Its [final report](../Screenshots/verified-report.png) shows one arrival. The unique number for the unused pass is concealed. The standalone SQL checks confirmed one admission for each paid two-ticket demonstration event, and the broker listed all five documented event topics.

## Default local deployment

- Application: **http://localhost:4000**
- MySQL host endpoint: `127.0.0.1:3307` in the supplied `.env.example`.
- Kafka host endpoint: `127.0.0.1:29092`.
- Business-service ports are private to the Compose network.
- `kafka-storage-init` exits with code `0` after preparing the Kafka volume; this is normal.
- Normal runs persist MySQL and Kafka data. The isolated verification run kept the two infrastructure ports private and used temporary volumes that were removed after testing.

The deployed image includes the profile-update JWT refresh and the cleared-session-cookie regression fix. The archive includes source, configuration templates and test evidence only.

## Remaining boundaries

Payments are sandbox-only and notifications are in-app. Physical camera scanning and actual device permissions still require manual testing. Distributed failure reconciliation, HTTPS production deployment, and production load/security testing are outside this verification. See [TESTING.md](TESTING.md) for the distinction between mocked UI tests and real integration tests.
