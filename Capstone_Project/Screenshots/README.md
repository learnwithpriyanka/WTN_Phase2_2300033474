# Evently · Screenshots

These captures come from a single Chromium walkthrough against the packaged React UI, Spring Cloud Gateway and seven services with real MySQL and Kafka. The participants and conference are synthetic. The ticket shown was already admitted, and the unused ticket number is masked in the final report.

| Step | Evidence |
|---|---|
| Discovery | [Desktop](discovery.png) · [390 × 844 mobile viewport](mobile.png) |
| Registration | [Attendee and organizer roles](registration.png) |
| Organizer setup | [Event details, date, location, capacity and price](event-editor.png) |
| Student booking | [Two tickets selected](event-details.png) · [Sandbox checkout with 5% fee](checkout.png) |
| QR pass | [One admitted demo ticket](admitted-pass.png) |
| Check-in | [First entry](check-in.png) · [Duplicate rejected](duplicate.png) |
| Reporting | [Two tickets, one admission and 50% attendance](verified-report.png) |

![Attendance and ticket sales report](verified-report.png)

## Reproduce the gallery

After following the [test setup](../Documentation/TESTING.md), run the following in `Frontend/` with the full stack running:

```powershell
$env:CAPTURE_WALKTHROUGH = '1'
npm run test:live
```

The files are written to `Frontend/test-results/live/`. Each run creates new demo accounts and a uniquely named conference. Transaction identifiers, timestamps and the QR code will differ.
