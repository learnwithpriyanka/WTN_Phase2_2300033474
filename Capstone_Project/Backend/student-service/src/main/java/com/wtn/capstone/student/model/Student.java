package com.wtn.capstone.student.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="students")
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long studentId;
    @NotBlank(message="Student name cannot be empty") private String studentName;
    @NotBlank(message="Department is required") private String department;
    @Email(message="Email must be valid") @NotBlank
    @Column(unique=true) private String email;
    @Min(value=0,message="Marks must be between 0 and 100")
    @Max(value=100,message="Marks must be between 0 and 100") private double marks;
    public Student() {}
    public Student(String studentName,String department,String email,double marks){
        this.studentName=studentName;this.department=department;this.email=email;this.marks=marks;}
    public Long getStudentId(){return studentId;} public void setStudentId(Long v){studentId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public double getMarks(){return marks;} public void setMarks(double v){marks=v;}
}
