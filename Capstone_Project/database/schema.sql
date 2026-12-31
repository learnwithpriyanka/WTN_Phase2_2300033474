-- WTN Java FS Phase 2 Capstone - database schema (MySQL)
-- Roll Number: 2300033474
-- Each microservice owns its database (database-per-service pattern).
-- Hibernate also creates/updates these tables automatically (ddl-auto=update).

CREATE DATABASE IF NOT EXISTS studentdb;
CREATE DATABASE IF NOT EXISTS coursedb;
CREATE DATABASE IF NOT EXISTS marksdb;

USE studentdb;
CREATE TABLE IF NOT EXISTS students (
    student_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department   VARCHAR(50)  NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    marks        DOUBLE NOT NULL CHECK (marks >= 0 AND marks <= 100)
);
CREATE TABLE IF NOT EXISTS app_users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,   -- BCrypt hash, never plain text
    role     VARCHAR(20) NOT NULL     -- ADMIN / FACULTY / STUDENT
);

USE coursedb;
CREATE TABLE IF NOT EXISTS courses (
    course_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(20)  NOT NULL UNIQUE,
    department  VARCHAR(50),
    credits     INT NOT NULL CHECK (credits >= 1),
    faculty_name VARCHAR(100)
);

USE marksdb;
CREATE TABLE IF NOT EXISTS marks (
    marks_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id     BIGINT NOT NULL,
    course_id      BIGINT NOT NULL,
    marks_obtained DOUBLE NOT NULL CHECK (marks_obtained >= 0 AND marks_obtained <= 100),
    max_marks      DOUBLE NOT NULL DEFAULT 100,
    grade          VARCHAR(2)
);
