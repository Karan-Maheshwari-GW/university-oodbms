package com.university.oodbms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.university.oodbms.domain.Result;

public interface ResultRepository extends JpaRepository<Result, String> {

    @Query("select r from Result r where r.grade = 'F'")
    List<Result> findFailed();
}
