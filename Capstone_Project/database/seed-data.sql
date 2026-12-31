-- Sample seed data (run schema.sql first)
USE studentdb;
INSERT INTO students (student_name, department, email, marks) VALUES
  ('Priyanka Kumari','CSE','priyanka@mail.com',92),
  ('Ravi Kumar','ECE','ravi@mail.com',78),
  ('Asha Singh','CSE','asha@mail.com',88);

USE coursedb;
INSERT INTO courses (course_name, course_code, department, credits, faculty_name) VALUES
  ('Java Full Stack','CS501','CSE',4,'Dr. Rao'),
  ('Data Structures','CS302','CSE',4,'Prof. Iyer'),
  ('Database Management Systems','CS303','CSE',3,'Dr. Khan');

USE marksdb;
INSERT INTO marks (student_id, course_id, marks_obtained, max_marks, grade) VALUES
  (1,1,92,100,'A'), (1,2,88,100,'B'), (2,1,78,100,'C'), (3,1,88,100,'B');
