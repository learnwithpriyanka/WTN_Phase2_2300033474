package com.wtn.capstone.course;
import com.wtn.capstone.course.exception.CourseNotFoundException;
import com.wtn.capstone.course.model.Course; import com.wtn.capstone.course.repository.CourseRepository;
import com.wtn.capstone.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks; import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock CourseRepository repository; @InjectMocks CourseService service;
    @Test void createCourse(){
        Course c=new Course("Java Full Stack","CS501","CSE",4,"Dr. Rao");
        when(repository.existsByCourseCode("CS501")).thenReturn(false);
        when(repository.save(c)).thenReturn(c);
        assertEquals("CS501",service.create(c).getCourseCode());
    }
    @Test void courseNotFound(){
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(CourseNotFoundException.class,()->service.getById(9L));
    }
    @Test void deleteCourse(){
        when(repository.existsById(1L)).thenReturn(true);
        service.delete(1L); verify(repository).deleteById(1L);
    }
}
