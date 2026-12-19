package com.university.oodbms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.CourseRequest;
import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.service.CourseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CourseResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{oid}")
    public CourseResponse get(@PathVariable String oid) {
        return service.get(oid);
    }

    @PutMapping("/{oid}")
    public CourseResponse update(@PathVariable String oid, @Valid @RequestBody CourseRequest request) {
        return service.update(oid, request);
    }

    @DeleteMapping("/{oid}")
    public Map<String, Object> delete(@PathVariable String oid) {
        service.delete(oid);
        return Map.of("message", "Course deleted together with owned enrollments and results", "oid", oid);
    }

    @GetMapping("/{oid}/students")
    public List<StudentResponse> students(@PathVariable String oid) {
        return service.students(oid);
    }
}
