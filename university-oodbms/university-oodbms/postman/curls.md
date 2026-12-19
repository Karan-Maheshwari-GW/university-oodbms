# University OODBMS - cURL commands

```bash
export BASE_URL=http://localhost:8080
```

Requests that create objects print the new OID. Copy it into the matching variable, e.g. `export NEW_STUDENT_OID=<oid from the response>`. Variables used: `NEW_TEACHER_OID`, `NEW_STUDENT_OID`, `NEW_PG_STUDENT_OID`, `NEW_COURSE_OID`, `NEW_ENROLLMENT_OID`, `GRAPH_STUDENT_OID` (for the graph request the OID is in the `studentOid` field).

Seed OIDs (from `sql/02_data.sql`): teachers `aaaaaaaa-0000-0000-0000-00000000000N`, students `bbbbbbbb-...`, courses `cccccccc-...`, enrollments `dddddddd-...`, results `eeeeeeee-...`.

## 0. Concept map

**OODBMS concepts -> endpoints** - Lists every slide concept with the code/endpoint that demonstrates it.
```bash
curl -X GET "$BASE_URL/api/oodbms/concepts"
```

## 1. Teachers (classes, collections, referential integrity)

**Create teacher**
```bash
curl -X POST "$BASE_URL/api/teachers" \
  -H "Content-Type: application/json" \
  -d '{
  "name": "Dr. Nadia Farooq",
  "email": "nadia.farooq@uni.edu",
  "dateOfBirth": "1987-04-12",
  "address": {
    "street": "9 Askari Road",
    "city": "Karachi",
    "country": "Pakistan"
  },
  "employeeNo": "EMP-2001",
  "department": "Computer Science",
  "designation": "Lecturer",
  "specializations": [
    "Cloud Databases",
    "NoSQL"
  ]
}'
```

**List teachers**
```bash
curl -X GET "$BASE_URL/api/teachers"
```

**Get teacher by OID**
```bash
curl -X GET "$BASE_URL/api/teachers/aaaaaaaa-0000-0000-0000-000000000001"
```

**Update teacher (optimistic lock version = 0)**
```bash
curl -X PUT "$BASE_URL/api/teachers/$NEW_TEACHER_OID" \
  -H "Content-Type: application/json" \
  -d '{
  "name": "Dr. Nadia Farooq",
  "email": "nadia.farooq@uni.edu",
  "dateOfBirth": "1987-04-12",
  "address": {
    "street": "9 Askari Road",
    "city": "Karachi",
    "country": "Pakistan"
  },
  "employeeNo": "EMP-2001",
  "department": "Computer Science",
  "designation": "Senior Lecturer",
  "specializations": [
    "Cloud Databases",
    "NoSQL",
    "Object Databases"
  ],
  "version": 0
}'
```

**Teacher -> courses (object navigation)**
```bash
curl -X GET "$BASE_URL/api/teachers/aaaaaaaa-0000-0000-0000-000000000002/courses"
```

**Delete teacher WITH courses (rejected, 409)** - Referential integrity: teacher still teaches CS301.
```bash
curl -X DELETE "$BASE_URL/api/teachers/aaaaaaaa-0000-0000-0000-000000000001"
```

**Delete new teacher (allowed)**
```bash
curl -X DELETE "$BASE_URL/api/teachers/$NEW_TEACHER_OID"
```

## 2. Students (OID, inheritance, polymorphism)

**Create UNDERGRADUATE student**
```bash
curl -X POST "$BASE_URL/api/students" \
  -H "Content-Type: application/json" \
  -d '{
  "type": "UNDERGRADUATE",
  "name": "Sana Iqbal",
  "email": "sana.iqbal@student.uni.edu",
  "dateOfBirth": "2005-08-20",
  "address": {
    "street": "10 North Nazimabad",
    "city": "Karachi",
    "country": "Pakistan"
  },
  "rollNo": "UG-2026-101",
  "enrollmentYear": 2026,
  "major": "Computer Science"
}'
```

**Create POSTGRADUATE student (reference to supervisor)**
```bash
curl -X POST "$BASE_URL/api/students" \
  -H "Content-Type: application/json" \
  -d '{
  "type": "POSTGRADUATE",
  "name": "Omar Farid",
  "email": "omar.farid@student.uni.edu",
  "dateOfBirth": "1999-02-11",
  "address": {
    "street": "4 Defence Road",
    "city": "Lahore",
    "country": "Pakistan"
  },
  "rollNo": "PG-2026-021",
  "enrollmentYear": 2026,
  "thesisTitle": "Object Persistence Strategies in Modern Databases",
  "supervisorOid": "aaaaaaaa-0000-0000-0000-000000000001"
}'
```

