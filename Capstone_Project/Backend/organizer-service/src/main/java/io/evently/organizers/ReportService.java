package io.evently.organizers;

import io.evently.common.*;
import org.springframework.stereotype.Service;
import java.util.*;
import static io.evently.common.Data.*;

@Service
public class ReportService {
    private final ServiceClient client;
    public ReportService(ServiceClient client) { this.client=client; }
    public List<Map<String,Object>> managed(String bearer) { return list(client.getAs("event","/api/events/managed",bearer),"events"); }
    public Map<String,Object> build(List<Map<String,Object>> events) {
        var ids=events.stream().map(e->text(e,"id")).toList();
        if(ids.size()>500) throw new ApiException(400,"Filter this report to a single event. This demo supports up to 500 events per report.");
        var payload=map("eventIds",ids);var sales=client.post("ticket","/internal/reports",payload);var attendance=client.post("checkin","/internal/reports",payload);
        var bookings=list(sales,"bookings");var tickets=list(sales,"tickets");var checkins=list(attendance,"checkins");
        var paid=bookings.stream().filter(b->text(b,"status").equals("paid")).toList();
        int sold=paid.stream().mapToInt(b->number(b,"quantity")).sum();
        var rows=events.stream().map(event->{
            var row=new LinkedHashMap<>(event);var eventBookings=paid.stream().filter(b->text(b,"eventId").equals(text(event,"id"))).toList();
            row.put("bookings",eventBookings.size());row.put("ticketsSold",eventBookings.stream().mapToInt(b->number(b,"quantity")).sum());
            row.put("revenueCents",eventBookings.stream().mapToLong(b->amount(b,"unitPriceCents")*number(b,"quantity")).sum());
            row.put("checkedIn",checkins.stream().filter(c->text(c,"eventId").equals(text(event,"id"))).count());return (Map<String,Object>)row;
        }).toList();
        Map<String,Object> arrivals=new HashMap<>();for(var checkin:checkins) arrivals.put(text(checkin,"ticketId"),checkin.get("checkedInAt"));
        Map<String,String> titles=new HashMap<>();for(var event:events) titles.put(text(event,"id"),text(event,"title"));
        var attendees=tickets.stream().map(ticket->{var row=new LinkedHashMap<>(ticket);row.put("eventTitle",titles.get(text(ticket,"eventId")));row.put("checkedInAt",arrivals.get(text(ticket,"id")));return (Map<String,Object>)row;}).toList();
        return map("events",rows,"bookings",bookings,"attendees",attendees,"checkins",checkins,"stats",map("events",events.stream().filter(e->!text(e,"status").equals("cancelled")).count(),"ticketsSold",sold,"revenueCents",paid.stream().mapToLong(b->amount(b,"unitPriceCents")*number(b,"quantity")).sum(),"feesCents",paid.stream().mapToLong(b->amount(b,"feeCents")).sum(),"checkedIn",checkins.size(),"attendanceRate",sold==0?0:Math.round(checkins.size()*100.0/sold)));
    }
}
