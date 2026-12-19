package com.university.oodbms.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.TeacherRequest;
import com.university.oodbms.dto.TeacherResponse;
import com.university.oodbms.service.TeacherService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService service;

    public TeacherController(TeacherService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponse create(@Valid @RequestBody TeacherRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<TeacherResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{oid}")
    public TeacherResponse get(@PathVariable String oid) {
        return service.get(oid);
    }

    @PutMapping("/{oid}")
    public TeacherResponse update(@PathVariable String oid, @Valid @RequestBody TeacherRequest request) {
        return service.update(oid, request);
    }

    @DeleteMapping("/{oid}")
    public Map<String, Object> delete(@PathVariable String oid) {
        service.delete(oid);
        return Map.of("message", "Teacher deleted", "oid", oid);
    }

    @GetMapping("/{oid}/courses")
    public List<CourseResponse> courses(@PathVariable String oid) {
        return service.courses(oid);
    }
}
