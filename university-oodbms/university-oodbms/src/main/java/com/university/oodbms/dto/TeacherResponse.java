package com.university.oodbms.dto;

import java.time.LocalDate;
import java.util.Set;

import com.university.oodbms.domain.Teacher;

public record TeacherResponse(
        String oid,
        Long version,
        String role,
        String name,
        String email,
        LocalDate dateOfBirth,
        int age,
        AddressDto address,
        String employeeNo,
        String department,
        String designation,
        Set<String> specializations,
        int workloadCreditHours) {

    public static TeacherResponse from(Teacher t) {
        return new TeacherResponse(t.getOid(), t.getVersion(), t.getRole(), t.getName(), t.getEmail(),
                t.getDateOfBirth(), t.getAge(), AddressDto.from(t.getAddress()), t.getEmployeeNo(),
                t.getDepartment(), t.getDesignation(), Set.copyOf(t.getSpecializations()),
                t.workloadCreditHours());
    }
}
