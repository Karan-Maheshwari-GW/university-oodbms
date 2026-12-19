package com.university.oodbms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.university.oodbms.domain.Enrollment;
import com.university.oodbms.domain.Result;
import com.university.oodbms.dto.EnrollmentResponse;
import com.university.oodbms.dto.ResultRequest;
import com.university.oodbms.dto.ResultResponse;
import com.university.oodbms.exception.NotFoundException;
import com.university.oodbms.repository.EnrollmentRepository;
import com.university.oodbms.repository.ResultRepository;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollments;
    private final ResultRepository results;

    public EnrollmentService(EnrollmentRepository enrollments, ResultRepository results) {
        this.enrollments = enrollments;
        this.results = results;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll() {
        return enrollments.findAll().stream().map(EnrollmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse get(String oid) {
        return EnrollmentResponse.from(find(oid));
    }

    /** The Enrollment object creates/updates its own nested Result and derives the grade. */
    @Transactional
    public EnrollmentResponse recordResult(String oid, ResultRequest r) {
        Enrollment e = find(oid);
        e.recordResult(r.marks(), r.remarks());
        enrollments.flush();
        return EnrollmentResponse.from(e);
    }

    /** Orphan removal: dropping the reference deletes the Result row. */
    @Transactional
    public EnrollmentResponse clearResult(String oid) {
        Enrollment e = find(oid);
        e.clearResult();
        enrollments.flush();
        return EnrollmentResponse.from(e);
    }

    /** Soft delete: object stays, lifecycle state becomes DROPPED. */
    @Transactional
    public EnrollmentResponse drop(String oid) {
        Enrollment e = find(oid);
        e.drop();
        enrollments.flush();
        return EnrollmentResponse.from(e);
    }

    /** Hard delete through the owning Student object (orphan removal). */
    @Transactional
    public void delete(String oid) {
        Enrollment e = find(oid);
        e.getStudent().removeEnrollment(e);
        enrollments.flush();
    }

    @Transactional(readOnly = true)
    public List<ResultResponse> allResults() {
        return results.findAll().stream().map(ResultResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ResultResponse getResult(String oid) {
        return ResultResponse.from(findResult(oid));
    }

    @Transactional
    public void deleteResult(String oid) {
        Result r = findResult(oid);
        r.getEnrollment().clearResult();
        enrollments.flush();
    }

    private Enrollment find(String oid) {
        return enrollments.findById(oid).orElseThrow(() -> new NotFoundException("Enrollment", oid));
    }

    private Result findResult(String oid) {
        return results.findById(oid).orElseThrow(() -> new NotFoundException("Result", oid));
    }
}
