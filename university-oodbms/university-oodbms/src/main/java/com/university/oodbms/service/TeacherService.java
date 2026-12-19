package com.university.oodbms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.Teacher;
import com.university.oodbms.dto.AddressDto;
import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.TeacherRequest;
import com.university.oodbms.dto.TeacherResponse;
import com.university.oodbms.exception.ConflictException;
import com.university.oodbms.exception.NotFoundException;
import com.university.oodbms.repository.PersonRepository;
import com.university.oodbms.repository.StudentRepository;
import com.university.oodbms.repository.TeacherRepository;

@Service
public class TeacherService {

    private final TeacherRepository teachers;
    private final PersonRepository people;
    private final StudentRepository students;

    public TeacherService(TeacherRepository teachers, PersonRepository people, StudentRepository students) {
        this.teachers = teachers;
        this.people = people;
        this.students = students;
    }

    @Transactional
    public TeacherResponse create(TeacherRequest r) {
        if (people.existsByEmail(r.email())) {
            throw new ConflictException("Email already in use: " + r.email());
        }
        if (teachers.existsByEmployeeNo(r.employeeNo())) {
            throw new ConflictException("Employee number already in use: " + r.employeeNo());
        }
        Teacher t = new Teacher(r.name(), r.email(), r.dateOfBirth(), AddressDto.toEntity(r.address()),
                r.employeeNo(), r.department(), r.designation(), r.specializations());
        return TeacherResponse.from(teachers.save(t));
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> findAll() {
        return teachers.findAll().stream().map(TeacherResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse get(String oid) {
        return TeacherResponse.from(find(oid));
    }

    /** No explicit save of changed fields: the managed object is tracked and written at commit/flush. */
    @Transactional
    public TeacherResponse update(String oid, TeacherRequest r) {
        Teacher t = find(oid);
        VersionCheck.verify(t, r.version());
        if (people.existsByEmailAndOidNot(r.email(), oid)) {
            throw new ConflictException("Email already in use: " + r.email());
        }
        if (teachers.existsByEmployeeNoAndOidNot(r.employeeNo(), oid)) {
            throw new ConflictException("Employee number already in use: " + r.employeeNo());
        }
        t.updateProfile(r.name(), r.email(), r.dateOfBirth(), AddressDto.toEntity(r.address()));
        t.updateEmployment(r.employeeNo(), r.department(), r.designation(), r.specializations());
        teachers.flush();
        return TeacherResponse.from(t);
    }

    /** Referential integrity: a teacher who still teaches courses or supervises students cannot be deleted. */
    @Transactional
    public void delete(String oid) {
        Teacher t = find(oid);
        if (!t.getCourses().isEmpty()) {
            throw new ConflictException("Teacher still teaches " + t.getCourses().size()
                    + " course(s). Reassign or delete the courses first.");
        }
        if (students.countSupervisedBy(oid) > 0) {
            throw new ConflictException("Teacher still supervises postgraduate students.");
        }
        teachers.delete(t);
    }

    /** Object navigation: Teacher -> Course references. */
    @Transactional(readOnly = true)
    public List<CourseResponse> courses(String oid) {
        return find(oid).getCourses().stream().map(CourseResponse::from).toList();
    }

    private Teacher find(String oid) {
        return teachers.findById(oid).orElseThrow(() -> new NotFoundException("Teacher", oid));
    }
}
