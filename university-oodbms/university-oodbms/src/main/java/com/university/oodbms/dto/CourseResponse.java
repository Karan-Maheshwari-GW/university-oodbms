package com.university.oodbms.dto;

import java.math.BigDecimal;

import com.university.oodbms.domain.Course;

public record CourseResponse(
        String oid,
        Long version,
        String code,
        String title,
        int creditHours,
        int capacity,
        long enrolledCount,
        int availableSeats,
        boolean full,
        String teacherOid,
        String teacherName,
        ScheduleDto schedule,
        BigDecimal averageMarks) {

    public static CourseResponse from(Course c) {
        return new CourseResponse(c.getOid(), c.getVersion(), c.getCode(), c.getTitle(), c.getCreditHours(),
                c.getCapacity(), c.activeEnrollmentCount(), c.availableSeats(), c.isFull(),
                c.getTeacher() == null ? null : c.getTeacher().getOid(),
                c.getTeacher() == null ? null : c.getTeacher().getName(),
                ScheduleDto.from(c.getSchedule()), c.averageMarks());
    }
}
