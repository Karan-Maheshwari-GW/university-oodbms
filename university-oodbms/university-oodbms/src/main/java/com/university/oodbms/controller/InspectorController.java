package com.university.oodbms.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.university.oodbms.exception.NotFoundException;

/**
 * Read-only "physical database viewer" used by the front end to show how objects are stored.
 * Only the nine known tables can be read (white-list), so no user input is ever put into SQL.
 */
@RestController
@RequestMapping("/api/inspector")
public class InspectorController {

    private static final Map<String, String> TABLES = new LinkedHashMap<>();
    private static final Map<String, String> ORDER = new LinkedHashMap<>();

    static {
        TABLES.put("person", "Class Person: state shared by every person");
        TABLES.put("teacher", "Subclass Teacher");
        TABLES.put("teacher_specialization", "Collection attribute of Teacher");
        TABLES.put("student", "Abstract class Student");
        TABLES.put("undergraduate_student", "Subclass UndergraduateStudent");
        TABLES.put("postgraduate_student", "Subclass PostgraduateStudent");
        TABLES.put("course", "Class Course (embedded Schedule)");
        TABLES.put("enrollment", "Association object Enrollment");
        TABLES.put("result", "Class Result (composed in Enrollment)");

        ORDER.put("person", "created_at desc");
        ORDER.put("course", "created_at desc");
        ORDER.put("enrollment", "created_at desc");
        ORDER.put("result", "created_at desc");
        ORDER.put("teacher", "oid");
        ORDER.put("student", "oid");
        ORDER.put("undergraduate_student", "oid");
        ORDER.put("postgraduate_student", "oid");
        ORDER.put("teacher_specialization", "teacher_oid");
    }

    private final JdbcTemplate jdbc;

    public InspectorController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Row count of every table. */
    @GetMapping("/tables")
    public List<Map<String, Object>> tables() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map.Entry<String, String> t : TABLES.entrySet()) {
            Long count = jdbc.queryForObject("select count(*) from " + t.getKey(), Long.class);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("table", t.getKey());
            m.put("description", t.getValue());
            m.put("rowCount", count);
            out.add(m);
        }
        return out;
    }

    /** Rows of one table (newest first where the table has created_at). */
    @GetMapping("/tables/{table}")
    public Map<String, Object> rows(@PathVariable String table, @RequestParam(defaultValue = "100") int limit) {
        if (!TABLES.containsKey(table)) {
            throw new NotFoundException("Table", table);
        }
        int max = Math.max(1, Math.min(limit, 500));
        List<Map<String, Object>> rows = jdbc.queryForList(
                "select * from " + table + " order by " + ORDER.get(table) + " limit " + max);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("table", table);
        m.put("description", TABLES.get(table));
        m.put("rows", rows);
        return m;
    }

    /** Every row, in every table, that belongs to the object with this OID (its physical representation). */
    @GetMapping("/objects/{oid}")
    public Map<String, Object> object(@PathVariable String oid) {
        Map<String, List<Map<String, Object>>> rows = new LinkedHashMap<>();
        put(rows, "person", "select * from person where oid = ?", oid);
        put(rows, "teacher", "select * from teacher where oid = ?", oid);
        put(rows, "teacher_specialization", "select * from teacher_specialization where teacher_oid = ?", oid);
        put(rows, "student", "select * from student where oid = ?", oid);
        put(rows, "undergraduate_student", "select * from undergraduate_student where oid = ?", oid);
        put(rows, "postgraduate_student", "select * from postgraduate_student where oid = ?", oid);
        put(rows, "course", "select * from course where oid = ?", oid);
        put(rows, "enrollment", "select * from enrollment where oid = ? or student_oid = ?", oid, oid);
        put(rows, "result",
                "select r.* from result r join enrollment e on e.oid = r.enrollment_oid "
                        + "where r.oid = ? or e.oid = ? or e.student_oid = ?", oid, oid, oid);
        if (rows.isEmpty()) {
            throw new NotFoundException("Stored object", oid);
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("oid", oid);
        m.put("tables", rows);
        return m;
    }

    private void put(Map<String, List<Map<String, Object>>> target, String table, String sql, Object... args) {
        List<Map<String, Object>> list = jdbc.queryForList(sql, args);
        if (!list.isEmpty()) {
            target.put(table, list);
        }
    }
}
