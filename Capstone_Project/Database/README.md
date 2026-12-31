# MySQL 8.4 database scripts

**Compose users:** run the [normal startup](../README.md#start-the-application). On a new MySQL volume, [01-databases.sh](../infra/mysql/01-databases.sh) creates one database and one scoped user per service. Spring then applies [common-schema.sql](../Backend/common/src/main/resources/common-schema.sql) and the individual `schema.sql` files. The application seeds its own sample accounts and future events with `SEED_DEMO=true`.

**Standalone SQL review:** connect the MySQL client or Workbench to a disposable MySQL 8.4 instance. Use a database administrator permitted to create tables and databases. Run [01-schema.sql](01-schema.sql) and then [02-verify.sql](02-verify.sql). From the MySQL client started in `Capstone_Project`:

```sql
SOURCE Database/01-schema.sql;
SOURCE Database/02-verify.sql;
```

The first file consolidates the actual service schemas for review. It uses `IF NOT EXISTS` throughout and leaves account provisioning, grants and seed data to the normal startup. The second script is read-only and includes optional aggregate queries for a populated demo. On a fresh database the aggregates should be empty.

| Schema | Business tables | Total including `event_outbox` |
|---|---|---:|
| `evently_auth` | `app_users` | 2 |
| `evently_events` | `categories`, `events`, `reservations` | 4 |
| `evently_organizers` | `organizer_profiles` | 2 |
| `evently_tickets` | `bookings`, `tickets` | 3 |
| `evently_payments` | `payments` | 2 |
| `evently_checkins` | `checkins` | 2 |
| `evently_notifications` | `notifications` | 2 |
| **7 schemas** | **10 business tables** | **17 tables** |

Within a schema, foreign keys link events to categories, reservations to events and tickets to bookings. Cross-service IDs are logical references. Services request one another's data through private APIs. Amounts use integer paise; the aggregate example divides by 100 to display INR. See [Architecture](../Documentation/ARCHITECTURE.md) for booking transactions and Kafka delivery.
