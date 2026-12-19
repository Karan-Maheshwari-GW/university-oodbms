package com.university.oodbms.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.university.oodbms.domain.Schedule;

public record ScheduleDto(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, String room) {

    public static ScheduleDto from(Schedule s) {
        return s == null ? null : new ScheduleDto(s.getDayOfWeek(), s.getStartTime(), s.getEndTime(), s.getRoom());
    }

    public static Schedule toEntity(ScheduleDto d) {
        return d == null ? null : new Schedule(d.dayOfWeek(), d.startTime(), d.endTime(), d.room());
    }
}
