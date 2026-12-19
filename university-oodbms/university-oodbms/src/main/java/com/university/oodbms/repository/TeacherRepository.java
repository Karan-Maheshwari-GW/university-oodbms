package com.university.oodbms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.university.oodbms.domain.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, String> {
    boolean existsByEmployeeNo(String employeeNo);

    boolean existsByEmployeeNoAndOidNot(String employeeNo, String oid);
}
