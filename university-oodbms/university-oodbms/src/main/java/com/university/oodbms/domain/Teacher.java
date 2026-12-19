package com.university.oodbms.domain;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** Subclass of Person (Faculty). Holds a collection attribute and references to Course objects. */
@Entity
@Table(name = "teacher")
public class Teacher extends Person {

    @Column(name = "employee_no", nullable = false, length = 30)
    private String employeeNo;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "designation", length = 80)
    private String designation;

    /** Collection-valued attribute (complex object). */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "teacher_specialization", joinColumns = @JoinColumn(name = "teacher_oid"))
    @Column(name = "specialization", length = 100)
    private Set<String> specializations = new LinkedHashSet<>();

    /** Object reference (one-to-many). Courses have their own lifecycle, so no cascade here. */
    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    private Set<Course> courses = new LinkedHashSet<>();

    protected Teacher() {
    }

    public Teacher(String name, String email, LocalDate dob, Address address,
                   String employeeNo, String department, String designation, Set<String> specializations) {
        super(name, email, dob, address);
        this.employeeNo = employeeNo;
        this.department = department;
        this.designation = designation;
        if (specializations != null) {
            this.specializations.addAll(specializations);
        }
    }

    @Override
    public String getRole() {
        return "TEACHER";
    }

    public void updateEmployment(String employeeNo, String department, String designation, Set<String> specializations) {
        this.employeeNo = employeeNo;
        this.department = department;
        this.designation = designation;
        this.specializations.clear();
        if (specializations != null) {
            this.specializations.addAll(specializations);
        }
    }

    /** Behaviour that lives inside the object: workload = sum of credit hours of all taught courses. */
    public int workloadCreditHours() {
        return courses.stream().mapToInt(Course::getCreditHours).sum();
    }

    void addCourseInternal(Course c) {
        courses.add(c);
    }

    void removeCourseInternal(Course c) {
        courses.remove(c);
    }

    public Set<Course> getCourses() {
        return Collections.unmodifiableSet(courses);
    }

    public Set<String> getSpecializations() {
        return Collections.unmodifiableSet(specializations);
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public String getDepartment() {
        return department;
    }

    public String getDesignation() {
        return designation;
    }
}
