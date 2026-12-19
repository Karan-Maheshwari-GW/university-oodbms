package com.university.oodbms.dto;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** "version" is optional; when supplied on update it is used for optimistic locking. */
public record TeacherRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        LocalDate dateOfBirth,
        AddressDto address,
        @NotBlank String employeeNo,
        String department,
        String designation,
        Set<String> specializations,
        Long version) {
}
