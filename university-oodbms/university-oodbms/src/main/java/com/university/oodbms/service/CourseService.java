package com.university.oodbms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.Course;
import com.university.oodbms.domain.EnrollmentStatus;
import com.university.oodbms.domain.Teacher;
import com.university.oodbms.dto.CourseRequest;
import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.ScheduleDto;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.exception.ConflictException;
import com.university.oodbms.exception.NotFoundException;
import com.university.oodbms.repository.CourseRepository;
import com.university.oodbms.repository.TeacherRepository;

@Service
public class CourseService {

    private final CourseRepository courses;
    private final TeacherRepository teachers;

    public CourseService(CourseRepository courses, TeacherRepository teachers) {
        this.courses = courses;
        this.teachers = teachers;
    }

    @Transactional
    public CourseResponse create(CourseRequest r) {
        if (courses.existsByCode(r.code())) {
            throw new ConflictException("Course code already exists: " + r.code());
        }
        Course c = new Course(r.code(), r.title(), r.creditHours(), r.capacity(), ScheduleDto.toEntity(r.schedule()));
        c.assignTeacher(findTeacher(r.teacherOid()));
        return CourseResponse.from(courses.save(c));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courses.findAll().stream().map(CourseResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse get(String oid) {
        return CourseResponse.from(find(oid));
    }

    @Transactional
    public CourseResponse update(String oid, CourseRequest r) {
        Course c = find(oid);
        VersionCheck.verify(c, r.version());
        if (courses.existsByCodeAndOidNot(r.code(), oid)) {
            throw new ConflictException("Course code already exists: " + r.code());
        }
        c.update(r.code(), r.title(), r.creditHours(), r.capacity(), ScheduleDto.toEntity(r.schedule()));
        c.assignTeacher(findTeacher(r.teacherOid()));
        courses.flush();
        return CourseResponse.from(c);
    }

    /** Deleting a Course also deletes the Enrollments (and Results) it owns. */
    @Transactional
    public void delete(String oid) {
        Course c = find(oid);
        c.assignTeacher(null);
        courses.delete(c);
    }

    /** Object navigation: Course -> Enrollment -> Student. */
    @Transactional(readOnly = true)
    public List<StudentResponse> students(String oid) {
        return find(oid).getEnrollments().stream()
                .filter(e -> e.getStatus() != EnrollmentStatus.DROPPED)
                .map(e -> StudentResponse.from(e.getStudent()))
                .toList();
    }

    private Teacher findTeacher(String oid) {
        if (oid == null || oid.isBlank()) {
            return null;
        }
        return teachers.findById(oid).orElseThrow(() -> new NotFoundException("Teacher", oid));
    }

    private Course find(String oid) {
        return courses.findById(oid).orElseThrow(() -> new NotFoundException("Course", oid));
    }
}
