# GenAI usage notes (verified manually)
## Test cases generated & verified
- POST /api/students with valid body -> 201; duplicate email -> 400; marks 150 -> 400 validation.
- GET unknown id -> 404; DELETE then GET -> 404. All confirmed with Postman.
## Exception explained
`UnsatisfiedDependencyException` usually means a bean (repository/service) was not
created - check @Service/@Repository annotations, component scan package and DB config first.
## SQL generated & verified
```sql
SELECT department, COUNT(*) AS total, AVG(marks) AS avg_marks
FROM students GROUP BY department ORDER BY avg_marks DESC;
```
Verified on studentdb; result matched manual calculation.
## Code review improvements applied
Constructor injection instead of field injection, request/response DTOs,
@Valid on controllers, consistent error JSON, no entity exposure in APIs.
