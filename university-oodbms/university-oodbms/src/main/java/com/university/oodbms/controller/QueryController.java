package com.university.oodbms.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.university.oodbms.dto.CourseResponse;
import com.university.oodbms.dto.ResultResponse;
import com.university.oodbms.dto.StudentResponse;
import com.university.oodbms.service.QueryService;

@RestController
@RequestMapping("/api/queries")
public class QueryController {

    private final QueryService service;

    public QueryController(QueryService service) {
        this.service = service;
    }

    @GetMapping("/students-taught-by")
    public List<StudentResponse> studentsTaughtBy(@RequestParam String teacherName) {
        return service.studentsTaughtBy(teacherName);
    }

    @GetMapping("/top-students")
    public List<StudentResponse> topStudents(@RequestParam(defaultValue = "3") int limit) {
        return service.topStudents(limit);
    }

    @GetMapping("/failed-results")
    public List<ResultResponse> failedResults() {
        return service.failedResults();
    }

    @GetMapping("/courses-by-department")
    public List<CourseResponse> coursesByDepartment(@RequestParam String department) {
        return service.coursesByDepartment(department);
    }

    @GetMapping("/courses-with-seats")
    public List<CourseResponse> coursesWithSeats() {
        return service.coursesWithSeats();
    }
}
