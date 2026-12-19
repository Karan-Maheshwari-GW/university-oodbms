package com.university.oodbms.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.StudentGraphRequest;
import com.university.oodbms.dto.TranscriptResponse;
import com.university.oodbms.exception.DemoRollbackException;
import com.university.oodbms.repository.StudentRepository;
import com.university.oodbms.service.PersistenceDemoService;
import com.university.oodbms.service.StudentService;

import jakarta.validation.Valid;

/** Endpoints that demonstrate how objects become persistent, change, and disappear. */
@RestController
@RequestMapping("/api/persistence")
public class PersistenceController {

    private final StudentService studentService;
    private final PersistenceDemoService demo;
    private final StudentRepository students;

    public PersistenceController(StudentService studentService, PersistenceDemoService demo,
                                 StudentRepository students) {
        this.studentService = studentService;
        this.demo = demo;
        this.students = students;
    }

    /** Persistence by reachability: save ONE root object, the reachable objects are saved with it. */
    @PostMapping("/by-reachability")
    @ResponseStatus(HttpStatus.CREATED)
    public TranscriptResponse byReachability(@Valid @RequestBody StudentGraphRequest request) {
        return studentService.createWithGraph(request);
    }

    @PostMapping("/lifecycle-demo")
    public List<Map<String, Object>> lifecycle() {
        return demo.lifecycleDemo();
    }

    /** fail=true -> rolled back, nothing stored. fail=false -> committed. */
    @PostMapping("/transaction-demo")
    public Map<String, Object> transaction(@RequestParam(defaultValue = "true") boolean fail) {
        long before = students.count();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("failRequested", fail);
        out.put("studentsBefore", before);
        try {
            String oid = demo.createStudentInTransaction(fail);
            out.put("outcome", "COMMITTED");
            out.put("createdStudentOid", oid);
        } catch (DemoRollbackException ex) {
            out.put("outcome", "ROLLED_BACK");
            out.put("reason", ex.getMessage());
        }
        out.put("studentsAfter", students.count());
        return out;
    }
}
