package io.evently.payments;

import io.evently.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import static io.evently.common.Data.*;

@RestController
public class PaymentController {
    private final Db db;private final ServiceClient client;private final Locks locks;private final Outbox outbox;private final TransactionTemplate transactions;
    public PaymentController(Db db,ServiceClient client,Locks locks,Outbox outbox,TransactionTemplate transactions) { this.db=db;this.client=client;this.locks=locks;this.outbox=outbox;this.transactions=transactions; }
    public record Checkout(@NotBlank @Pattern(regexp="[a-fA-F0-9-]{36}") String bookingId,@NotBlank @Pattern(regexp="upi|card|netbanking|free") String method,@Pattern(regexp="success|decline") String outcome) {}
    @PostMapping("/api/payments/checkout") public Map<String,Object> checkout(@Valid @RequestBody Checkout input) {
        var user=CurrentUser.require();
        synchronized(locks.forKey(input.bookingId())) {
            var booking=nested(client.get("ticket","/internal/bookings/"+input.bookingId()),"booking");
            if(!text(booking,"userId").equals(user.id())) throw new ApiException(403,"This booking belongs to another account.");
            var existing=db.optional("SELECT * FROM payments WHERE bookingId=?",input.bookingId());
            if(existing!=null && text(existing,"status").equals("succeeded")) return result(existing,booking);
            if(text(booking,"status").equals("paid")) {
                if(existing!=null && text(existing,"id").equals(text(booking,"paymentId"))) { complete(existing);return result(payment(input.bookingId()),booking); }
                throw new ApiException(409,"This booking is already confirmed.");
            }
            boolean recovering=existing!=null && text(existing,"status").equals("processing");
            if(!text(booking,"status").equals("pending") && !(recovering && text(booking,"status").equals("expired"))) throw new ApiException(409,"Your reservation expired or was cancelled. Please book again.");
            long total=amount(booking,"totalCents");
            if(input.method().equals("free") && total>0) throw new ApiException(400,"Select a sandbox payment method for this booking.");
            if("decline".equals(input.outcome()) && !recovering && total>0) throw new ApiException(402,"Sandbox payment declined. No money was charged. Try a successful simulation.","PAYMENT_DECLINED");
            String paymentId=existing==null?id():text(existing,"id");
            if(existing==null) db.jdbc.update("INSERT INTO payments (id,bookingId,userId,amountCents,currency,method,status,createdAt) VALUES (?,?,?,?,'INR',?,'processing',?)",paymentId,input.bookingId(),user.id(),total,total==0?"free":input.method(),now());
            else db.jdbc.update("UPDATE payments SET status='processing',method=? WHERE id=?",input.method(),paymentId);
            try {
                var finalized=nested(client.post("ticket","/internal/bookings/"+input.bookingId()+"/finalize",map("paymentId",paymentId)),"booking");
                complete(payment(input.bookingId())); return result(payment(input.bookingId()),finalized);
            } catch(ApiException error) {
                if(error.status()<500) db.jdbc.update("UPDATE payments SET status='failed' WHERE id=?",paymentId);throw error;
            }
        }
    }
    private Map<String,Object> payment(String bookingId) { return db.one("SELECT * FROM payments WHERE bookingId=?",bookingId); }
    private void complete(Map<String,Object> payment) {
        transactions.executeWithoutResult(status->{
            int changed=db.jdbc.update("UPDATE payments SET status='succeeded',completedAt=? WHERE id=? AND status<>'succeeded'",now(),payment.get("id"));
            if(changed>0) outbox.add(Infrastructure.PAYMENT_SUCCEEDED,text(payment,"id"),text(payment,"userId"),map("bookingId",payment.get("bookingId"),"amountCents",payment.get("amountCents"),"currency","INR","mode","sandbox"));
        });
    }
    private Map<String,Object> result(Map<String,Object> payment,Map<String,Object> booking) { return map("payment",payment,"booking",booking,"mode","sandbox","message","Simulated payment only. No real money was charged."); }
    @GetMapping("/api/payments") public Map<String,Object> list() { return map("payments",db.jdbc.queryForList("SELECT * FROM payments WHERE userId=? ORDER BY createdAt DESC",CurrentUser.require().id()),"mode","sandbox"); }
}
