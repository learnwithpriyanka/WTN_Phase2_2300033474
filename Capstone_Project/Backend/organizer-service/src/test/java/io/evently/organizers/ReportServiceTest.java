package io.evently.organizers;

import io.evently.common.ServiceClient;
import org.junit.jupiter.api.Test;
import java.util.List;
import static io.evently.common.Data.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    @Test void combinesConfirmedSalesAndUniqueAttendance() {
        var client=mock(ServiceClient.class);
        var event=map("id","event-1","title","Technical Conference","status","published");
        var paid=map("id","book-1","eventId","event-1","status","paid","quantity",2,"unitPriceCents",100000,"feeCents",10000);
        var pending=map("id","book-2","eventId","event-1","status","pending","quantity",4,"unitPriceCents",100000,"feeCents",20000);
        when(client.post(eq("ticket"),eq("/internal/reports"),any())).thenReturn(map("bookings",List.of(paid,pending),"tickets",List.of(map("id","ticket-1","eventId","event-1"),map("id","ticket-2","eventId","event-1"))));
        when(client.post(eq("checkin"),eq("/internal/reports"),any())).thenReturn(map("checkins",List.of(map("ticketId","ticket-1","eventId","event-1","checkedInAt","2027-01-01T10:00:00.000Z"))));
        var report=new ReportService(client).build(List.of(event));var stats=nested(report,"stats");
        assertEquals(2,number(stats,"ticketsSold"));assertEquals(200000,amount(stats,"revenueCents"));assertEquals(10000,amount(stats,"feesCents"));assertEquals(1,number(stats,"checkedIn"));assertEquals(50,number(stats,"attendanceRate"));
        var attendees=list(report,"attendees");assertNotNull(attendees.getFirst().get("checkedInAt"));assertNull(attendees.getLast().get("checkedInAt"));
    }
    @Test void reportsZeroInsteadOfDividingByZero() {
        var client=mock(ServiceClient.class);when(client.post(eq("ticket"),anyString(),any())).thenReturn(map("bookings",List.of(),"tickets",List.of()));when(client.post(eq("checkin"),anyString(),any())).thenReturn(map("checkins",List.of()));
        assertEquals(0,number(nested(new ReportService(client).build(List.of()),"stats"),"attendanceRate"));
    }
}
