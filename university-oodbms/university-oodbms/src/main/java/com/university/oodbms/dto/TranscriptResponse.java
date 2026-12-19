package com.university.oodbms.dto;

import java.math.BigDecimal;
import java.util.List;

import com.university.oodbms.domain.Enrollment;
import com.university.oodbms.domain.Student;

public record TranscriptResponse(
        String studentOid,
        String name,
        String studentType,
        BigDecimal gpa,
        int totalCreditHours,
        BigDecimal totalFee,
        List<EnrollmentResponse> enrollments) {

    public static TranscriptResponse from(Student s) {
        List<EnrollmentResponse> list = s.getEnrollments().stream()
                .map(EnrollmentResponse::from)
                .toList();
        return new TranscriptResponse(s.getOid(), s.getName(), s.getStudentType(), s.calculateGpa(),
                s.totalCreditHours(), s.calculateFee(), list);
    }
}
