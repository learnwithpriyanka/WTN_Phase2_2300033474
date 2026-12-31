package io.evently.tickets;

import io.evently.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class TicketController {
    private final BookingService bookings;private final Db db;
    public TicketController(BookingService bookings,Db db) { this.bookings=bookings;this.db=db; }
    public record Book(@NotBlank @Size(max=64) String eventId,@Min(1) @Max(5) int quantity,@NotBlank @Size(min=2,max=100) String attendeeName,@NotBlank @Email @Size(max=254) String attendeeEmail,@NotBlank @Pattern(regexp="[a-fA-F0-9-]{36}") String idempotencyKey) {}
    @PostMapping("/api/bookings") public ResponseEntity<?> create(@Valid @RequestBody Book input) {
        var user=CurrentUser.require();boolean exists=db.count("SELECT COUNT(*) FROM bookings WHERE userId=? AND idempotencyKey=?",user.id(),input.idempotencyKey())>0;
        return ResponseEntity.status(exists?200:201).body(map("booking",bookings.create(input,user)));
    }
    @GetMapping("/api/bookings") public Map<String,Object> list() { return map("bookings",db.jdbc.queryForList("SELECT * FROM bookings WHERE userId=? ORDER BY createdAt DESC",CurrentUser.require().id()).stream().map(bookings::view).toList()); }
    @GetMapping("/api/bookings/{id}") public Map<String,Object> detail(@PathVariable String id) { var row=bookings.stored(id);bookings.owns(row,CurrentUser.require());return map("booking",bookings.view(row),"tickets",text(row,"status").equals("paid")?bookings.tickets(id):List.of()); }
    @PostMapping("/api/bookings/{id}/cancel") public Map<String,Object> cancel(@PathVariable String id) { bookings.cancel(id,CurrentUser.require());return map("ok",true); }
    @GetMapping("/internal/bookings/{id}") public Map<String,Object> internal(@PathVariable String id) { return map("booking",bookings.view(bookings.stored(id))); }
    public record Finalize(@NotBlank @Pattern(regexp="[a-fA-F0-9-]{36}") String paymentId) {}
    @PostMapping("/internal/bookings/{id}/finalize") public Map<String,Object> finalizeBooking(@PathVariable String id,@Valid @RequestBody Finalize input) { return map("booking",bookings.finalizeBooking(id,input.paymentId())); }
    public record Code(@NotBlank @Size(min=5,max=100) String code) {}
    @PostMapping("/internal/tickets/validate") public Map<String,Object> validate(@Valid @RequestBody Code input) { return map("ticket",bookings.validate(input.code())); }
    public record EventIds(@NotNull @Size(max=500) List<@NotBlank @Size(max=64) String> eventIds) {}
    @PostMapping("/internal/reports") public Map<String,Object> reports(@Valid @RequestBody EventIds input) {
        if(input.eventIds().isEmpty()) return map("bookings",List.of(),"tickets",List.of());
        String placeholders=String.join(",",Collections.nCopies(input.eventIds().size(),"?"));Object[] args=input.eventIds().toArray();
        return map("bookings",db.jdbc.queryForList("SELECT * FROM bookings WHERE eventId IN ("+placeholders+") ORDER BY createdAt DESC",args).stream().map(bookings::view).toList(),"tickets",db.jdbc.queryForList("SELECT t.id,t.bookingId,t.eventId,t.ticketNumber,b.attendeeName,b.attendeeEmail FROM tickets t JOIN bookings b ON b.id=t.bookingId WHERE t.eventId IN ("+placeholders+") AND b.status='paid' ORDER BY t.createdAt DESC",args));
    }
}
