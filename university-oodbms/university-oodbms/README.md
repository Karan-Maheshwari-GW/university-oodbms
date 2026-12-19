# University Management System - OODBMS concepts demo

Spring Boot 3 (Java 17) + MySQL 8. Simple REST APIs, no login or security.

> **Important note for your report/presentation:** MySQL is a relational database, so this project *applies* OODBMS
> concepts (object identity, inheritance, polymorphism, encapsulation, complex objects, persistence by reachability,
> object lifecycle, ...) on top of it using JPA/Hibernate. That is the ORDBMS / object-mapping approach from slides
> 27-29. A native OODBMS (ObjectDB, db4o, Versant) stores objects directly, with no tables.

## Run it
1. `mysql -u root -p < sql/01_schema.sql`
2. `mysql -u root -p < sql/02_data.sql`
3. Edit DB user/password in `src/main/resources/application.properties`
4. `mvn spring-boot:run`  (server on http://localhost:8080)
5. Import `postman/University-OODBMS.postman_collection.json` into Postman, or use `postman/curls.md`.
   Start with `GET /api/oodbms/concepts`.

## Object model
```
Person (abstract)                BaseObject: oid (UUID), version, createdAt, updatedAt
 ├─ Teacher ── teaches ──► Course ◄── has many ── Enrollment ──► Student
 └─ Student (abstract)               (embedded Schedule)          (owns 0..1 Result)
     ├─ UndergraduateStudent
     └─ PostgraduateStudent ── supervisor ──► Teacher
```
Tables: `person`, `teacher`, `teacher_specialization`, `student`, `undergraduate_student`,
`postgraduate_student`, `course`, `enrollment`, `result`.

## Slide concept -> where it is implemented
| OODBMS concept (slides) | Implementation | Try it |
|---|---|---|
| Object identity, OID (5-6) | `BaseObject.oid` UUID assigned at object creation; equality by OID. Two seeded students are both named "Ahmed Raza" yet are different objects | `GET /api/students` |
| Classes and objects (7) | `domain` package | all CRUD endpoints |
| Encapsulation (8) | private state; `Student.enroll()`, `Enrollment.recordResult()`, `Result.applyMarks()` enforce rules and derive grade | `POST /api/students/{oid}/enrollments`, `PUT /api/enrollments/{oid}/result` |
| Inheritance (9) | Person -> Teacher / Student -> Undergraduate / Postgraduate (class-table inheritance) | `GET /api/students?type=POSTGRADUATE` |
| Polymorphism (10) | `Student.calculateFee()`: UG = credits x 150, PG = credits x 220 + 500 | `GET /api/students/fees` |
| Complex objects (11) | embedded `Address`, `Schedule`, collection `specializations` | `GET /api/courses/{oid}` |
| Relationships and references (12) | Teacher 1-* Course, Student *-* Course via Enrollment, Enrollment 1-1 Result; depth limit + cycle cut | `GET /api/graph/students/{oid}?depth=3` |
| Querying by navigation (15) | `Enrollment.course.teacher.name`, polymorphic class queries | `GET /api/queries/...` |
| Persistence by reachability (17-18) | `cascade = ALL` Student -> Enrollment -> Result; one `save(root)` stores the whole graph | `POST /api/persistence/by-reachability` |
| Object lifecycle (19) | transient -> persistent -> modified (no save call) -> deleted | `POST /api/persistence/lifecycle-demo` |
| Transactions / ACID (20) | `@Transactional` with rollback | `POST /api/persistence/transaction-demo?fail=true` |
| Referential integrity, lifecycle rules (12) | teacher with courses cannot be deleted; deleting a student/course removes owned objects | `DELETE /api/teachers/{oid}`, `DELETE /api/students/{oid}` |
| Concurrency (24) | `@Version` optimistic locking, stale version -> 409 | `PUT /api/students/{oid}` with old `version` |

## Endpoints
| Area | Endpoints |
|---|---|
| Teachers | `POST/GET /api/teachers`, `GET/PUT/DELETE /api/teachers/{oid}`, `GET /api/teachers/{oid}/courses` |
| Students | `POST/GET /api/students[?type=]`, `GET/PUT/DELETE /api/students/{oid}`, `GET /api/students/fees`, `GET /api/students/{oid}/fee`, `GET /api/students/{oid}/transcript`, `POST /api/students/{oid}/enrollments` |
| Courses | `POST/GET /api/courses`, `GET/PUT/DELETE /api/courses/{oid}`, `GET /api/courses/{oid}/students` |
| Enrollments | `GET /api/enrollments`, `GET/DELETE /api/enrollments/{oid}`, `PUT/DELETE /api/enrollments/{oid}/result`, `PATCH /api/enrollments/{oid}/drop` |
| Results | `GET /api/results`, `GET/DELETE /api/results/{oid}` |
| Graph | `GET /api/graph/{students\|courses\|teachers}/{oid}?depth=` |
| Persistence demos | `POST /api/persistence/by-reachability`, `/lifecycle-demo`, `/transaction-demo?fail=` |
| Queries | `GET /api/queries/students-taught-by`, `/top-students`, `/failed-results`, `/courses-by-department`, `/courses-with-seats` |
| Concepts | `GET /api/oodbms/concepts` |
| Physical DB viewer (for the React front end) | `GET /api/inspector/tables`, `/api/inspector/tables/{table}`, `/api/inspector/objects/{oid}` |

Error codes: 404 not found, 400 validation, 409 conflict (duplicate, referential integrity, stale version),
422 business rule broken (course full, already enrolled, invalid marks).
