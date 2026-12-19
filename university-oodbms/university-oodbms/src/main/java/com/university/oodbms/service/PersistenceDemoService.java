package com.university.oodbms.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.Address;
import com.university.oodbms.domain.Course;
import com.university.oodbms.domain.UndergraduateStudent;
import com.university.oodbms.exception.DemoRollbackException;
import com.university.oodbms.repository.CourseRepository;
import com.university.oodbms.repository.StudentRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * OODBMS concepts: OBJECT LIFECYCLE (transient -> persistent -> deleted),
 * TRANSPARENT PERSISTENCE (change tracking) and TRANSACTIONS (atomic commit / rollback).
 */
@Service
public class PersistenceDemoService {

    @PersistenceContext
    private EntityManager em;

    private final StudentRepository students;
    private final CourseRepository courses;

    public PersistenceDemoService(StudentRepository students, CourseRepository courses) {
        this.students = students;
        this.courses = courses;
    }

    /** Walks one object through its whole life and reports its state after every step. */
    @Transactional
    public List<Map<String, Object>> lifecycleDemo() {
        List<Map<String, Object>> steps = new ArrayList<>();
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        UndergraduateStudent s = new UndergraduateStudent("Lifecycle Demo", "lifecycle." + suffix + "@uni.edu",
                LocalDate.of(2004, 1, 1), new Address("1 Demo Street", "Karachi", "Pakistan"),
                "DEMO-" + suffix, 2026, "Computer Science");
        steps.add(step(1, "TRANSIENT",
                "new UndergraduateStudent(...) - the object lives only in memory. It already has an OID, "
                        + "but the database knows nothing about it.", s));

        em.persist(s);
        em.flush();
        steps.add(step(2, "PERSISTENT",
                "em.persist(student) - the object is now managed by the persistence context and stored.", s));

        s.rename("Lifecycle Demo (renamed)");
        em.flush();
        steps.add(step(3, "PERSISTENT (modified)",
                "student.rename(...) with NO save() call - the change was detected automatically "
                        + "(transparent persistence) and written to the database.", s));

        em.remove(s);
        em.flush();
        steps.add(step(4, "DELETED",
                "em.remove(student) - the object (and its rows in person/student/undergraduate_student) is removed.", s));
        return steps;
    }

    /**
     * Creates a student with an enrollment in one transaction. When fail=true an exception is thrown after
     * the objects were saved, so the whole unit of work is rolled back (atomicity).
     */
    @Transactional
    public String createStudentInTransaction(boolean fail) {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        UndergraduateStudent s = new UndergraduateStudent("Transaction Demo", "tx." + suffix + "@uni.edu",
                LocalDate.of(2005, 5, 5), new Address("2 Demo Street", "Karachi", "Pakistan"),
                "TX-" + suffix, 2026, "Software Engineering");
        List<Course> all = courses.findAll();
        if (!all.isEmpty()) {
            s.enroll(all.get(all.size() - 1));
        }
        students.saveAndFlush(s);
        if (fail) {
            throw new DemoRollbackException("Simulated failure after saving - transaction is rolled back");
        }
        return s.getOid();
    }

    private Map<String, Object> step(int no, String state, String action, UndergraduateStudent s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("step", no);
        m.put("state", state);
        m.put("action", action);
        m.put("oid", s.getOid());
        m.put("name", s.getName());
        m.put("managedByPersistenceContext", em.contains(s));
        m.put("existsInDatabase", countRows(s.getOid()) > 0);
        Object dbName = dbName(s.getOid());
        m.put("nameInDatabase", dbName);
        return m;
    }

    private long countRows(String oid) {
        Object r = em.createNativeQuery("select count(*) from person where oid = ?1")
                .setParameter(1, oid).getSingleResult();
        return ((Number) r).longValue();
    }

    private Object dbName(String oid) {
        List<?> rows = em.createNativeQuery("select name from person where oid = ?1")
                .setParameter(1, oid).getResultList();
        return rows.isEmpty() ? null : rows.get(0);
    }
}
