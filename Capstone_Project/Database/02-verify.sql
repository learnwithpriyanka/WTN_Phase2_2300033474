-- Read-only validation for an account with access to all seven Evently schemas.
-- Expected: 7 schemas, 17 tables in total, 1 event_outbox in each schema.
SELECT table_schema AS service_schema, COUNT(*) AS table_count,
       SUM(table_name = 'event_outbox') AS outbox_count
FROM information_schema.tables
WHERE table_type = 'BASE TABLE' AND table_schema IN (
  'evently_auth','evently_events','evently_organizers','evently_tickets',
  'evently_payments','evently_checkins','evently_notifications'
)
GROUP BY table_schema ORDER BY table_schema;

-- Optional demonstration after a booking. Each service is queried separately.
-- Monetary values are stored in paise. Ticket revenue excludes platform fees.
SELECT eventId, COUNT(*) AS paid_bookings, SUM(quantity) AS tickets_sold,
       SUM(unitPriceCents * quantity) / 100 AS revenue_inr,
       SUM(feeCents) / 100 AS fees_inr
FROM evently_tickets.bookings WHERE status = 'paid'
GROUP BY eventId ORDER BY eventId;

SELECT eventId, COUNT(*) AS admissions FROM evently_checkins.checkins
GROUP BY eventId ORDER BY eventId;

SELECT type AS notification_type, COUNT(*) AS delivered
FROM evently_notifications.notifications GROUP BY type ORDER BY type;
