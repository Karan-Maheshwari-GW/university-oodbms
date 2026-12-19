package com.university.oodbms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.EnrollRequest;
import com.university.oodbms.dto.EnrollmentResponse;
import com.university.oodbms.dto.FeeResponse;
import com.university.oodbms.dto.StudentRequest;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.dto.TranscriptResponse;
import com.university.oodbms.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return service.create(request);
    }

    /** Optional ?type=UNDERGRADUATE|POSTGRADUATE: polymorphic query on the class hierarchy. */
    @GetMapping
    public List<StudentResponse> list(@RequestParam(required = false) String type) {
        return service.findAll(type);
    }

    /** Polymorphism: fee calculation differs per student class. */
    @GetMapping("/fees")
    public List<FeeResponse> allFees() {
        return service.allFees();
    }

    @GetMapping("/{oid}")
    public StudentResponse get(@PathVariable String oid) {
        return service.get(oid);
    }

    @PutMapping("/{oid}")
    public StudentResponse update(@PathVariable String oid, @Valid @RequestBody StudentRequest request) {
        return service.update(oid, request);
    }

    @DeleteMapping("/{oid}")
    public Map<String, Object> delete(@PathVariable String oid) {
        service.delete(oid);
        return Map.of("message", "Student deleted together with owned enrollments and results", "oid", oid);
    }

    @GetMapping("/{oid}/fee")
    public FeeResponse fee(@PathVariable String oid) {
        return service.fee(oid);
    }

    @GetMapping("/{oid}/transcript")
    public TranscriptResponse transcript(@PathVariable String oid) {
        return service.transcript(oid);
    }

    @PostMapping("/{oid}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@PathVariable String oid, @Valid @RequestBody EnrollRequest request) {
        return service.enroll(oid, request.courseOid());
    }
}
