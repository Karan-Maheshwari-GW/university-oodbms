package com.university.oodbms.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Map of OODBMS concepts (from the lecture slides) to the code and endpoints that demonstrate them. */
@RestController
@RequestMapping("/api/oodbms")
public class ConceptController {

    @GetMapping("/concepts")
    public List<Map<String, String>> concepts() {
        List<Map<String, String>> list = new ArrayList<>();
        list.add(c("Object Identity (OID)", "BaseObject.oid (UUID created with the object, independent of attributes)",
                "GET /api/students  (two students named 'Ahmed Raza' have different OIDs)"));
        list.add(c("Classes and Objects", "domain package: Teacher, Student, Course, Enrollment, Result",
                "GET /api/teachers, /api/students, /api/courses"));
        list.add(c("Encapsulation", "private state; Student.enroll(), Enrollment.recordResult(), Result.applyMarks()",
                "POST /api/students/{oid}/enrollments, PUT /api/enrollments/{oid}/result"));
        list.add(c("Inheritance", "Person -> Teacher | Student -> UndergraduateStudent | PostgraduateStudent",
                "GET /api/students?type=POSTGRADUATE"));
        list.add(c("Polymorphism", "Student.calculateFee() implemented differently per subclass",
                "GET /api/students/fees"));
        list.add(c("Complex objects", "Embedded Address and Schedule, collection of specializations",
                "GET /api/courses/{oid}, GET /api/teachers/{oid}"));
        list.add(c("Object relationships and references",
                "Teacher 1-* Course, Student *-* Course through Enrollment, Enrollment 1-1 Result",
                "GET /api/graph/students/{oid}?depth=3"));
        list.add(c("Querying by navigation", "JPQL path expressions Enrollment.course.teacher.name",
                "GET /api/queries/students-taught-by?teacherName=Sara"));
        list.add(c("Persistence by reachability", "cascade ALL: Student -> Enrollment -> Result",
                "POST /api/persistence/by-reachability"));
        list.add(c("Object lifecycle", "transient -> persistent -> modified -> deleted",
                "POST /api/persistence/lifecycle-demo"));
        list.add(c("Transactions (ACID)", "@Transactional unit of work with rollback",
                "POST /api/persistence/transaction-demo?fail=true"));
        list.add(c("Referential integrity and lifecycle rules",
                "delete Teacher with courses is rejected; delete Student cascades to owned objects",
                "DELETE /api/teachers/{oid}, DELETE /api/students/{oid}"));
        list.add(c("Concurrency control", "@Version optimistic locking; stale version -> 409",
                "PUT /api/students/{oid} with an old \"version\""));
        return list;
    }

    private Map<String, String> c(String concept, String implementation, String tryIt) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("concept", concept);
        m.put("implementedIn", implementation);
        m.put("tryIt", tryIt);
        return m;
    }
}
