package io.evently.events;

import io.evently.common.*;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.junit.jupiter.*;
import org.testcontainers.utility.DockerImageName;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static io.evently.common.Data.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"app.seed-demo=false","app.outbox-delay=60000"})
@Testcontainers(disabledWithoutDocker=true)
class EventInventoryIT {
    @Container static final MySQLContainer<?> MYSQL=new MySQLContainer<>("mysql:8.4").withDatabaseName("evently_events").withUsername("evently_event").withPassword("evently_integration_password");
    @Container static final KafkaContainer KAFKA=new KafkaContainer(DockerImageName.parse("apache/kafka:3.9.1"));
    @DynamicPropertySource static void properties(DynamicPropertyRegistry properties) { properties.add("spring.datasource.url",MYSQL::getJdbcUrl);properties.add("spring.datasource.username",MYSQL::getUsername);properties.add("spring.datasource.password",MYSQL::getPassword);properties.add("spring.kafka.bootstrap-servers",KAFKA::getBootstrapServers); }
    @Autowired EventService events;@Autowired JdbcTemplate jdbc;@Autowired Outbox outbox;@Autowired Data data;
    private String event(int capacity) {
        String category=id();jdbc.update("INSERT INTO categories VALUES (?,?,?)",category,"Test "+category.substring(0,8),"#7856ef");
        var input=new EventInput("Technical Conference","A conference for curious students.","A welcoming conference with technical sessions, new ideas, and plenty of room for questions.",category,"Bengaluru","Conference Hall","123 Community Road",iso(Instant.now().plusSeconds(86400)),iso(Instant.now().plusSeconds(100000)),"Asia/Kolkata",100000,capacity,"conference","published");
        return text(events.create(input,new CurrentUser("organizer-test","Organizer","organizer@example.com","organizer")),"id");
    }
    @Test void mysqlLocksPreventConcurrentOverselling() throws Exception {
        String event=event(1);
        try(var executor=Executors.newVirtualThreadPerTaskExecutor()) {
            var tasks=List.<Callable<Boolean>>of(()->attempt(event),()->attempt(event));
            int successes=0;for(var future:executor.invokeAll(tasks)) if(future.get()) successes++;
            assertEquals(1,successes);assertEquals(0,number(events.event(event),"available"));
        }
    }
    private boolean attempt(String event) { try { events.reserve(id(),event,1);return true; } catch(ApiException error) { assertEquals(409,error.status());return false; } }
    @Test void confirmsOnceAndRejectsAnExpiredHold() {
        String event=event(3),booking=id();events.reserve(booking,event,2);events.confirm(booking);events.confirm(booking);
        assertEquals(2,number(events.event(event),"sold"));assertThrows(ApiException.class,()->events.release(booking));
        String expiring=id();events.reserve(expiring,event,1);jdbc.update("UPDATE reservations SET expiresAt=? WHERE bookingId=?","2000-01-01T00:00:00.000Z",expiring);
        assertThrows(ApiException.class,()->events.confirm(expiring));assertEquals(1,number(events.event(event),"available"));
    }
    @Test void publishesCommittedMysqlOutboxToRealKafka() {
        String event=event(5);outbox.deliver();
        var properties=new Properties();properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,KAFKA.getBootstrapServers());properties.put(ConsumerConfig.GROUP_ID_CONFIG,"test-"+id());properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,StringDeserializer.class);properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,StringDeserializer.class);
        boolean found=false;
        try(var consumer=new KafkaConsumer<String,String>(properties)) {
            consumer.subscribe(List.of(Infrastructure.EVENT_CREATED));Instant end=Instant.now().plusSeconds(20);
            while(!found && Instant.now().isBefore(end)) for(var record:consumer.poll(Duration.ofSeconds(1))) if(text(data.object(record.value()),"aggregateId").equals(event)) found=true;
        }
        assertTrue(found,"The committed event must be published to the Kafka topic.");
    }
}
