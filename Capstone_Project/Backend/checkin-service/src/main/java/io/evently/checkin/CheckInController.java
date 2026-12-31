package io.evently.checkin;

import io.evently.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class CheckInController {
    private final Db db;private final ServiceClient client;private final TransactionTemplate transactions;private final Outbox outbox;
    public CheckInController(Db db,ServiceClient client,TransactionTemplate transactions,Outbox outbox) { this.db=db;this.client=client;this.transactions=transactions;this.outbox=outbox; }
    public record Scan(@NotBlank @Size(min=5,max=100) String code,@NotBlank @Size(max=64) String eventId) {}
    @PostMapping("/api/checkins") public ResponseEntity<?> scan(@Valid @RequestBody Scan input) {
        var user=CurrentUser.organizer();var event=ownedEvent(input.eventId(),user);
        if(!text(event,"status").equals("published")) throw new ApiException(409,"Check-in is only available for published events.");
        var ticket=nested(client.post("ticket","/internal/tickets/validate",map("code",input.code())),"ticket");
        if(!text(ticket,"eventId").equals(input.eventId())) throw new ApiException(409,"This ticket is for a different event.","WRONG_EVENT");
        var existing=db.optional("SELECT * FROM checkins WHERE ticketId=?",ticket.get("id"));if(existing!=null) return duplicate(existing);
        var checkin=map("id",id(),"ticketId",ticket.get("id"),"eventId",input.eventId(),"ticketNumber",ticket.get("ticketNumber"),"attendeeName",ticket.get("attendeeName"),"attendeeEmail",ticket.get("attendeeEmail"),"checkedInBy",user.id(),"checkedInAt",now());
        try {
            transactions.executeWithoutResult(status->{
                db.jdbc.update("INSERT INTO checkins (id,ticketId,eventId,ticketNumber,attendeeName,attendeeEmail,checkedInBy,checkedInAt) VALUES (?,?,?,?,?,?,?,?)",checkin.get("id"),checkin.get("ticketId"),checkin.get("eventId"),checkin.get("ticketNumber"),checkin.get("attendeeName"),checkin.get("attendeeEmail"),checkin.get("checkedInBy"),checkin.get("checkedInAt"));
                outbox.add(Infrastructure.ATTENDEE_CHECKED_IN,text(checkin,"id"),text(ticket,"userId"),map("eventId",input.eventId(),"ticketNumber",ticket.get("ticketNumber"),"title",event.get("title")));
            });
        } catch(DuplicateKeyException error) { return duplicate(db.one("SELECT * FROM checkins WHERE ticketId=?",ticket.get("id"))); }
        return ResponseEntity.status(201).body(map("checkin",checkin,"message","Welcome, "+text(ticket,"attendeeName")+"!"));
    }
    private ResponseEntity<?> duplicate(Map<String,Object> row) { return ResponseEntity.status(409).body(map("error","This ticket has already been checked in.","code","ALREADY_CHECKED_IN","checkin",row)); }
    private Map<String,Object> ownedEvent(String id,CurrentUser user) { var event=nested(client.get("event","/internal/events/"+id),"event");user.owns(text(event,"organizerId"));return event; }
    @GetMapping("/api/checkins/{eventId}") public Map<String,Object> list(@PathVariable String eventId) { ownedEvent(eventId,CurrentUser.organizer());var rows=db.jdbc.queryForList("SELECT * FROM checkins WHERE eventId=? ORDER BY checkedInAt DESC",eventId);return map("checkins",rows,"total",rows.size()); }
    public record EventIds(@NotNull @Size(max=500) List<@NotBlank @Size(max=64) String> eventIds) {}
    @PostMapping("/internal/reports") public Map<String,Object> reports(@Valid @RequestBody EventIds input) {
        if(input.eventIds().isEmpty()) return map("checkins",List.of());String placeholders=String.join(",",Collections.nCopies(input.eventIds().size(),"?"));
        return map("checkins",db.jdbc.queryForList("SELECT * FROM checkins WHERE eventId IN ("+placeholders+") ORDER BY checkedInAt DESC",input.eventIds().toArray()));
    }
}
