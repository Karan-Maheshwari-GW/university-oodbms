package com.university.oodbms.dto;

import java.math.BigDecimal;

import com.university.oodbms.domain.Student;

public record FeeResponse(
        String studentOid,
        String name,
        String studentType,
        int totalCreditHours,
        BigDecimal feePerCreditHour,
        BigDecimal totalFee) {

    public static FeeResponse from(Student s) {
        return new FeeResponse(s.getOid(), s.getName(), s.getStudentType(), s.totalCreditHours(),
                s.feePerCreditHour(), s.calculateFee());
    }
}
