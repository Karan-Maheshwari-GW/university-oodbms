package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Association object: resolves the many-to-many relationship Student <-> Course.
 * It is a first-class object with its own OID, state (status, date) and a nested Result.
 */
@Entity
@Table(name = "enrollment")
public class Enrollment extends BaseObject {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_oid", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_oid", nullable = false)
    private Course course;

    @Column(name = "enrolled_on", nullable = false)
    private LocalDate enrolledOn;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EnrollmentStatus status;

    /** Composition: the Result cannot exist without its Enrollment (cascade + orphan removal). */
    @OneToOne(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Result result;

    protected Enrollment() {
    }

    Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.enrolledOn = LocalDate.now();
        this.status = EnrollmentStatus.ENROLLED;
    }

    void reactivate() {
        this.status = EnrollmentStatus.ENROLLED;
        this.enrolledOn = LocalDate.now();
    }

    public void drop() {
        if (result != null) {
            throw new com.university.oodbms.exception.BusinessRuleException(
                    "Cannot drop a course that already has a result. Clear the result first.");
        }
        this.status = EnrollmentStatus.DROPPED;
    }

    public Result recordResult(BigDecimal marks, String remarks) {
        if (status == EnrollmentStatus.DROPPED) {
            throw new com.university.oodbms.exception.BusinessRuleException(
                    "Cannot record a result for a dropped enrollment");
        }
        if (result == null) {
            result = new Result(this);
        }
        result.applyMarks(marks, remarks);
        this.status = EnrollmentStatus.COMPLETED;
        return result;
    }

    /** Removing the reference deletes the Result row (orphan removal). */
    public void clearResult() {
        this.result = null;
        if (status == EnrollmentStatus.COMPLETED) {
            this.status = EnrollmentStatus.ENROLLED;
        }
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public Result getResult() {
        return result;
    }
}
