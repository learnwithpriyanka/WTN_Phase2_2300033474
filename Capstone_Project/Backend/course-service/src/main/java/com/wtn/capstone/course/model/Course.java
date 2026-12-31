package com.wtn.capstone.course.model;
import jakarta.persistence.*; import jakarta.validation.constraints.*;
@Entity @Table(name="courses")
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long courseId;
    @NotBlank(message="Course name is required") private String courseName;
    @NotBlank(message="Course code is required") @Column(unique=true) private String courseCode;
    private String department;
    @Min(value=1,message="Credits must be at least 1") private int credits;
    private String facultyName;
    public Course() {}
    public Course(String courseName,String courseCode,String department,int credits,String facultyName){
        this.courseName=courseName;this.courseCode=courseCode;this.department=department;
        this.credits=credits;this.facultyName=facultyName;}
    public Long getCourseId(){return courseId;} public void setCourseId(Long v){courseId=v;}
    public String getCourseName(){return courseName;} public void setCourseName(String v){courseName=v;}
    public String getCourseCode(){return courseCode;} public void setCourseCode(String v){courseCode=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public int getCredits(){return credits;} public void setCredits(int v){credits=v;}
    public String getFacultyName(){return facultyName;} public void setFacultyName(String v){facultyName=v;}
}
