package com.university.oodbms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.university.oodbms.domain.Course;

public interface CourseRepository extends JpaRepository<Course, String> {

    boolean existsByCode(String code);

    boolean existsByCodeAndOidNot(String code, String oid);

    @Query("select c from Course c where lower(c.teacher.department) = lower(:dept)")
    List<Course> findByTeacherDepartment(@Param("dept") String department);
}
