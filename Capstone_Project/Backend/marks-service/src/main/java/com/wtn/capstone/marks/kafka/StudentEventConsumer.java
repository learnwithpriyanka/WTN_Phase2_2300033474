package com.wtn.capstone.marks.kafka;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
/** Consumes student registration events published by student-service.
 *  If Kafka is not running this listener simply stays idle; REST APIs keep working. */
@Component
public class StudentEventConsumer {
    private static final Logger log=LoggerFactory.getLogger(StudentEventConsumer.class);
    @KafkaListener(topics="student-events",groupId="marks-service")
    public void consumeStudentEvent(String event) {
        log.info("Received student event in marks-service: {}",event);
        // A marks placeholder / notification can be created here for the new student.
    }
}
