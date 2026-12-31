package com.wtn.capstone.student.controller;
import com.wtn.capstone.student.model.Student; import com.wtn.capstone.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page; import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List; import java.util.Map;
@RestController @RequestMapping("/api/students") @Tag(name="Students")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service){ this.service=service; }
    @Operation(summary="Get all students (paginated, sortable)")
    @GetMapping public Page<Student> getAll(Pageable pageable){ return service.getAll(pageable); }
    @Operation(summary="Get student by id")
    @GetMapping("/{id}") public Student getById(@PathVariable Long id){ return service.getById(id); }
    @Operation(summary="Search students by name")
    @GetMapping("/search") public List<Student> search(@RequestParam String name){
        return service.searchByName(name); }
    @Operation(summary="Get students by department")
    @GetMapping("/department/{department}")
    public List<Student> byDepartment(@PathVariable String department){
        return service.getByDepartment(department); }
    @Operation(summary="Course summary via course-service (circuit breaker protected)")
    @GetMapping("/{id}/course-summary")
    public Map<String,Object> courseSummary(@PathVariable Long id){ return service.courseSummary(id); }
    @Operation(summary="Register a new student")
    @PostMapping public ResponseEntity<Student> create(@Valid @RequestBody Student student){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(student)); }
    @Operation(summary="Update a student")
    @PutMapping("/{id}") public Student update(@PathVariable Long id,
            @Valid @RequestBody Student student){ return service.update(id,student); }
    @Operation(summary="Delete a student (Admin only)")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id); return ResponseEntity.noContent().build(); }
}