**List all students (polymorphic)** - Returns both subclasses. Note the two 'Ahmed Raza' objects with different OIDs.
```bash
curl -X GET "$BASE_URL/api/students"
```

**List only UNDERGRADUATE**
```bash
curl -X GET "$BASE_URL/api/students?type=UNDERGRADUATE"
```

**List only POSTGRADUATE**
```bash
curl -X GET "$BASE_URL/api/students?type=POSTGRADUATE"
```

**Get student by OID**
```bash
curl -X GET "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000001"
```

**Update student (state changes, OID stays the same)**
```bash
curl -X PUT "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000003" \
  -H "Content-Type: application/json" \
  -d '{
  "type": "UNDERGRADUATE",
  "name": "Fatima Noor",
  "email": "fatima.noor@student.uni.edu",
  "dateOfBirth": "2002-09-18",
  "address": {
    "street": "19 DHA Phase 6",
    "city": "Karachi",
    "country": "Pakistan"
  },
  "rollNo": "UG-2022-014",
  "enrollmentYear": 2022,
  "major": "Artificial Intelligence",
  "version": 0
}'
```

**Optimistic locking: update with STALE version (409)** - Run AFTER the previous request: version 0 is now stale.
```bash
curl -X PUT "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000003" \
  -H "Content-Type: application/json" \
  -d '{
  "type": "UNDERGRADUATE",
  "name": "Fatima Noor",
  "email": "fatima.noor@student.uni.edu",
  "dateOfBirth": "2002-09-18",
  "address": {
    "street": "19 DHA Phase 6",
    "city": "Karachi",
    "country": "Pakistan"
  },
  "rollNo": "UG-2022-014",
  "enrollmentYear": 2022,
  "major": "Data Science",
  "version": 0
}'
```

**Fee of undergraduate (polymorphism)**
```bash
curl -X GET "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000001/fee"
```

**Fee of postgraduate (polymorphism)**
```bash
curl -X GET "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000005/fee"
```

**Fees of ALL students (same call, different behaviour)**
```bash
curl -X GET "$BASE_URL/api/students/fees"
```

**Transcript (GPA by navigating the object graph)**
```bash
curl -X GET "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000001/transcript"
```

**Delete student (cascades to enrollments + results)**
```bash
curl -X DELETE "$BASE_URL/api/students/$NEW_STUDENT_OID"
```

## 3. Courses (complex objects)

**Create course (nested schedule + teacher reference)**
```bash
curl -X POST "$BASE_URL/api/courses" \
  -H "Content-Type: application/json" \
  -d '{
  "code": "CS499",
  "title": "Object Databases Lab",
  "creditHours": 2,
  "capacity": 20,
  "teacherOid": "aaaaaaaa-0000-0000-0000-000000000001",
  "schedule": {
    "dayOfWeek": "SATURDAY",
    "startTime": "10:00",
    "endTime": "12:00",
    "room": "Lab-7"
  }
}'
```

**List courses**
```bash
curl -X GET "$BASE_URL/api/courses"
```

**Get course by OID**
```bash
curl -X GET "$BASE_URL/api/courses/cccccccc-0000-0000-0000-000000000001"
```

**Update course**
```bash
curl -X PUT "$BASE_URL/api/courses/$NEW_COURSE_OID" \
  -H "Content-Type: application/json" \
  -d '{
  "code": "CS499",
  "title": "Object Databases Lab (Advanced)",
  "creditHours": 2,
  "capacity": 25,
  "teacherOid": "aaaaaaaa-0000-0000-0000-000000000004",
  "schedule": {
    "dayOfWeek": "SATURDAY",
    "startTime": "10:00",
    "endTime": "12:00",
    "room": "Lab-7"
  },
  "version": 0
}'
```

**Course -> students (Course -> Enrollment -> Student)**
```bash
curl -X GET "$BASE_URL/api/courses/cccccccc-0000-0000-0000-000000000001/students"
```

**Delete course (cascades to its enrollments)**
```bash
curl -X DELETE "$BASE_URL/api/courses/$NEW_COURSE_OID"
```

## 4. Enrollments and Results (encapsulated behaviour)

**Enroll student in course**
```bash
curl -X POST "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000004/enrollments" \
  -H "Content-Type: application/json" \
  -d '{
  "courseOid": "cccccccc-0000-0000-0000-000000000002"
}'
```

**Enroll in a FULL course (422)** - CS301 has capacity 4 and 4 active enrollments.
```bash
curl -X POST "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000004/enrollments" \
  -H "Content-Type: application/json" \
  -d '{
  "courseOid": "cccccccc-0000-0000-0000-000000000001"
}'
```

