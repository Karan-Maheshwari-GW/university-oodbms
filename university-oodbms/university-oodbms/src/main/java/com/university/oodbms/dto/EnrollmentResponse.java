package com.university.oodbms.dto;

import java.time.LocalDate;

import com.university.oodbms.domain.Enrollment;

public record EnrollmentResponse(
        String oid,
        Long version,
        String studentOid,
        String studentName,
        String courseOid,
        String courseCode,
        String courseTitle,
        LocalDate enrolledOn,
        String status,
        ResultResponse result) {

    public static EnrollmentResponse from(Enrollment e) {
        return new EnrollmentResponse(e.getOid(), e.getVersion(), e.getStudent().getOid(),
                e.getStudent().getName(), e.getCourse().getOid(), e.getCourse().getCode(),
                e.getCourse().getTitle(), e.getEnrolledOn(), e.getStatus().name(),
                ResultResponse.from(e.getResult()));
    }
}
