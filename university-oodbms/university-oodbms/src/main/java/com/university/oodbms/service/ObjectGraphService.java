package com.university.oodbms.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.BaseObject;
import com.university.oodbms.domain.Course;
import com.university.oodbms.domain.Enrollment;
import com.university.oodbms.domain.Result;
import com.university.oodbms.domain.Student;
import com.university.oodbms.domain.Teacher;
import com.university.oodbms.exception.NotFoundException;
import com.university.oodbms.repository.CourseRepository;
import com.university.oodbms.repository.StudentRepository;
import com.university.oodbms.repository.TeacherRepository;

/**
 * OODBMS concepts: COMPLEX OBJECTS and OBJECT REFERENCES.
 * Navigates the in-memory object graph by following references and returns it as a nested document.
 * A depth limit stops deep traversal and a visited-set cuts cycles (Student -> Enrollment -> Student ...).
 * Nodes that are not expanded are returned as references ("$ref") carrying only the OID.
 */
@Service
public class ObjectGraphService {

    private static final int MAX_DEPTH = 6;

    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final CourseRepository courses;

    public ObjectGraphService(StudentRepository students, TeacherRepository teachers, CourseRepository courses) {
        this.students = students;
        this.teachers = teachers;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> studentGraph(String oid, int depth) {
        Student s = students.findById(oid).orElseThrow(() -> new NotFoundException("Student", oid));
        return student(s, clamp(depth), new HashSet<>());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> courseGraph(String oid, int depth) {
        Course c = courses.findById(oid).orElseThrow(() -> new NotFoundException("Course", oid));
        return course(c, clamp(depth), new HashSet<>());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> teacherGraph(String oid, int depth) {
        Teacher t = teachers.findById(oid).orElseThrow(() -> new NotFoundException("Teacher", oid));
        return teacher(t, clamp(depth), new HashSet<>());
    }

    // ---------------- node builders ----------------

    private Map<String, Object> student(Student s, int d, Set<String> seen) {
        Map<String, Object> n = head(s, s.getName());
        if (!expand(n, s, d, seen)) {
            return n;
        }
        n.put("studentType", s.getStudentType());
        n.put("rollNo", s.getRollNo());
        n.put("details", s.typeSpecificDetails());
        n.put("gpa", s.calculateGpa());
        n.put("totalFee", s.calculateFee());
        List<Object> list = new ArrayList<>();
        for (Enrollment e : s.getEnrollments()) {
            list.add(enrollment(e, d - 1, seen));
        }
        n.put("enrollments", list);
        return n;
    }

    private Map<String, Object> enrollment(Enrollment e, int d, Set<String> seen) {
        Map<String, Object> n = head(e, e.getStatus().name());
        if (!expand(n, e, d, seen)) {
            return n;
        }
        n.put("enrolledOn", e.getEnrolledOn());
        n.put("student", student(e.getStudent(), d - 1, seen));
        n.put("course", course(e.getCourse(), d - 1, seen));
        Result r = e.getResult();
        if (r != null) {
            Map<String, Object> rn = head(r, r.getGrade() + " (" + r.getMarks() + ")");
            rn.put("marks", r.getMarks());
            rn.put("grade", r.getGrade());
            rn.put("gradePoints", r.getGradePoints());
            rn.put("passed", r.isPassed());
            n.put("result", rn);
        } else {
            n.put("result", null);
        }
        return n;
    }

    private Map<String, Object> course(Course c, int d, Set<String> seen) {
        Map<String, Object> n = head(c, c.getCode() + " - " + c.getTitle());
        if (!expand(n, c, d, seen)) {
            return n;
        }
        n.put("creditHours", c.getCreditHours());
        n.put("capacity", c.getCapacity());
        n.put("availableSeats", c.availableSeats());
        n.put("schedule", c.getSchedule() == null ? null : Map.of(
                "dayOfWeek", String.valueOf(c.getSchedule().getDayOfWeek()),
                "startTime", String.valueOf(c.getSchedule().getStartTime()),
                "endTime", String.valueOf(c.getSchedule().getEndTime()),
                "room", String.valueOf(c.getSchedule().getRoom())));
        n.put("teacher", c.getTeacher() == null ? null : teacher(c.getTeacher(), d - 1, seen));
        List<Object> list = new ArrayList<>();
        for (Enrollment e : c.getEnrollments()) {
            list.add(enrollment(e, d - 1, seen));
        }
        n.put("enrollments", list);
        return n;
    }

    private Map<String, Object> teacher(Teacher t, int d, Set<String> seen) {
        Map<String, Object> n = head(t, t.getName());
        if (!expand(n, t, d, seen)) {
            return n;
        }
        n.put("department", t.getDepartment());
        n.put("designation", t.getDesignation());
        n.put("specializations", t.getSpecializations());
        n.put("workloadCreditHours", t.workloadCreditHours());
        List<Object> list = new ArrayList<>();
        for (Course c : t.getCourses()) {
            list.add(course(c, d - 1, seen));
        }
        n.put("courses", list);
        return n;
    }

    // ---------------- helpers ----------------

    private Map<String, Object> head(BaseObject o, String label) {
        Map<String, Object> n = new LinkedHashMap<>();
        n.put("oid", o.getOid());
        n.put("class", Hibernate.getClass(o).getSimpleName());
        n.put("label", label);
        return n;
    }

    /** Returns true if the node should be expanded; otherwise marks it as a plain reference. */
    private boolean expand(Map<String, Object> node, BaseObject o, int depth, Set<String> seen) {
        if (depth <= 0) {
            node.put("$ref", "depth limit reached - reference only");
            return false;
        }
        if (!seen.add(o.getOid())) {
            node.put("$ref", "already visited - cycle cut");
            return false;
        }
        return true;
    }

    private int clamp(int depth) {
        return Math.max(1, Math.min(depth, MAX_DEPTH));
    }
}
