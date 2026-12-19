package com.university.oodbms.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.university.oodbms.service.ObjectGraphService;

/** Returns complex objects as navigable object graphs (depth 1-6, default 3). */
@RestController
@RequestMapping("/api/graph")
public class ObjectGraphController {

    private final ObjectGraphService service;

    public ObjectGraphController(ObjectGraphService service) {
        this.service = service;
    }

    @GetMapping("/students/{oid}")
    public Map<String, Object> student(@PathVariable String oid, @RequestParam(defaultValue = "3") int depth) {
        return service.studentGraph(oid, depth);
    }

    @GetMapping("/courses/{oid}")
    public Map<String, Object> course(@PathVariable String oid, @RequestParam(defaultValue = "3") int depth) {
        return service.courseGraph(oid, depth);
    }

    @GetMapping("/teachers/{oid}")
    public Map<String, Object> teacher(@PathVariable String oid, @RequestParam(defaultValue = "3") int depth) {
        return service.teacherGraph(oid, depth);
    }
}
