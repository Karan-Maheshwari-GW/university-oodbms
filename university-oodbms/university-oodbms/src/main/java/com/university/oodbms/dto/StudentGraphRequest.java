package com.university.oodbms.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** A whole object graph in one request: Student -> Enrollments -> Results. */
public record StudentGraphRequest(
        @Valid @NotNull StudentRequest student,
        @Valid List<EnrollmentItem> enrollments) {

    public record EnrollmentItem(@NotBlank String courseOid, BigDecimal marks, String remarks) {
    }
}
