package io.evently.events;

import io.evently.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class EventController {
    private final Db db;private final EventService events;
    public EventController(Db db,EventService events) { this.db=db;this.events=events; }
    @GetMapping("/api/events") public Map<String,Object> search(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String category,@RequestParam(defaultValue="") String location,@RequestParam(defaultValue="false") boolean free,@RequestParam(defaultValue="all") String date,@RequestParam(defaultValue="date") String sort) {
        if(q.length()>150 || location.length()>100 || category.length()>64 || !Set.of("all","week","month").contains(date) || !Set.of("date","price","popular").contains(sort)) throw new ApiException(400,"Invalid search filters.");
        var args=new ArrayList<Object>(); args.add(now());
        StringBuilder where=new StringBuilder("status='published' AND startsAt>?");
        if(!q.isBlank()) { where.append(" AND (LOCATE(LOWER(?),LOWER(title))>0 OR LOCATE(LOWER(?),LOWER(summary))>0 OR LOCATE(LOWER(?),LOWER(location))>0)");args.add(q);args.add(q);args.add(q); }
        if(!category.isBlank()) { where.append(" AND categoryId=?");args.add(category); }
        if(!location.isBlank()) { where.append(" AND location=?");args.add(location); }
        if(free) where.append(" AND priceCents=0");
        if(!date.equals("all")) { where.append(" AND startsAt<=?");args.add(iso(Instant.now().plus(Duration.ofDays(date.equals("week")?7:30)))); }
        var result=new ArrayList<>(db.jdbc.queryForList("SELECT id FROM events WHERE "+where+" ORDER BY startsAt LIMIT 250",args.toArray()).stream().map(r->events.event(text(r,"id"))).toList());
        if(sort.equals("price")) result.sort(Comparator.comparingLong(e->amount(e,"priceCents")));
        if(sort.equals("popular")) result.sort(Comparator.<Map<String,Object>>comparingInt(e->number(e,"sold")).reversed());
        return map("events",result,"total",result.size(),"locations",db.jdbc.queryForList("SELECT DISTINCT location FROM events WHERE status='published' AND startsAt>? ORDER BY location",String.class,now()));
    }
    @GetMapping("/api/events/managed") public Map<String,Object> managed() {
        var user=CurrentUser.organizer();
        var rows=user.role().equals("admin")?db.jdbc.queryForList("SELECT id FROM events ORDER BY startsAt"):db.jdbc.queryForList("SELECT id FROM events WHERE organizerId=? ORDER BY startsAt",user.id());
        return map("events",rows.stream().map(row->events.event(text(row,"id"))).toList());
    }
    @GetMapping("/api/events/{id}") public Map<String,Object> detail(@PathVariable String id) {
        var event=events.event(id);
        if(!text(event,"status").equals("published")) { var user=CurrentUser.optional();if(user==null) throw new ApiException(404,"This event is not available."); user.owns(text(event,"organizerId")); }
        return map("event",event);
    }
    @PostMapping("/api/events") public ResponseEntity<?> create(@Valid @RequestBody EventInput input) { return ResponseEntity.status(201).body(map("event",events.create(input,CurrentUser.organizer()))); }
    @PutMapping("/api/events/{id}") public Map<String,Object> update(@PathVariable String id,@Valid @RequestBody EventInput input) { return map("event",events.update(id,input,CurrentUser.organizer())); }
    @DeleteMapping("/api/events/{id}") public Map<String,Object> cancel(@PathVariable String id) { events.cancel(id,CurrentUser.organizer());return map("ok",true); }
    @GetMapping("/api/categories") public Map<String,Object> categories() { return map("categories",db.jdbc.queryForList("SELECT c.*,(SELECT COUNT(*) FROM events e WHERE e.categoryId=c.id AND e.status='published' AND e.startsAt>?) AS eventCount FROM categories c ORDER BY c.name",now())); }
    public record Category(@NotBlank @Size(min=2,max=40) String name,@NotBlank @Pattern(regexp="#[a-fA-F0-9]{6}") String color) {}
    @PostMapping("/api/categories") public ResponseEntity<?> category(@Valid @RequestBody Category input) {
        CurrentUser.organizer();String id=id();db.jdbc.update("INSERT INTO categories (id,name,color) VALUES (?,?,?)",id,input.name().trim(),input.color());
        return ResponseEntity.status(201).body(map("category",map("id",id,"name",input.name().trim(),"color",input.color(),"eventCount",0)));
    }
    @DeleteMapping("/api/categories/{id}") public Map<String,Object> deleteCategory(@PathVariable String id) {
        if(!CurrentUser.organizer().role().equals("admin")) throw new ApiException(403,"Only administrators can delete categories.");
        if(db.count("SELECT COUNT(*) FROM events WHERE categoryId=?",id)>0) throw new ApiException(409,"This category is used by an event.");
        if(db.jdbc.update("DELETE FROM categories WHERE id=?",id)==0) throw new ApiException(404,"Category not found."); return map("ok",true);
    }
    public record Reservation(@NotBlank @Pattern(regexp="[a-fA-F0-9-]{36}") String bookingId,@NotBlank String eventId,@Min(1) @Max(5) int quantity) {}
    @GetMapping("/internal/events/{id}") public Map<String,Object> internal(@PathVariable String id) { return map("event",events.event(id)); }
    @PostMapping("/internal/reservations") public ResponseEntity<?> reserve(@Valid @RequestBody Reservation input) { return ResponseEntity.status(201).body(events.reserve(input.bookingId(),input.eventId(),input.quantity())); }
    @PostMapping("/internal/reservations/{id}/confirm") public Map<String,Object> confirm(@PathVariable String id) { events.confirm(id);return map("ok",true); }
    @PostMapping("/internal/reservations/{id}/release") public Map<String,Object> release(@PathVariable String id) { events.release(id);return map("ok",true); }
}
