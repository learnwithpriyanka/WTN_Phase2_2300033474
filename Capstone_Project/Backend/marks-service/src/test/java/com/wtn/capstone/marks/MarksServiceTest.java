package com.wtn.capstone.marks;
import com.wtn.capstone.marks.exception.MarksNotFoundException;
import com.wtn.capstone.marks.model.Marks; import com.wtn.capstone.marks.repository.MarksRepository;
import com.wtn.capstone.marks.service.MarksService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks; import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List; import java.util.Map; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class MarksServiceTest {
    @Mock MarksRepository repository; @InjectMocks MarksService service;
    @Test void gradeCalculation(){
        assertEquals("A",Marks.calculateGrade(95));
        assertEquals("F",Marks.calculateGrade(30));
    }
    @Test void createMarksSetsGrade(){
        Marks m=new Marks(1L,1L,88);
        when(repository.save(m)).thenReturn(m);
        assertEquals("B",service.create(m).getGrade());
    }
    @Test void resultOfStudent(){
        when(repository.findByStudentId(1L)).thenReturn(List.of(new Marks(1L,1L,90),new Marks(1L,2L,80)));
        when(repository.averageMarksOfStudent(1L)).thenReturn(85.0);
        Map<String,Object> result=service.resultOfStudent(1L);
        assertEquals("PASS",result.get("result"));
        assertEquals("B",result.get("overallGrade"));
    }
    @Test void marksNotFound(){
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(MarksNotFoundException.class,()->service.getById(9L));
    }
}
