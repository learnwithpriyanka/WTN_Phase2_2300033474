package io.evently.notifications;

import io.evently.common.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.backoff.FixedBackOff;
import static io.evently.common.Data.*;

@Component
public class NotificationConsumer {
    private final Db db;private final Data data;
    public NotificationConsumer(Db db,Data data) { this.db=db;this.data=data; }
    @KafkaListener(topics={Infrastructure.REGISTERED,Infrastructure.EVENT_CREATED,Infrastructure.BOOKING_CONFIRMED,Infrastructure.PAYMENT_SUCCEEDED,Infrastructure.ATTENDEE_CHECKED_IN})
    @Transactional
    public void receive(String json) {
        var event=data.object(json);var payload=nested(event,"data");String type=text(event,"type");String title,message,link,kind;
        switch(type) {
            case Infrastructure.REGISTERED -> { title="Welcome to Evently!";message="Your next great experience is waiting. Find your people and make a little room for possibility.";link="/discover";kind="welcome"; }
            case Infrastructure.EVENT_CREATED -> { title="An idea, brought to life.";message=text(payload,"title")+" is "+text(payload,"status")+". Your organizer workspace has all the little details.";link="/organizer";kind="event"; }
            case Infrastructure.BOOKING_CONFIRMED -> { title="You’re on the list!";message="Your "+text(payload,"quantity")+" QR entry pass(es) for "+text(payload,"title")+" are ready in My tickets.";link="/tickets/"+text(payload,"bookingId");kind="booking"; }
            case Infrastructure.PAYMENT_SUCCEEDED -> { title="Sandbox payment confirmed.";message="Your simulated payment was successful. No real money was charged.";link="/tickets/"+text(payload,"bookingId");kind="payment"; }
            case Infrastructure.ATTENDEE_CHECKED_IN -> { title="You’re here. Let the good times begin.";message="Your entry to "+text(payload,"title")+" has been checked in. Enjoy the experience!";link="/tickets";kind="checkin"; }
            default -> { return; }
        }
        // Kafka is at-least-once; the unique eventId makes replay safe.
        db.jdbc.update("INSERT IGNORE INTO notifications (id,userId,title,message,type,link,isRead,createdAt,eventId) VALUES (?,?,?,?,?,?,FALSE,?,?)",id(),event.get("userId"),title,message,kind,link,now(),event.get("id"));
    }
    @Configuration static class RetryConfiguration {
        @Bean DefaultErrorHandler kafkaErrors() { return new DefaultErrorHandler(new FixedBackOff(1000,Long.MAX_VALUE)); }
    }
}
