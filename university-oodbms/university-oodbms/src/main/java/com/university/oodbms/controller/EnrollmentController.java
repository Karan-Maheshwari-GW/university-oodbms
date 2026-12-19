package com.university.oodbms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.EnrollmentResponse;
import com.university.oodbms.dto.ResultRequest;
import com.university.oodbms.dto.ResultResponse;
import com.university.oodbms.service.EnrollmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping("/enrollments")
    public List<EnrollmentResponse> list() {
        return service.findAll();
    }

    @GetMapping("/enrollments/{oid}")
    public EnrollmentResponse get(@PathVariable String oid) {
        return service.get(oid);
    }

    /** Creates or updates the nested Result object; grade is derived by the object itself. */
    @PutMapping("/enrollments/{oid}/result")
    public EnrollmentResponse recordResult(@PathVariable String oid, @Valid @RequestBody ResultRequest request) {
        return service.recordResult(oid, request);
    }

    @DeleteMapping("/enrollments/{oid}/result")
    public EnrollmentResponse clearResult(@PathVariable String oid) {
        return service.clearResult(oid);
    }

    @PatchMapping("/enrollments/{oid}/drop")
    public EnrollmentResponse drop(@PathVariable String oid) {
        return service.drop(oid);
    }

    @DeleteMapping("/enrollments/{oid}")
    public Map<String, Object> delete(@PathVariable String oid) {
        service.delete(oid);
        return Map.of("message", "Enrollment deleted together with its result", "oid", oid);
    }

    @GetMapping("/results")
    public List<ResultResponse> results() {
        return service.allResults();
    }

    @GetMapping("/results/{oid}")
    public ResultResponse result(@PathVariable String oid) {
        return service.getResult(oid);
    }

    @DeleteMapping("/results/{oid}")
    public Map<String, Object> deleteResult(@PathVariable String oid) {
        service.deleteResult(oid);
        return Map.of("message", "Result deleted", "oid", oid);
    }
}
