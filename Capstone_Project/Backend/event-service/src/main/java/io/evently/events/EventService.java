package io.evently.events;

import io.evently.common.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import static io.evently.common.Data.*;

@Service
public class EventService {
    private final Db db; private final Outbox outbox;
    public EventService(Db db,Outbox outbox) { this.db=db;this.outbox=outbox; }
    public Map<String,Object> event(String id) {
        var event=db.one("SELECT e.*,c.name AS categoryName,c.color AS categoryColor FROM events e JOIN categories c ON c.id=e.categoryId WHERE e.id=?",id);
        var counts=db.one("SELECT COALESCE(SUM(CASE WHEN status='confirmed' THEN quantity ELSE 0 END),0) AS sold,COALESCE(SUM(CASE WHEN status='reserved' AND expiresAt>? THEN quantity ELSE 0 END),0) AS reserved FROM reservations WHERE eventId=?",now(),id);
        event.put("sold",number(counts,"sold")); event.put("reserved",number(counts,"reserved"));
        event.put("available",Math.max(0,number(event,"capacity")-number(counts,"sold")-number(counts,"reserved")));
        event.put("featured",Boolean.TRUE.equals(event.get("featured")) || "1".equals(Objects.toString(event.get("featured")))); return event;
    }
    public void validate(EventInput input) { Rules.dates(input.startsAt(),input.endsAt(),input.timezone()); if(db.count("SELECT COUNT(*) FROM categories WHERE id=?",input.categoryId())==0) throw new ApiException(400,"Choose an existing event category."); }
    @Transactional public Map<String,Object> create(EventInput input,CurrentUser user) {
        validate(input); String id=id();
        db.jdbc.update("INSERT INTO events (id,title,summary,description,categoryId,organizerId,organizerName,location,venue,address,startsAt,endsAt,timezone,priceCents,capacity,image,status,featured,createdAt) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,FALSE,?)",id,input.title().trim(),input.summary().trim(),input.description().trim(),input.categoryId(),user.id(),user.name(),input.location().trim(),input.venue().trim(),input.address().trim(),iso(Instant.parse(input.startsAt())),iso(Instant.parse(input.endsAt())),input.timezone(),input.priceCents(),input.capacity(),input.image(),input.status(),now());
        outbox.add(Infrastructure.EVENT_CREATED,id,user.id(),map("title",input.title(),"status",input.status())); return event(id);
    }
    @Transactional public Map<String,Object> update(String id,EventInput input,CurrentUser user) {
        db.one("SELECT id FROM events WHERE id=? FOR UPDATE",id);
        var before=event(id); user.owns(text(before,"organizerId")); validate(input);
        if(text(before,"status").equals("cancelled")) throw new ApiException(409,"A cancelled event cannot be edited.");
        int sold=number(before,"sold"),held=number(before,"reserved");
        if(input.capacity()<sold+held) throw new ApiException(409,"Capacity cannot be below sold and reserved tickets.");
        if(sold+held>0 && (input.priceCents()!=amount(before,"priceCents") || !input.status().equals("published"))) throw new ApiException(409,"Events with bookings must keep their price and remain published.");
        String start=iso(Instant.parse(input.startsAt())),end=iso(Instant.parse(input.endsAt()));
        if(sold>0 && (!start.equals(text(before,"startsAt")) || !end.equals(text(before,"endsAt")) || !input.venue().equals(text(before,"venue")) || !input.location().equals(text(before,"location")) || !input.address().equals(text(before,"address")) || !input.timezone().equals(text(before,"timezone")))) throw new ApiException(409,"Date, time, and venue cannot change after tickets are sold.");
        db.jdbc.update("UPDATE events SET title=?,summary=?,description=?,categoryId=?,location=?,venue=?,address=?,startsAt=?,endsAt=?,timezone=?,priceCents=?,capacity=?,image=?,status=? WHERE id=?",input.title().trim(),input.summary().trim(),input.description().trim(),input.categoryId(),input.location().trim(),input.venue().trim(),input.address().trim(),start,end,input.timezone(),input.priceCents(),input.capacity(),input.image(),input.status(),id); return event(id);
    }
    @Transactional public void cancel(String id,CurrentUser user) {
        db.one("SELECT id FROM events WHERE id=? FOR UPDATE",id); var event=event(id); user.owns(text(event,"organizerId"));
        if(number(event,"sold")+number(event,"reserved")>0) throw new ApiException(409,"Events with sold or reserved tickets cannot be cancelled.");
        db.jdbc.update("UPDATE events SET status='cancelled' WHERE id=?",id);
    }
    @Transactional public Map<String,Object> reserve(String bookingId,String eventId,int quantity) {
        // The locked event row serializes all capacity changes, including concurrent JVMs.
        db.one("SELECT id FROM events WHERE id=? FOR UPDATE",eventId);
        var existing=db.optional("SELECT * FROM reservations WHERE bookingId=?",bookingId);
        if(existing!=null) {
            if(!text(existing,"eventId").equals(eventId) || number(existing,"quantity")!=quantity || text(existing,"status").equals("released") || (text(existing,"status").equals("reserved") && text(existing,"expiresAt").compareTo(now())<=0)) throw new ApiException(409,"This reservation expired or conflicts with an existing request.");
            return map("event",event(eventId),"expiresAt",existing.get("expiresAt"));
        }
        var event=event(eventId);
        if(!text(event,"status").equals("published") || !Instant.parse(text(event,"startsAt")).isAfter(Instant.now())) throw new ApiException(409,"This event is not accepting bookings.");
        if(number(event,"available")<quantity) throw new ApiException(409,"Only "+number(event,"available")+" tickets are currently available.","SOLD_OUT");
        Instant deadline=Instant.now().plus(Duration.ofMinutes(15)),start=Instant.parse(text(event,"startsAt"));
        String expires=iso(deadline.isBefore(start)?deadline:start);
        db.jdbc.update("INSERT INTO reservations (bookingId,eventId,quantity,status,expiresAt) VALUES (?,?,?,'reserved',?)",bookingId,eventId,quantity,expires); return map("event",event,"expiresAt",expires);
    }
    @Transactional public void confirm(String bookingId) {
        var hint=db.one("SELECT eventId FROM reservations WHERE bookingId=?",bookingId);
        db.one("SELECT id FROM events WHERE id=? FOR UPDATE",hint.get("eventId"));
        var row=db.one("SELECT * FROM reservations WHERE bookingId=? FOR UPDATE",bookingId);
        if(text(row,"status").equals("confirmed")) return;
        if(!text(row,"status").equals("reserved") || text(row,"expiresAt").compareTo(now())<=0) throw new ApiException(409,"Your reservation expired. Please book again.","RESERVATION_EXPIRED");
        db.jdbc.update("UPDATE reservations SET status='confirmed' WHERE bookingId=?",bookingId);
    }
    @Transactional public void release(String bookingId) {
        var hint=db.optional("SELECT eventId FROM reservations WHERE bookingId=?",bookingId); if(hint==null) return;
        db.one("SELECT id FROM events WHERE id=? FOR UPDATE",hint.get("eventId"));
        var row=db.one("SELECT * FROM reservations WHERE bookingId=? FOR UPDATE",bookingId);
        if(text(row,"status").equals("confirmed")) throw new ApiException(409,"Confirmed tickets cannot be released.");
        db.jdbc.update("UPDATE reservations SET status='released' WHERE bookingId=?",bookingId);
    }
}