**Enroll twice in the same course (422)**
```bash
curl -X POST "$BASE_URL/api/students/bbbbbbbb-0000-0000-0000-000000000001/enrollments" \
  -H "Content-Type: application/json" \
  -d '{
  "courseOid": "cccccccc-0000-0000-0000-000000000001"
}'
```

**List enrollments**
```bash
curl -X GET "$BASE_URL/api/enrollments"
```

**Get enrollment**
```bash
curl -X GET "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID"
```

**Record result (grade derived by the object)**
```bash
curl -X PUT "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID/result" \
  -H "Content-Type: application/json" \
  -d '{
  "marks": 81.5,
  "remarks": "Strong project work"
}'
```

**Invalid marks (400)**
```bash
curl -X PUT "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID/result" \
  -H "Content-Type: application/json" \
  -d '{
  "marks": 150
}'
```

**List results**
```bash
curl -X GET "$BASE_URL/api/results"
```

**Get result by OID**
```bash
curl -X GET "$BASE_URL/api/results/eeeeeeee-0000-0000-0000-000000000001"
```

**Clear result (orphan removal deletes it)**
```bash
curl -X DELETE "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID/result"
```

**Drop enrollment (lifecycle state DROPPED)**
```bash
curl -X PATCH "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID/drop"
```

**Delete enrollment permanently**
```bash
curl -X DELETE "$BASE_URL/api/enrollments/$NEW_ENROLLMENT_OID"
```

## 5. Object graphs (references, depth, cycles)

**Student graph depth 3**
```bash
curl -X GET "$BASE_URL/api/graph/students/bbbbbbbb-0000-0000-0000-000000000001?depth=3"
```

**Student graph depth 1 (references only)**
```bash
curl -X GET "$BASE_URL/api/graph/students/bbbbbbbb-0000-0000-0000-000000000001?depth=1"
```

**Course graph depth 3**
```bash
curl -X GET "$BASE_URL/api/graph/courses/cccccccc-0000-0000-0000-000000000001?depth=3"
```

**Teacher graph depth 3**
```bash
curl -X GET "$BASE_URL/api/graph/teachers/aaaaaaaa-0000-0000-0000-000000000001?depth=3"
```

## 6. Persistence, lifecycle and transactions

**Persistence by reachability: save ONE root, graph follows**
```bash
curl -X POST "$BASE_URL/api/persistence/by-reachability" \
  -H "Content-Type: application/json" \
  -d '{
  "student": {
    "type": "UNDERGRADUATE",
    "name": "Layla Hassan",
    "email": "layla.hassan@student.uni.edu",
    "dateOfBirth": "2004-10-05",
    "address": {
      "street": "2 Saddar",
      "city": "Karachi",
      "country": "Pakistan"
    },
    "rollNo": "UG-2026-202",
    "enrollmentYear": 2026,
    "major": "Software Engineering"
  },
  "enrollments": [
    {
      "courseOid": "cccccccc-0000-0000-0000-000000000002",
      "marks": 90,
      "remarks": "Excellent"
    },
    {
      "courseOid": "cccccccc-0000-0000-0000-000000000003",
      "marks": 58,
      "remarks": "Pass"
    },
    {
      "courseOid": "cccccccc-0000-0000-0000-000000000005"
    }
  ]
}'
```

**Delete that root: whole graph is deleted**
```bash
curl -X DELETE "$BASE_URL/api/students/$GRAPH_STUDENT_OID"
```

**Lifecycle demo: transient -> persistent -> modified -> deleted**
```bash
curl -X POST "$BASE_URL/api/persistence/lifecycle-demo"
```

**Transaction demo: fail=true (ROLLED_BACK)**
```bash
curl -X POST "$BASE_URL/api/persistence/transaction-demo?fail=true"
```

**Transaction demo: fail=false (COMMITTED)**
```bash
curl -X POST "$BASE_URL/api/persistence/transaction-demo?fail=false"
```

## 7. Object queries

**Students taught by a teacher (path navigation)**
```bash
curl -X GET "$BASE_URL/api/queries/students-taught-by?teacherName=Sara"
```

**Top students by GPA**
```bash
curl -X GET "$BASE_URL/api/queries/top-students?limit=3"
```

**Failed results**
```bash
curl -X GET "$BASE_URL/api/queries/failed-results"
```

**Courses by department**
```bash
curl -X GET "$BASE_URL/api/queries/courses-by-department?department=Computer%20Science"
```

**Courses that still have seats**
```bash
curl -X GET "$BASE_URL/api/queries/courses-with-seats"
```
