package com.wtn.capstone.student.kafka;
import com.wtn.capstone.student.model.Student;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
/** Publishes student registration events to the student-events topic.
 *  Graceful when Kafka is absent: failure is logged, registration still succeeds. */
@Service
public class StudentEventProducer {
    private static final Logger log=LoggerFactory.getLogger(StudentEventProducer.class);
    private final KafkaTemplate<String,String> kafkaTemplate;
    public StudentEventProducer(KafkaTemplate<String,String> kafkaTemplate){
        this.kafkaTemplate=kafkaTemplate; }
    public void publishStudentRegistered(Student s) {
        String event="{\"event\":\"STUDENT_REGISTERED\",\"studentId\":"+s.getStudentId()
            +",\"studentName\":\""+s.getStudentName()+"\",\"department\":\""+s.getDepartment()+"\"}";
        try {
            kafkaTemplate.send("student-events",String.valueOf(s.getStudentId()),event)
                .whenComplete((result,ex)->{
                    if (ex!=null) log.warn("Kafka unavailable, event skipped: {}",ex.getMessage());
                    else log.info("Published student event: {}",event);
                });
        } catch (Exception ex) {
            log.warn("Kafka unavailable, event skipped: {}",ex.getMessage());
        }
    }
}
