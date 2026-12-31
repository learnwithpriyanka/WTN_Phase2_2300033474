package com.wtn.lab.day01;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.util.*; import java.util.concurrent.atomic.AtomicLong;
@RestController @RequestMapping("/students")
public class StudentController {
    private final Map<Long,Student> store=new LinkedHashMap<>();
    private final AtomicLong seq=new AtomicLong(1);
    @GetMapping public List<Student> getAll(){return new ArrayList<>(store.values());}
    @GetMapping("/{id}") public ResponseEntity<Student> getById(@PathVariable Long id){
        Student s=store.get(id); return s==null?ResponseEntity.notFound().build():ResponseEntity.ok(s);}
    @PostMapping public ResponseEntity<Student> create(@RequestBody Student s){
        s.setStudentId(seq.getAndIncrement()); store.put(s.getStudentId(),s);
        return ResponseEntity.status(HttpStatus.CREATED).body(s);}
    @PutMapping("/{id}") public ResponseEntity<Student> update(@PathVariable Long id,@RequestBody Student s){
        if(!store.containsKey(id)) return ResponseEntity.notFound().build();
        s.setStudentId(id); store.put(id,s); return ResponseEntity.ok(s);}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){
        return store.remove(id)==null?ResponseEntity.notFound().build():ResponseEntity.noContent().build();}
}
