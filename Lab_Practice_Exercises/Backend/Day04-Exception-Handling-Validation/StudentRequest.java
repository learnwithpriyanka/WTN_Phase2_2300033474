package com.wtn.lab.day04;
import jakarta.validation.constraints.*;
public class StudentRequest {
    @NotBlank(message="Student name cannot be empty") private String studentName;
    @NotBlank private String department;
    @Email(message="Email must be valid") @NotBlank private String email;
    @Min(value=0,message="Marks must be between 0 and 100")
    @Max(value=100,message="Marks must be between 0 and 100") private double marks;
    public String getStudentName(){return studentName;} public String getDepartment(){return department;}
    public String getEmail(){return email;} public double getMarks(){return marks;}
}
