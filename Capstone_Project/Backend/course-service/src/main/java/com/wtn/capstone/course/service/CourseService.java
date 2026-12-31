package com.wtn.capstone.course.service;
import com.wtn.capstone.course.exception.CourseNotFoundException;
import com.wtn.capstone.course.model.Course; import com.wtn.capstone.course.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CourseService {
    private final CourseRepository repository;
    public CourseService(CourseRepository repository){ this.repository=repository; }
    public List<Course> getAll(){ return repository.findAll(); }
    public Course getById(Long id){
        return repository.findById(id).orElseThrow(()->new CourseNotFoundException(id)); }
    public List<Course> search(String name){ return repository.findByCourseNameContainingIgnoreCase(name); }
    public Course create(Course course){
        if (repository.existsByCourseCode(course.getCourseCode()))
            throw new IllegalArgumentException("Course code already exists: "+course.getCourseCode());
        return repository.save(course);
    }
    public Course update(Long id,Course updated){
        Course existing=getById(id);
        existing.setCourseName(updated.getCourseName());
        existing.setCourseCode(updated.getCourseCode());
        existing.setDepartment(updated.getDepartment());
        existing.setCredits(updated.getCredits());
        existing.setFacultyName(updated.getFacultyName());
        return repository.save(existing);
    }
    public void delete(Long id){
        if (!repository.existsById(id)) throw new CourseNotFoundException(id);
        repository.deleteById(id);
    }
}
