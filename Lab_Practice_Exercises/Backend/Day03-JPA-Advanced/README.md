# Day 03 – Spring Data JPA Advanced Operations

**Roll Number:** 2300033474  
**Program:** Wipro TalentNext (WTN) Java Full Stack – Phase 2

## Concepts covered
- Pagination & sorting (`Pageable`, `Sort`), entity relationships, JPQL

## Exercises completed
1. Pagination and sorting by name and by marks; department-wise retrieval.
2. Relationships: Student–Address One-to-One, Department–Students One-to-Many, Students–Courses Many-to-Many.
3. Custom JPQL queries with @Query.

## How to run / verify
Run with the Day 02 setup and call `GET /students?page=0&size=5&sort=marks,desc`.

## Expected output
Students are returned page by page in the requested sort order; relationship tables are created by Hibernate.

## Notes
The same Student Management domain is used throughout so that backend,
React, TypeScript and Angular exercises connect with the Capstone project.
