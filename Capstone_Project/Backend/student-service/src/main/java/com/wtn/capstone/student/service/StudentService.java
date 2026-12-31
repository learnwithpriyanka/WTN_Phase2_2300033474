package com.wtn.capstone.student.service;
import com.wtn.capstone.student.client.CourseClient;
import com.wtn.capstone.student.exception.StudentNotFoundException;
import com.wtn.capstone.student.kafka.StudentEventProducer;
import com.wtn.capstone.student.model.Student;
import com.wtn.capstone.student.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.data.domain.Page; import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List; import java.util.Map;
@Service
public class StudentService {
    private final StudentRepository repository;
    private final StudentEventProducer eventProducer;
    private final CourseClient courseClient;
    public StudentService(StudentRepository repository,StudentEventProducer eventProducer,
                          CourseClient courseClient){
        this.repository=repository;this.eventProducer=eventProducer;this.courseClient=courseClient;}
    public List<Student> getAll(){ return repository.findAll(); }
    public Page<Student> getAll(Pageable pageable){ return repository.findAll(pageable); }
    public Student getById(Long id){
        return repository.findById(id).orElseThrow(()->new StudentNotFoundException(id)); }
    public List<Student> searchByName(String name){
        return repository.findByStudentNameContainingIgnoreCase(name); }
    public List<Student> getByDepartment(String department){
        return repository.findByDepartment(department); }
    public Student create(Student student){
        if (repository.existsByEmail(student.getEmail()))
            throw new IllegalArgumentException("Student already exists with email: "+student.getEmail());
        Student saved=repository.save(student);
        eventProducer.publishStudentRegistered(saved);
        return saved;
    }
    public Student update(Long id,Student updated){
        Student existing=getById(id);
        existing.setStudentName(updated.getStudentName());
        existing.setDepartment(updated.getDepartment());
        existing.setEmail(updated.getEmail());
        existing.setMarks(updated.getMarks());
        return repository.save(existing);
    }
    public void delete(Long id){
        if (!repository.existsById(id)) throw new StudentNotFoundException(id);
        repository.deleteById(id);
    }
    /** Service-to-service call protected by Resilience4J circuit breaker. */
    @CircuitBreaker(name="courseService",fallbackMethod="courseSummaryFallback")
    public Map<String,Object> courseSummary(Long studentId){
        Student student=getById(studentId);
        return Map.of("studentId",student.getStudentId(),"studentName",student.getStudentName(),
                      "department",student.getDepartment(),"courses",courseClient.getAllCourses(),
                      "source","course-service");
    }
    public Map<String,Object> courseSummaryFallback(Long studentId,Throwable ex){
        return Map.of("studentId",studentId,"source","fallback","courses",List.of(),
            "message","Course service is temporarily unavailable, please try again later");
    }
}
