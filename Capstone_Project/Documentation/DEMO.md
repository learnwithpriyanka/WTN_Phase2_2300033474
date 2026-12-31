# Live demonstration · A student technology conference

**Question to answer:** Two tickets were sold together. Only one guest has arrived. Can the organizer show the correct revenue, refuse a repeated pass and explain why attendance is 50%?

## Prepare

Start Evently using the [setup guide](../README.md#start-the-application). Verify that [the health endpoint](http://localhost:4000/api/health) shows all seven services as `ok`. Use a regular browser window for the organizer and a private window for the student. Separate sessions let you switch between roles without logging out.

| Step | Action | What to show |
|---|---|---|
| 1. Publish | Sign in as `maya@evently.local` and choose **Create an event**. Enter a unique conference title, summary, description, future date, Technology category, city, venue and address. Set capacity to 20, price to ₹1,000 and visibility to Published. | The event appears in the organizer workspace. It is now searchable. |
| 2. Discover | In the private window register as an attendee or use `alex@evently.local`. Search by a distinctive part of the title. Choose two general-admission tickets. | The event page shows availability and a ₹2,000 subtotal. |
| 3. Pay | In checkout, confirm the lead attendee and acknowledge the sandbox notice. Optionally simulate a decline. Retry with a successful result before the hold expires. | Ticket amount ₹2,000 + ₹100 fee = **₹2,100 simulated total**. No bank details are needed. |
| 4. Receive | View the passes, save a QR PNG and copy the first `EV-…` ticket number. Open the notification inbox after a few seconds. | Two unique QR passes and an asynchronous booking confirmation. |
| 5. Admit | In **Event check-in**, select the new conference. Paste that number and click **Check in**. Submit it again. | The first attempt welcomes the student. The second shows the previous entry and keeps the admission count at one. |
| 6. Report | Open **Reports & insights**, select the conference and export bookings and attendee CSVs. | One paid booking, two tickets, **₹2,000 ticket revenue** excluding fees, **one arrival**, **50% attendance**. |

The seeded accounts use `Demo123!`. For classroom use, check-in is available before the event starts. Use newly issued demo tickets. The pass in the [screenshot gallery](../Screenshots/README.md) has already been checked in.

## Explain the implementation

1. **Identity:** the gateway validates the JWT cookie; the organizer service checks event ownership. A student cannot read the organizer's report.
2. **Inventory:** EventService locks the event row in MySQL before granting a hold. A booking key lets a retry return the same booking.
3. **Payment and QR:** PaymentService uses the amount calculated by the server. TicketService confirms the reservation and stores one unique pass per guest.
4. **Notifications:** committed outbox rows are published to Kafka. NotificationService deduplicates deliveries by event ID. Its inbox can update shortly after checkout.
5. **Admission:** a unique ticket ID in the check-in table enforces one entry per pass. Attendance divides successful entries by confirmed tickets, regardless of booking count or venue capacity.

Use the [system diagram](architecture.svg), [booking sequence](ARCHITECTURE.md#booking--payment-flow), [Postman run](../Postman/README.md) and [test record](VERIFICATION.md) for the technical discussion. The physical camera requires separate device testing.
