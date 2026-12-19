package com.university.oodbms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import com.university.oodbms.domain.Student;

public record StudentResponse(
        String oid,
        Long version,
        String role,
        String studentType,
        String name,
        String email,
        LocalDate dateOfBirth,
        int age,
        AddressDto address,
        String rollNo,
        int enrollmentYear,
        int totalCreditHours,
        BigDecimal gpa,
        Map<String, Object> details) {

    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getOid(), s.getVersion(), s.getRole(), s.getStudentType(), s.getName(),
                s.getEmail(), s.getDateOfBirth(), s.getAge(), AddressDto.from(s.getAddress()), s.getRollNo(),
                s.getEnrollmentYear(), s.totalCreditHours(), s.calculateGpa(), s.typeSpecificDetails());
    }
}
