package com.wtn.capstone.marks.service;
import com.wtn.capstone.marks.exception.MarksNotFoundException;
import com.wtn.capstone.marks.model.Marks; import com.wtn.capstone.marks.repository.MarksRepository;
import org.springframework.stereotype.Service;
import java.util.List; import java.util.Map;
@Service
public class MarksService {
    private final MarksRepository repository;
    public MarksService(MarksRepository repository){ this.repository=repository; }
    public List<Marks> getAll(){ return repository.findAll(); }
    public Marks getById(Long id){
        return repository.findById(id).orElseThrow(()->new MarksNotFoundException(id)); }
    public List<Marks> getByStudent(Long studentId){ return repository.findByStudentId(studentId); }
    public Map<String,Object> resultOfStudent(Long studentId){
        List<Marks> records=repository.findByStudentId(studentId);
        Double average=repository.averageMarksOfStudent(studentId);
        double avg=average==null?0:average;
        return Map.of("studentId",studentId,"subjects",records.size(),
                      "averageMarks",avg,"overallGrade",Marks.calculateGrade(avg),
                      "result",avg>=40?"PASS":"FAIL","records",records);
    }
    public Marks create(Marks marks){
        marks.setGrade(Marks.calculateGrade(marks.getMarksObtained()));
        return repository.save(marks);
    }
    public Marks update(Long id,Marks updated){
        Marks existing=getById(id);
        existing.setStudentId(updated.getStudentId());
        existing.setCourseId(updated.getCourseId());
        existing.setMarksObtained(updated.getMarksObtained());
        return repository.save(existing);
    }
    public void delete(Long id){
        if (!repository.existsById(id)) throw new MarksNotFoundException(id);
        repository.deleteById(id);
    }
}
