package io.evently.notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.evently.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static io.evently.common.Data.*;

class NotificationConsumerTest {
    @Test void convertsKafkaBookingConfirmationIntoDeduplicatedNotification() {
        var jdbc=mock(JdbcTemplate.class);var data=new Data(new ObjectMapper());var consumer=new NotificationConsumer(new Db(jdbc),data);
        String event=data.json(map("id","event-id","userId","student-id","type",Infrastructure.BOOKING_CONFIRMED,"data",map("title","Technical Conference","quantity",2,"bookingId","booking-id")));
        consumer.receive(event);
        verify(jdbc).update(startsWith("INSERT IGNORE INTO notifications"),any(),eq("student-id"),eq("You’re on the list!"),contains("Technical Conference"),eq("booking"),eq("/tickets/booking-id"),any(),eq("event-id"));
    }
}
