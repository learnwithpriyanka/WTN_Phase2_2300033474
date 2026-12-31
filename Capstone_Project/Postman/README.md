# Postman · Conference case study

Import [Evently.postman_collection.json](Evently.postman_collection.json) into Postman Desktop. The collection uses the v2.1 format. Start [Evently](../README.md#start-the-application) and confirm all seven services are ready.

1. Leave the cookie jar enabled. The default `baseUrl` is `http://127.0.0.1:4000/api`, without a trailing slash. Change it only if your local gateway uses a different port.
2. Use **Run collection** for all three folders in their original order, one iteration. The first request creates temporary values for the sample accounts, future dates and booking key. Subsequent requests carry the JWT through the cookie jar and reuse the returned IDs.
3. Review the assertions. The run expects `401` for a signed-out user, `403` for a student's attempt to read a private report, `402` for the simulated decline and `409` for a repeated admission.

| Folder | Requests | What it demonstrates |
|---|---:|---|
| 01 · Gateway and organizer | 10 | Readiness, registration, profile, category, publication, update, sign-out |
| 02 · Discovery, booking and sandbox checkout | 13 | Search, student, role boundaries, booking and payment retries, two PNG passes, Kafka inbox |
| 03 · Admission and reports | 9 | Login, QR validation, duplicate rejection, attendance, CSV exports and logout |

The collection defines **32 requests**. A slow Kafka delivery can trigger up to 24 additional inbox reads. Every run creates its own sample accounts and records, so use a local demonstration instance. No payment provider or real financial data is involved.

### Optional command-line run

From `Capstone_Project` with Node.js and npm available:

```sh
npx --yes newman@6.2.3 run Postman/Evently.postman_collection.json
```

The local verification run used this runner with `--env-var baseUrl=http://127.0.0.1:4401/api` to address an isolated copy of the packaged app. See [API reference](../Documentation/API.md) for individual endpoints.
