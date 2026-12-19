package com.university.oodbms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.university.oodbms.domain.Person;

public interface PersonRepository extends JpaRepository<Person, String> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndOidNot(String email, String oid);
}
