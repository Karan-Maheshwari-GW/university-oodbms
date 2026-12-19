package com.university.oodbms.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.ResultResponse;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.repository.CourseRepository;
import com.university.oodbms.repository.ResultRepository;
import com.university.oodbms.repository.StudentRepository;

/** OODBMS concept: OBJECT QUERIES that navigate relationships instead of writing manual joins. */
@Service
public class QueryService {

    private final StudentRepository students;
    private final CourseRepository courses;
    private final ResultRepository results;

    public QueryService(StudentRepository students, CourseRepository courses, ResultRepository results) {
        this.students = students;
        this.courses = courses;
        this.results = results;
    }

    /** Path expression Enrollment.course.teacher.name. */
    @Transactional(readOnly = true)
    public List<StudentResponse> studentsTaughtBy(String teacherName) {
        return students.findTaughtBy(teacherName).stream().map(StudentResponse::from).toList();
    }

    /** Loads the object graph once, then ranks students using the GPA behaviour of the objects. */
    @Transactional(readOnly = true)
    public List<StudentResponse> topStudents(int limit) {
        return students.findAllWithGraph().stream()
                .sorted(Comparator.comparing((com.university.oodbms.domain.Student s) -> s.calculateGpa()).reversed())
                .limit(Math.max(1, limit))
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResultResponse> failedResults() {
        return results.findFailed().stream().map(ResultResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> coursesByDepartment(String department) {
        return courses.findByTeacherDepartment(department).stream().map(CourseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> coursesWithSeats() {
        return courses.findAll().stream()
                .filter(c -> !c.isFull())
                .map(CourseResponse::from)
                .toList();
    }
}
