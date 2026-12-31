package com.wtn.lab.day02;
import jakarta.persistence.*;
@Entity @Table(name="students")
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long studentId;
    private String studentName; private String department; private String email; private double marks;
    public Student() {}
    public Student(String n,String d,String e,double m){studentName=n;department=d;email=e;marks=m;}
    public Long getStudentId(){return studentId;} public void setStudentId(Long v){studentId=v;}
    public String getStudentName(){return studentName;} public void setStudentName(String v){studentName=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public double getMarks(){return marks;} public void setMarks(double v){marks=v;}
}
