package io.evently.common;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@Configuration
@EnableScheduling
public class Infrastructure {
    public static final String REGISTERED="evently.user.registered";
    public static final String EVENT_CREATED="evently.event.created";
    public static final String BOOKING_CONFIRMED="evently.booking.confirmed";
    public static final String PAYMENT_SUCCEEDED="evently.payment.succeeded";
    public static final String ATTENDEE_CHECKED_IN="evently.attendee.checked-in";
    @Bean KafkaAdmin.NewTopics domainTopics() {
        return new KafkaAdmin.NewTopics(topic(REGISTERED),topic(EVENT_CREATED),topic(BOOKING_CONFIRMED),topic(PAYMENT_SUCCEEDED),topic(ATTENDEE_CHECKED_IN));
    }
    private NewTopic topic(String name) { return TopicBuilder.name(name).partitions(3).replicas(1).build(); }
    @RestController static class Health {
        @GetMapping("/health") Map<String,Object> health() { return Map.of("status","ok"); }
    }
}
