package com.university.oodbms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CourseRequest(
        @NotBlank String code,
        @NotBlank String title,
        @Min(1) int creditHours,
        @Min(1) int capacity,
        String teacherOid,
        ScheduleDto schedule,
        Long version) {
}
