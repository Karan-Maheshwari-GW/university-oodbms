package com.university.oodbms.dto;

import java.math.BigDecimal;

import com.university.oodbms.domain.Result;

public record ResultResponse(
        String oid,
        Long version,
        String enrollmentOid,
        String studentName,
        String courseCode,
        BigDecimal marks,
        String grade,
        BigDecimal gradePoints,
        boolean passed,
        String remarks) {

    public static ResultResponse from(Result r) {
        if (r == null) {
            return null;
        }
        return new ResultResponse(r.getOid(), r.getVersion(), r.getEnrollment().getOid(),
                r.getEnrollment().getStudent().getName(), r.getEnrollment().getCourse().getCode(),
                r.getMarks(), r.getGrade(), r.getGradePoints(), r.isPassed(), r.getRemarks());
    }
}
