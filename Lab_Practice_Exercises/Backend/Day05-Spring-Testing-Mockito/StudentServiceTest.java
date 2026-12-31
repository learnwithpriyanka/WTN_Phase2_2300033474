package com.wtn.lab.day05;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension; import java.util.Optional;
// Student, StudentRepository, StudentService, StudentNotFoundException are the Day 02/04 classes.
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock StudentRepository repository; @InjectMocks StudentService service;
    @Test void createStudent(){ Student s=new Student("Asha","CSE","asha@mail.com",91);
        when(repository.save(s)).thenReturn(s); assertEquals(91,service.create(s).getMarks());
        verify(repository).save(s); }
    @Test void getStudent(){ Student s=new Student("Ravi","ECE","ravi@mail.com",80);
        when(repository.findById(1L)).thenReturn(Optional.of(s));
        assertEquals("Ravi",service.getById(1L).getStudentName()); }
    @Test void studentNotFound(){ when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(StudentNotFoundException.class,()->service.getById(99L)); }
    @Test void deleteStudent(){ when(repository.existsById(1L)).thenReturn(true);
        service.delete(1L); verify(repository).deleteById(1L); }
}
