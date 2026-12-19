package com.university.oodbms.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * COMPLEX OBJECT: a Course contains a nested Schedule, references a Teacher and owns a collection of Enrollments.
 */
@Entity
@Table(name = "course")
public class Course extends BaseObject {

    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "credit_hours", nullable = false)
    private int creditHours;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_oid")
    private Teacher teacher;

    @Embedded
    private Schedule schedule;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Enrollment> enrollments = new LinkedHashSet<>();

    protected Course() {
    }

    public Course(String code, String title, int creditHours, int capacity, Schedule schedule) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.capacity = capacity;
        this.schedule = schedule;
    }

    public void update(String code, String title, int creditHours, int capacity, Schedule schedule) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.capacity = capacity;
        this.schedule = schedule;
    }

    /** Maintains both ends of the Teacher <-> Course relationship. Pass null to unassign. */
    public void assignTeacher(Teacher newTeacher) {
        if (this.teacher != null) {
            this.teacher.removeCourseInternal(this);
        }
        this.teacher = newTeacher;
        if (newTeacher != null) {
            newTeacher.addCourseInternal(this);
        }
    }

    // ---------- behaviour ----------

    public long activeEnrollmentCount() {
        return enrollments.stream().filter(e -> e.getStatus() != EnrollmentStatus.DROPPED).count();
    }

    public boolean isFull() {
        return activeEnrollmentCount() >= capacity;
    }

    public int availableSeats() {
        return (int) Math.max(0, capacity - activeEnrollmentCount());
    }

    /** Average of all recorded marks, or null when no results exist yet. */
    public BigDecimal averageMarks() {
        List<BigDecimal> marks = enrollments.stream()
                .filter(e -> e.getResult() != null)
                .map(e -> e.getResult().getMarks())
                .collect(Collectors.toList());
        if (marks.isEmpty()) {
            return null;
        }
        BigDecimal sum = marks.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(marks.size()), 2, RoundingMode.HALF_UP);
    }

    void addEnrollmentInternal(Enrollment e) {
        enrollments.add(e);
    }

    void removeEnrollmentInternal(Enrollment e) {
        enrollments.remove(e);
    }

    public Set<Enrollment> getEnrollments() {
        return Collections.unmodifiableSet(enrollments);
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public int getCapacity() {
        return capacity;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public Schedule getSchedule() {
        return schedule;
    }
}
