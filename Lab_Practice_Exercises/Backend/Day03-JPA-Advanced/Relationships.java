package com.wtn.lab.day03;
import jakarta.persistence.*; import java.util.*;
// Student - Address : One-to-One | Department - Students : One-to-Many | Students - Courses : Many-to-Many
@Entity class Address { @Id @GeneratedValue private Long id; private String city; private String state; }
@Entity class Department { @Id @GeneratedValue private Long id; private String name;
    @OneToMany(mappedBy="department") private List<Student> students=new ArrayList<>(); }
@Entity class Course { @Id @GeneratedValue private Long id; private String title; }
@Entity class Student { @Id @GeneratedValue private Long studentId; private String studentName; private double marks;
    @OneToOne(cascade=CascadeType.ALL) private Address address;
    @ManyToOne private Department department;
    @ManyToMany @JoinTable(name="student_courses",
        joinColumns=@JoinColumn(name="student_id"), inverseJoinColumns=@JoinColumn(name="course_id"))
    private Set<Course> courses=new HashSet<>(); }
