package com.university.oodbms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.Course;
import com.university.oodbms.domain.Enrollment;
import com.university.oodbms.domain.PostgraduateStudent;
import com.university.oodbms.domain.Student;
import com.university.oodbms.domain.Teacher;
import com.university.oodbms.domain.UndergraduateStudent;
import com.university.oodbms.dto.AddressDto;
import com.university.oodbms.dto.EnrollmentResponse;
import com.university.oodbms.dto.FeeResponse;
import com.university.oodbms.dto.StudentGraphRequest;
import com.university.oodbms.dto.StudentRequest;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.dto.TranscriptResponse;
import com.university.oodbms.exception.BusinessRuleException;
import com.university.oodbms.exception.ConflictException;
import com.university.oodbms.exception.NotFoundException;
import com.university.oodbms.repository.CourseRepository;
import com.university.oodbms.repository.PersonRepository;
import com.university.oodbms.repository.StudentRepository;
import com.university.oodbms.repository.TeacherRepository;

@Service
public class StudentService {

    private final StudentRepository students;
    private final PersonRepository people;
    private final TeacherRepository teachers;
    private final CourseRepository courses;

    public StudentService(StudentRepository students, PersonRepository people,
                          TeacherRepository teachers, CourseRepository courses) {
        this.students = students;
        this.people = people;
        this.teachers = teachers;
        this.courses = courses;
    }

    @Transactional
    public StudentResponse create(StudentRequest r) {
        Student s = build(r);
        return StudentResponse.from(students.save(s));
    }

    /**
     * PERSISTENCE BY REACHABILITY: only the root Student is saved. Its Enrollments and their Results are
     * persisted automatically because they are reachable from the root (cascade ALL).
     */
    @Transactional
    public TranscriptResponse createWithGraph(StudentGraphRequest req) {
        Student s = build(req.student());
        if (req.enrollments() != null) {
            for (StudentGraphRequest.EnrollmentItem item : req.enrollments()) {
                Course c = courses.findById(item.courseOid())
                        .orElseThrow(() -> new NotFoundException("Course", item.courseOid()));
                Enrollment e = s.enroll(c);
                if (item.marks() != null) {
                    e.recordResult(item.marks(), item.remarks());
                }
            }
        }
        students.save(s); // one save call for the whole graph
        return TranscriptResponse.from(s);
    }

    /** Polymorphic retrieval: type = null returns all subclasses, otherwise only the requested subclass. */
    @Transactional(readOnly = true)
    public List<StudentResponse> findAll(String type) {
        List<? extends Student> list;
        if (type == null || type.isBlank()) {
            list = students.findAll();
        } else if ("UNDERGRADUATE".equalsIgnoreCase(type)) {
            list = students.findAllUndergraduates();
        } else if ("POSTGRADUATE".equalsIgnoreCase(type)) {
            list = students.findAllPostgraduates();
        } else {
            throw new BusinessRuleException("type must be UNDERGRADUATE or POSTGRADUATE");
        }
        return list.stream().map(StudentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(String oid) {
        return StudentResponse.from(find(oid));
    }

    @Transactional
    public StudentResponse update(String oid, StudentRequest r) {
        Student s = find(oid);
        VersionCheck.verify(s, r.version());
        if (people.existsByEmailAndOidNot(r.email(), oid)) {
            throw new ConflictException("Email already in use: " + r.email());
        }
        if (students.existsByRollNoAndOidNot(r.rollNo(), oid)) {
            throw new ConflictException("Roll number already in use: " + r.rollNo());
        }
        s.updateProfile(r.name(), r.email(), r.dateOfBirth(), AddressDto.toEntity(r.address()));
        s.updateAcademicInfo(r.rollNo(), r.enrollmentYear());
        if (s instanceof UndergraduateStudent ug) {
            ug.changeMajor(r.major());
        } else if (s instanceof PostgraduateStudent pg) {
            pg.updateResearch(r.thesisTitle(), findSupervisor(r.supervisorOid()));
        }
        students.flush();
        return StudentResponse.from(s);
    }

    /** Deleting the root also deletes the objects it owns (Enrollments and their Results). */
    @Transactional
    public void delete(String oid) {
        students.delete(find(oid));
    }

    /** POLYMORPHISM: calculateFee() resolves to the Undergraduate or Postgraduate implementation. */
    @Transactional(readOnly = true)
    public FeeResponse fee(String oid) {
        return FeeResponse.from(find(oid));
    }

    @Transactional(readOnly = true)
    public List<FeeResponse> allFees() {
        return students.findAll().stream().map(FeeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TranscriptResponse transcript(String oid) {
        return TranscriptResponse.from(find(oid));
    }

    /** ENCAPSULATION: the Student object decides whether the enrolment is allowed. */
    @Transactional
    public EnrollmentResponse enroll(String studentOid, String courseOid) {
        Student s = find(studentOid);
        Course c = courses.findById(courseOid).orElseThrow(() -> new NotFoundException("Course", courseOid));
        Enrollment e = s.enroll(c);
        students.flush();
        return EnrollmentResponse.from(e);
    }

    private Student build(StudentRequest r) {
        if (people.existsByEmail(r.email())) {
            throw new ConflictException("Email already in use: " + r.email());
        }
        if (students.existsByRollNo(r.rollNo())) {
            throw new ConflictException("Roll number already in use: " + r.rollNo());
        }
        String type = r.type() == null ? "" : r.type().toUpperCase();
        switch (type) {
            case "UNDERGRADUATE":
                return new UndergraduateStudent(r.name(), r.email(), r.dateOfBirth(),
                        AddressDto.toEntity(r.address()), r.rollNo(), r.enrollmentYear(), r.major());
            case "POSTGRADUATE":
                return new PostgraduateStudent(r.name(), r.email(), r.dateOfBirth(),
                        AddressDto.toEntity(r.address()), r.rollNo(), r.enrollmentYear(),
                        r.thesisTitle(), findSupervisor(r.supervisorOid()));
            default:
                throw new BusinessRuleException("type must be UNDERGRADUATE or POSTGRADUATE");
        }
    }

    private Teacher findSupervisor(String oid) {
        if (oid == null || oid.isBlank()) {
            return null;
        }
        return teachers.findById(oid).orElseThrow(() -> new NotFoundException("Teacher", oid));
    }

    private Student find(String oid) {
        return students.findById(oid).orElseThrow(() -> new NotFoundException("Student", oid));
    }
}
