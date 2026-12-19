package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.university.oodbms.exception.BusinessRuleException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Abstract subclass of Person; concrete subclasses are UndergraduateStudent and PostgraduateStudent.
 *
 * OODBMS concepts shown here:
 *  - INHERITANCE (Person -> Student -> UndergraduateStudent / PostgraduateStudent)
 *  - POLYMORPHISM (calculateFee() is declared here, implemented differently per subclass)
 *  - ENCAPSULATION (enrollments can only be changed through enroll()/removeEnrollment())
 *  - COMPLEX OBJECT / PERSISTENCE BY REACHABILITY (cascade ALL to Enrollment, which cascades to Result)
 */
@Entity
@Table(name = "student")
public abstract class Student extends Person {

    @Column(name = "roll_no", nullable = false, length = 30)
    private String rollNo;

    @Column(name = "enrollment_year")
    private int enrollmentYear;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Enrollment> enrollments = new LinkedHashSet<>();

    protected Student() {
    }

    protected Student(String name, String email, LocalDate dob, Address address, String rollNo, int enrollmentYear) {
        super(name, email, dob, address);
        this.rollNo = rollNo;
        this.enrollmentYear = enrollmentYear;
    }

    // ---------- polymorphic operations ----------

    @Override
    public String getRole() {
        return "STUDENT";
    }

    /** UNDERGRADUATE or POSTGRADUATE. */
    public abstract String getStudentType();

    /** Each subclass charges differently. */
    public abstract BigDecimal feePerCreditHour();

    /** POLYMORPHISM: same call, different behaviour per concrete class. */
    public abstract BigDecimal calculateFee();

    /** Subclass-specific attributes for API output. */
    public abstract Map<String, Object> typeSpecificDetails();

    // ---------- encapsulated behaviour ----------

    public void updateAcademicInfo(String rollNo, int enrollmentYear) {
        this.rollNo = rollNo;
        this.enrollmentYear = enrollmentYear;
    }

    /** The only way to enrol a student: the object protects its own business rules. */
    public Enrollment enroll(Course course) {
        Optional<Enrollment> existing = enrollments.stream()
                .filter(e -> e.getCourse().equals(course))
                .findFirst();

        if (existing.isPresent()) {
            Enrollment e = existing.get();
            if (e.getStatus() != EnrollmentStatus.DROPPED) {
                throw new BusinessRuleException(
                        getName() + " is already enrolled in " + course.getCode());
            }
            if (course.isFull()) {
                throw new BusinessRuleException("Course " + course.getCode() + " is full");
            }
            e.reactivate();
            return e;
        }

        if (course.isFull()) {
            throw new BusinessRuleException("Course " + course.getCode() + " is full");
        }
        Enrollment enrollment = new Enrollment(this, course);
        enrollments.add(enrollment);
        course.addEnrollmentInternal(enrollment);
        return enrollment;
    }

    /** Hard removal of an enrollment (orphanRemoval deletes it, and its Result, from the database). */
    public void removeEnrollment(Enrollment enrollment) {
        if (enrollments.remove(enrollment)) {
            enrollment.getCourse().removeEnrollmentInternal(enrollment);
        }
    }

    public int totalCreditHours() {
        return enrollments.stream()
                .filter(e -> e.getStatus() != EnrollmentStatus.DROPPED)
                .mapToInt(e -> e.getCourse().getCreditHours())
                .sum();
    }

    protected BigDecimal baseTuition() {
        return feePerCreditHour().multiply(BigDecimal.valueOf(totalCreditHours()));
    }

    /** GPA is derived by navigating Student -> Enrollment -> (Course, Result). */
    public BigDecimal calculateGpa() {
        int credits = 0;
        BigDecimal points = BigDecimal.ZERO;
        for (Enrollment e : enrollments) {
            Result r = e.getResult();
            if (r == null || e.getStatus() == EnrollmentStatus.DROPPED) {
                continue;
            }
            int ch = e.getCourse().getCreditHours();
            credits += ch;
            points = points.add(r.getGradePoints().multiply(BigDecimal.valueOf(ch)));
        }
        if (credits == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return points.divide(BigDecimal.valueOf(credits), 2, RoundingMode.HALF_UP);
    }

    public Set<Enrollment> getEnrollments() {
        return Collections.unmodifiableSet(enrollments);
    }

    public String getRollNo() {
        return rollNo;
    }

    public int getEnrollmentYear() {
        return enrollmentYear;
    }
}
