package com.wtn.capstone.student.repository;
import com.wtn.capstone.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List; import java.util.Optional;
public interface StudentRepository extends JpaRepository<Student,Long> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentNameContainingIgnoreCase(String studentName);
    List<Student> findByMarksGreaterThan(double marks);
    Optional<Student> findByEmail(String email);
    boolean existsByEmail(String email);
    @Query("SELECT s FROM Student s WHERE s.department = :dept AND s.marks >= :min ORDER BY s.marks DESC")
    List<Student> findToppersByDepartment(@Param("dept") String dept,@Param("min") double min);
}
