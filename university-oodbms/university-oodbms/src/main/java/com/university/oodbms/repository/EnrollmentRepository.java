package com.university.oodbms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.university.oodbms.domain.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, String> {
}
