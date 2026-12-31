package com.wtn.capstone.course.controller;
import com.wtn.capstone.course.model.Course; import com.wtn.capstone.course.service.CourseService;
import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/courses") @Tag(name="Courses")
public class CourseController {
    private final CourseService service;
    public CourseController(CourseService service){ this.service=service; }
    @Operation(summary="Get all courses") @GetMapping
    public List<Course> getAll(){ return service.getAll(); }
    @Operation(summary="Get course by id") @GetMapping("/{id}")
    public Course getById(@PathVariable Long id){ return service.getById(id); }
    @Operation(summary="Search courses by name") @GetMapping("/search")
    public List<Course> search(@RequestParam String name){ return service.search(name); }
    @Operation(summary="Create a course") @PostMapping
    public ResponseEntity<Course> create(@Valid @RequestBody Course course){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(course)); }
    @Operation(summary="Update a course") @PutMapping("/{id}")
    public Course update(@PathVariable Long id,@Valid @RequestBody Course course){
        return service.update(id,course); }
    @Operation(summary="Delete a course") @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id); return ResponseEntity.noContent().build(); }
}
