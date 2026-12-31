package com.wtn.lab.day04;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException; import java.util.*;
class StudentNotFoundException extends RuntimeException{StudentNotFoundException(Long id){super("Student not found: "+id);}}
class DuplicateStudentException extends RuntimeException{DuplicateStudentException(String e){super("Student already exists: "+e);}}
class InvalidMarksException extends RuntimeException{InvalidMarksException(double m){super("Marks must be 0-100, got "+m);}}
@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(StudentNotFoundException.class)
    ResponseEntity<Map<String,Object>> notFound(StudentNotFoundException ex){return body(HttpStatus.NOT_FOUND,ex);}
    @ExceptionHandler({DuplicateStudentException.class,InvalidMarksException.class})
    ResponseEntity<Map<String,Object>> bad(RuntimeException ex){return body(HttpStatus.BAD_REQUEST,ex);}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException ex){
        Map<String,String> fields=new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->fields.put(e.getField(),e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("status",400,"errors",fields));}
    private ResponseEntity<Map<String,Object>> body(HttpStatus s,RuntimeException ex){
        return ResponseEntity.status(s).body(Map.of("status",s.value(),"error",s.getReasonPhrase(),"message",ex.getMessage()));}
}
