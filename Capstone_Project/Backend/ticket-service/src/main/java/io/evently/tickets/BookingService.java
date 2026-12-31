package io.evently.tickets;

import io.evently.common.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;
import java.util.*;
import static io.evently.common.Data.*;

@Service
public class BookingService {
    private final Db db;private final Data data;private final ServiceClient client;private final TransactionTemplate transactions;private final QrTickets qr;private final Outbox outbox;private final Locks locks;
    public BookingService(Db db,Data data,ServiceClient client,TransactionTemplate transactions,QrTickets qr,Outbox outbox,Locks locks) { this.db=db;this.data=data;this.client=client;this.transactions=transactions;this.qr=qr;this.outbox=outbox;this.locks=locks; }
    public Map<String,Object> stored(String id) { return db.one("SELECT * FROM bookings WHERE id=?",id); }
    public Map<String,Object> view(Map<String,Object> row) {
        var result=new LinkedHashMap<>(row); result.remove("idempotencyKey");result.remove("eventSnapshot");result.put("event",data.object(text(row,"eventSnapshot")));
        if(text(row,"status").equals("pending") && !Instant.parse(text(row,"expiresAt")).isAfter(Instant.now())) result.put("status","expired"); return result;
    }
    public Map<String,Object> create(TicketController.Book input,CurrentUser user) {
        synchronized(locks.forKey(user.id()+input.idempotencyKey())) {
            var existing=db.optional("SELECT * FROM bookings WHERE userId=? AND idempotencyKey=?",user.id(),input.idempotencyKey());
            if(existing!=null) { sameRequest(existing,input);return view(existing); }
            String id=id();
            var reservation=client.post("event","/internal/reservations",map("bookingId",id,"eventId",input.eventId(),"quantity",input.quantity()));
            var event=nested(reservation,"event"); long price=amount(event,"priceCents"),fee=Rules.fee(price*input.quantity());
            try {
                transactions.executeWithoutResult(status->db.jdbc.update("INSERT INTO bookings (id,userId,eventId,quantity,unitPriceCents,feeCents,totalCents,status,expiresAt,createdAt,attendeeName,attendeeEmail,eventSnapshot,idempotencyKey) VALUES (?,?,?,?,?,?,?,'pending',?,?,?,?,?,?)",id,user.id(),input.eventId(),input.quantity(),price,fee,price*input.quantity()+fee,reservation.get("expiresAt"),now(),input.attendeeName().trim(),input.attendeeEmail().trim().toLowerCase(Locale.ROOT),data.json(event),input.idempotencyKey()));
            } catch(RuntimeException error) {
                try { client.post("event","/internal/reservations/"+id+"/release",map()); } catch(Exception ignored) { /* Uncommitted holds expire automatically. */ }
                var raced=db.optional("SELECT * FROM bookings WHERE userId=? AND idempotencyKey=?",user.id(),input.idempotencyKey());
                if(raced!=null) { sameRequest(raced,input);return view(raced); } throw error;
            }
            return view(stored(id));
        }
    }
    private void sameRequest(Map<String,Object> existing,TicketController.Book input) {
        if(!text(existing,"eventId").equals(input.eventId()) || number(existing,"quantity")!=input.quantity() || !text(existing,"attendeeName").equals(input.attendeeName().trim()) || !text(existing,"attendeeEmail").equalsIgnoreCase(input.attendeeEmail().trim())) throw new ApiException(409,"This booking request was already used with different details.");
    }
    @Transactional public Map<String,Object> finalizeBooking(String id,String paymentId) {
        var booking=db.one("SELECT * FROM bookings WHERE id=? FOR UPDATE",id);
        if(text(booking,"status").equals("paid")) { if(!text(booking,"paymentId").equals(paymentId)) throw new ApiException(409,"Booking already has another payment.");return view(booking); }
        if(!text(booking,"status").equals("pending")) throw new ApiException(409,"This booking is no longer available.");
        // EventService confirms idempotently. A network/crash retry can finish a previously committed reservation.
        client.post("event","/internal/reservations/"+id+"/confirm",map()); String at=now();
        db.jdbc.update("UPDATE bookings SET status='paid',paidAt=?,paymentId=? WHERE id=?",at,paymentId,id);
        for(int index=1;index<=number(booking,"quantity");index++) {
            String ticketId=id();String number="EV-"+ticketId.substring(0,12).replace("-","").toUpperCase(Locale.ROOT)+"-"+index;
            db.jdbc.update("INSERT INTO tickets (id,bookingId,userId,eventId,code,ticketNumber,createdAt) VALUES (?,?,?,?,?,?,?)",ticketId,id,booking.get("userId"),booking.get("eventId"),qr.newCode(),number,at);
        }
        var event=data.object(text(booking,"eventSnapshot"));
        outbox.add(Infrastructure.BOOKING_CONFIRMED,id,text(booking,"userId"),map("bookingId",id,"eventId",booking.get("eventId"),"title",event.get("title"),"quantity",booking.get("quantity"),"attendeeName",booking.get("attendeeName")));
        return view(stored(id));
    }
    @Transactional public void cancel(String id,CurrentUser user) {
        var booking=db.one("SELECT * FROM bookings WHERE id=? FOR UPDATE",id); owns(booking,user);
        if(text(booking,"status").equals("paid")) throw new ApiException(409,"Confirmed sandbox tickets cannot be cancelled or refunded.");
        if(text(booking,"status").equals("cancelled")) return;
        client.post("event","/internal/reservations/"+id+"/release",map());db.jdbc.update("UPDATE bookings SET status='cancelled' WHERE id=?",id);
    }
    public void owns(Map<String,Object> booking,CurrentUser user) { if(!text(booking,"userId").equals(user.id())) throw new ApiException(403,"This booking belongs to another account."); }
    public List<Map<String,Object>> tickets(String bookingId) {
        return db.jdbc.queryForList("SELECT * FROM tickets WHERE bookingId=? ORDER BY ticketNumber",bookingId).stream().map(row->{var result=new LinkedHashMap<>(row);result.put("qrCode",qr.image(text(row,"code")));return (Map<String,Object>)result;}).toList();
    }
    public Map<String,Object> validate(String value) {
        String code=value.trim().replaceFirst("(?i)^EVENTLY:","");
        var ticket=db.optional("SELECT t.id,t.bookingId,t.userId,t.eventId,t.ticketNumber,t.createdAt,b.attendeeName,b.attendeeEmail,b.eventSnapshot,b.status AS bookingStatus FROM tickets t JOIN bookings b ON b.id=t.bookingId WHERE t.code=? OR t.ticketNumber=?",code,code.toUpperCase(Locale.ROOT));
        if(ticket==null || !text(ticket,"bookingStatus").equals("paid")) throw new ApiException(404,"Invalid ticket. No confirmed entry pass was found.","INVALID_TICKET");
        ticket.put("event",data.object(text(ticket,"eventSnapshot")));ticket.remove("eventSnapshot");return ticket;
    }
}
