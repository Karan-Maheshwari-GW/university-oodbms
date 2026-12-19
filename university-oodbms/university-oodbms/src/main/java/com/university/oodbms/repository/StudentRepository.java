package com.university.oodbms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.university.oodbms.domain.PostgraduateStudent;
import com.university.oodbms.domain.Student;
import com.university.oodbms.domain.UndergraduateStudent;

public interface StudentRepository extends JpaRepository<Student, String> {

    boolean existsByRollNo(String rollNo);

    boolean existsByRollNoAndOidNot(String rollNo, String oid);

    /** Polymorphic queries: query a subclass and get only that subclass. */
    @Query("select s from UndergraduateStudent s")
    List<UndergraduateStudent> findAllUndergraduates();

    @Query("select s from PostgraduateStudent s")
    List<PostgraduateStudent> findAllPostgraduates();

    @Query("select count(p) from PostgraduateStudent p where p.supervisor.oid = :teacherOid")
    long countSupervisedBy(@Param("teacherOid") String teacherOid);

    /** Whole object graph in one query: Student -> Enrollment -> (Result, Course). */
    @Query("select distinct s from Student s "
            + "left join fetch s.enrollments e "
            + "left join fetch e.result "
            + "left join fetch e.course")
    List<Student> findAllWithGraph();

    /** Path navigation through object references: Enrollment -> Course -> Teacher. */
    @Query("select distinct e.student from Enrollment e "
            + "where lower(e.course.teacher.name) like lower(concat('%', :name, '%'))")
    List<Student> findTaughtBy(@Param("name") String teacherName);
}
