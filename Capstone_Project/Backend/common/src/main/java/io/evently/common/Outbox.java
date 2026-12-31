package io.evently.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import static io.evently.common.Data.*;

@Component
public class Outbox {
    private static final Logger log=LoggerFactory.getLogger(Outbox.class);
    private final JdbcTemplate jdbc; private final KafkaTemplate<String,String> kafka; private final Data data;
    public Outbox(JdbcTemplate jdbc,KafkaTemplate<String,String> kafka,Data data) { this.jdbc=jdbc;this.kafka=kafka;this.data=data; }
    // Call from the same MySQL transaction as the business change.
    public void add(String topic,String aggregateId,String userId,Map<String,Object> payload) {
        String id=id(); String at=now();
        var event=map("id",id,"type",topic,"aggregateId",aggregateId,"userId",userId,"occurredAt",at,"data",payload);
        jdbc.update("INSERT INTO event_outbox (id,topic,eventKey,payload,createdAt) VALUES (?,?,?,?,?)",id,topic,aggregateId,data.json(event),at);
    }
    @Scheduled(fixedDelayString="${app.outbox-delay:3000}")
    public void deliver() {
        for(var row:jdbc.queryForList("SELECT * FROM event_outbox WHERE delivered=FALSE ORDER BY createdAt LIMIT 25")) {
            try {
                kafka.send(text(row,"topic"),text(row,"eventKey"),text(row,"payload")).get(8,TimeUnit.SECONDS);
                jdbc.update("UPDATE event_outbox SET delivered=TRUE WHERE id=?",row.get("id"));
            } catch(Exception error) { log.warn("Kafka delivery pending; durable outbox will retry: {}",error.getMessage()); break; }
        }
    }
}
