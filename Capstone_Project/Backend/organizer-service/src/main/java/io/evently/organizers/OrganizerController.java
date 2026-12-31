package io.evently.organizers;

import io.evently.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class OrganizerController {
    private final Db db;private final ReportService reports;private final ServiceClient client;
    public OrganizerController(Db db,ReportService reports,ServiceClient client) { this.db=db;this.reports=reports;this.client=client; }
    @GetMapping("/api/organizer/profile") public Map<String,Object> profile() {
        var user=CurrentUser.organizer();var profile=db.optional("SELECT * FROM organizer_profiles WHERE userId=?",user.id());
        return map("profile",profile==null?map("userId",user.id(),"organization",user.name(),"bio","","website",""):profile);
    }
    public record Profile(@NotBlank @Size(min=2,max=120) String organization,@NotNull @Size(max=2000) String bio,@NotNull @Size(max=250) @Pattern(regexp="^$|https://[^\\s]+") String website) {}
    @PutMapping("/api/organizer/profile") public Map<String,Object> profile(@Valid @RequestBody Profile input) {
        var user=CurrentUser.organizer();
        db.jdbc.update("INSERT INTO organizer_profiles (userId,organization,bio,website) VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE organization=VALUES(organization),bio=VALUES(bio),website=VALUES(website)",user.id(),input.organization().trim(),input.bio(),input.website());
        return map("profile",map("userId",user.id(),"organization",input.organization(),"bio",input.bio(),"website",input.website()));
    }
    @GetMapping("/api/organizer/dashboard") public Map<String,Object> dashboard(@RequestHeader("Authorization") String bearer) { CurrentUser.organizer();return reports.build(reports.managed(bearer)); }
    @GetMapping("/api/organizer/reports/{eventId}") public Map<String,Object> report(@PathVariable String eventId) {
        var user=CurrentUser.organizer();var event=nested(client.get("event","/internal/events/"+eventId),"event");user.owns(text(event,"organizerId"));return reports.build(List.of(event));
    }
    @GetMapping("/api/organizer/export") public ResponseEntity<byte[]> export(@RequestHeader("Authorization") String bearer,@RequestParam(defaultValue="bookings") String type,@RequestParam(defaultValue="") String eventId) {
        CurrentUser.organizer();if(!Set.of("bookings","attendance","events").contains(type)) throw new ApiException(400,"Choose a valid report type.");
        var events=reports.managed(bearer);if(!eventId.isBlank()) { events=events.stream().filter(e->text(e,"id").equals(eventId)).toList();if(events.isEmpty()) throw new ApiException(404,"Event not found."); }
        var report=reports.build(events);List<Map<String,Object>> rows;List<String> columns;
        if(type.equals("attendance")) { rows=list(report,"attendees");columns=List.of("ticketNumber","attendeeName","attendeeEmail","eventTitle","checkedInAt"); }
        else if(type.equals("events")) { rows=list(report,"events");columns=List.of("title","location","startsAt","status","capacity","ticketsSold","revenueCents","checkedIn"); }
        else { rows=list(report,"bookings").stream().map(b->{var row=new LinkedHashMap<>(b);row.put("eventTitle",nested(b,"event").get("title"));return (Map<String,Object>)row;}).toList();columns=List.of("id","eventTitle","attendeeName","attendeeEmail","quantity","totalCents","status","createdAt","paidAt"); }
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"evently-"+type+".csv\"").contentType(new MediaType("text","csv",StandardCharsets.UTF_8)).body(Rules.csv(rows,columns).getBytes(StandardCharsets.UTF_8));
    }
}
