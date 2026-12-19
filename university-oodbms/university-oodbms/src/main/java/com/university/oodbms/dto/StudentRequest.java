package com.university.oodbms.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * One request type for both subclasses.
 * type = UNDERGRADUATE (uses major) or POSTGRADUATE (uses thesisTitle + supervisorOid).
 */
public record StudentRequest(
        @NotBlank String type,
        @NotBlank String name,
        @NotBlank @Email String email,
        LocalDate dateOfBirth,
        AddressDto address,
        @NotBlank String rollNo,
        int enrollmentYear,
        String major,
        String thesisTitle,
        String supervisorOid,
        Long version) {
}
