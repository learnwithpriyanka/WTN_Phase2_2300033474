# Services after split
| Service | Port | Database | Responsibility |
|---|---|---|---|
| student-service | 8081 | studentdb | Registration, auth (JWT), student CRUD |
| course-service | 8082 | coursedb | Course CRUD |
| marks-service | 8083 | marksdb | Marks entry, result, Kafka consumer |
Full source code is in `Capstone_Project/Backend/` - the lab split is the capstone itself.
