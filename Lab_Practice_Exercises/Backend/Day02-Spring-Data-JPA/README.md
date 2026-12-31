# Day 02 – Spring Data JPA and Database Connectivity

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- MySQL connectivity, `@Entity`, `JpaRepository`, derived query methods

## Exercises completed
1. Created `studentdb` database and configured application.properties.
2. Student entity + StudentRepository (save, findAll, findById, deleteById).
3. Custom methods: findByDepartment, findByStudentName, findByMarksGreaterThan.
4. Verified records in MySQL with SELECT queries.

## How to run / verify
Create database `studentdb` in MySQL, update username/password in application.properties, run the app. For a quick run without MySQL use the Capstone H2 profile: `--spring.profiles.active=h2`.

## Expected output
Records inserted through the API are visible in MySQL `students` table; custom queries return filtered results.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
