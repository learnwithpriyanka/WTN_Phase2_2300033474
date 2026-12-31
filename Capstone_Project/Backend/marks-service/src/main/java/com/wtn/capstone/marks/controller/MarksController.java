package com.wtn.capstone.marks.controller;
import com.wtn.capstone.marks.model.Marks; import com.wtn.capstone.marks.service.MarksService;
import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List; import java.util.Map;
@RestController @RequestMapping("/api/marks") @Tag(name="Marks")
public class MarksController {
    private final MarksService service;
    public MarksController(MarksService service){ this.service=service; }
    @Operation(summary="Get all marks records") @GetMapping
    public List<Marks> getAll(){ return service.getAll(); }
    @Operation(summary="Get marks record by id") @GetMapping("/{id}")
    public Marks getById(@PathVariable Long id){ return service.getById(id); }
    @Operation(summary="Get all marks of a student") @GetMapping("/student/{studentId}")
    public List<Marks> byStudent(@PathVariable Long studentId){
        return service.getByStudent(studentId); }
    @Operation(summary="Overall result of a student") @GetMapping("/student/{studentId}/result")
    public Map<String,Object> result(@PathVariable Long studentId){
        return service.resultOfStudent(studentId); }
    @Operation(summary="Add marks") @PostMapping
    public ResponseEntity<Marks> create(@Valid @RequestBody Marks marks){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(marks)); }
    @Operation(summary="Update marks") @PutMapping("/{id}")
    public Marks update(@PathVariable Long id,@Valid @RequestBody Marks marks){
        return service.update(id,marks); }
    @Operation(summary="Delete marks record") @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id); return ResponseEntity.noContent().build(); }
}
