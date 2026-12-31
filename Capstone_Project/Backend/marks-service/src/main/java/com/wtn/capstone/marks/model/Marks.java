package com.wtn.capstone.marks.model;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
@Entity @Table(name="marks")
public class Marks {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long marksId;
    @NotNull(message="Student id is required") private Long studentId;
    @NotNull(message="Course id is required") private Long courseId;
    @Min(value=0,message="Marks must be between 0 and 100")
    @Max(value=100,message="Marks must be between 0 and 100") private double marksObtained;
    private double maxMarks=100;
    private String grade;
    public Marks() {}
    public Marks(Long studentId,Long courseId,double marksObtained){
        this.studentId=studentId;this.courseId=courseId;this.marksObtained=marksObtained;
        this.grade=calculateGrade(marksObtained);}
    public static String calculateGrade(double marks){
        if (marks>=90) return "A"; if (marks>=80) return "B";
        if (marks>=70) return "C"; if (marks>=60) return "D";
        if (marks>=40) return "E"; return "F";
    }
    public Long getMarksId(){return marksId;} public void setMarksId(Long v){marksId=v;}
    public Long getStudentId(){return studentId;} public void setStudentId(Long v){studentId=v;}
    public Long getCourseId(){return courseId;} public void setCourseId(Long v){courseId=v;}
    public double getMarksObtained(){return marksObtained;}
    public void setMarksObtained(double v){marksObtained=v;grade=calculateGrade(v);}
    public double getMaxMarks(){return maxMarks;} public void setMaxMarks(double v){maxMarks=v;}
    public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
}
