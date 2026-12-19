package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.university.oodbms.exception.BusinessRuleException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * ENCAPSULATION: grade and grade points are never set from outside; they are derived from the marks
 * by the object itself inside applyMarks().
 */
@Entity
@Table(name = "result")
public class Result extends BaseObject {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_oid", nullable = false)
    private Enrollment enrollment;

    @Column(name = "marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(name = "grade", nullable = false, length = 2)
    private String grade;

    @Column(name = "grade_points", nullable = false, precision = 3, scale = 2)
    private BigDecimal gradePoints;

    @Column(name = "remarks", length = 255)
    private String remarks;

    protected Result() {
    }

    Result(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    void applyMarks(BigDecimal newMarks, String newRemarks) {
        if (newMarks == null || newMarks.compareTo(BigDecimal.ZERO) < 0 || newMarks.compareTo(HUNDRED) > 0) {
            throw new BusinessRuleException("Marks must be between 0 and 100");
        }
        this.marks = newMarks.setScale(2, RoundingMode.HALF_UP);
        this.remarks = newRemarks;
        computeGrade();
    }

    private void computeGrade() {
        double m = marks.doubleValue();
        if (m >= 85) {
            grade = "A";
            gradePoints = new BigDecimal("4.00");
        } else if (m >= 70) {
            grade = "B";
            gradePoints = new BigDecimal("3.00");
        } else if (m >= 55) {
            grade = "C";
            gradePoints = new BigDecimal("2.00");
        } else if (m >= 50) {
            grade = "D";
            gradePoints = new BigDecimal("1.00");
        } else {
            grade = "F";
            gradePoints = new BigDecimal("0.00");
        }
    }

    public boolean isPassed() {
        return !"F".equals(grade);
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public BigDecimal getMarks() {
        return marks;
    }

    public String getGrade() {
        return grade;
    }

    public BigDecimal getGradePoints() {
        return gradePoints;
    }

    public String getRemarks() {
        return remarks;
    }
}
