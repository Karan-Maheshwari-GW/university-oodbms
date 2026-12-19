package com.university.oodbms.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollRequest(@NotBlank String courseOid) {
}
