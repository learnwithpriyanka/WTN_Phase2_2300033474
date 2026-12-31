package com.wtn.lab.day12;
// Producer (student-service)
import org.springframework.kafka.core.KafkaTemplate; import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.KafkaListener; import org.springframework.stereotype.Component;
@Service class StudentEventProducer {
    private final KafkaTemplate<String,String> kafka;
    StudentEventProducer(KafkaTemplate<String,String> kafka){this.kafka=kafka;}
    public void publishRegistration(String json){
        try { kafka.send("student-events", json); }
        catch (Exception ex) { System.out.println("Kafka unavailable, event skipped: "+ex.getMessage()); }
    }
}
// Consumer (marks-service)
@Component class StudentEventConsumer {
    @KafkaListener(topics="student-events", groupId="marks-service")
    public void consume(String event){ System.out.println("Received student event: "+event); }
}
