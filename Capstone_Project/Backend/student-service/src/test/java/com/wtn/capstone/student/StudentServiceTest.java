package com.wtn.capstone.student;
import com.wtn.capstone.student.client.CourseClient;
import com.wtn.capstone.student.exception.StudentNotFoundException;
import com.wtn.capstone.student.kafka.StudentEventProducer;
import com.wtn.capstone.student.model.Student;
import com.wtn.capstone.student.repository.StudentRepository;
import com.wtn.capstone.student.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks; import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List; import java.util.Map; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository;
    @Mock StudentEventProducer eventProducer;
    @Mock CourseClient courseClient;
    @InjectMocks StudentService service;
    @Test void createStudentPublishesEvent(){
        Student s=new Student("Priyanka","CSE","priyanka@mail.com",92);
        when(repository.existsByEmail(s.getEmail())).thenReturn(false);
        when(repository.save(s)).thenReturn(s);
        assertEquals(92,service.create(s).getMarks());
        verify(eventProducer).publishStudentRegistered(s);
    }
    @Test void duplicateEmailRejected(){
        Student s=new Student("Priyanka","CSE","priyanka@mail.com",92);
        when(repository.existsByEmail(s.getEmail())).thenReturn(true);
        assertThrows(IllegalArgumentException.class,()->service.create(s));
    }
    @Test void getStudentById(){
        Student s=new Student("Ravi","ECE","ravi@mail.com",80);
        when(repository.findById(1L)).thenReturn(Optional.of(s));
        assertEquals("Ravi",service.getById(1L).getStudentName());
    }
    @Test void studentNotFound(){
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class,()->service.getById(99L));
    }
    @Test void deleteStudent(){
        when(repository.existsById(1L)).thenReturn(true);
        service.delete(1L); verify(repository).deleteById(1L);
    }
    @Test void courseSummaryFallback(){
        Map<String,Object> result=service.courseSummaryFallback(1L,new RuntimeException("down"));
        assertEquals("fallback",result.get("source"));
    }
}
