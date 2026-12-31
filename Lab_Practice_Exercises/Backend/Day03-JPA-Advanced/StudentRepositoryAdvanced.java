package com.wtn.lab.day03;
import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param; import java.util.List;
public interface StudentRepositoryAdvanced extends JpaRepository<Student,Long> {
    Page<Student> findByDepartmentName(String department, Pageable pageable);
    @Query("SELECT s FROM Student s WHERE s.marks >= :min ORDER BY s.marks DESC")
    List<Student> findToppers(@Param("min") double min);
    @Query("SELECT AVG(s.marks) FROM Student s WHERE s.department.name = :dept")
    Double averageMarksByDepartment(@Param("dept") String dept);
}
// Controller usage: repository.findAll(PageRequest.of(page,size,Sort.by("marks").descending()))
