package com.wtn.capstone.marks.repository;
import com.wtn.capstone.marks.model.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface MarksRepository extends JpaRepository<Marks,Long> {
    List<Marks> findByStudentId(Long studentId);
    List<Marks> findByCourseId(Long courseId);
    @Query("SELECT AVG(m.marksObtained) FROM Marks m WHERE m.studentId = :studentId")
    Double averageMarksOfStudent(@Param("studentId") Long studentId);
}
