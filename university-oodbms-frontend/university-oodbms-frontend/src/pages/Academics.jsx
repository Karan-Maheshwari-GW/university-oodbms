import { useEffect, useState } from "react";
import { api, shortOid } from "../api";
import { Section, Notice, Field, DataTable } from "../components/ui.jsx";

export default function Academics() {
  const [teachers, setTeachers] = useState([]);
  const [courses, setCourses] = useState([]);
  const [students, setStudents] = useState([]);
  const [enrollments, setEnrollments] = useState([]);
  const [notice, setNotice] = useState(null);
  const [marks, setMarks] = useState({});

  const [tForm, setTForm] = useState({ name: "", email: "", employeeNo: "", department: "Computer Science" });
  const [cForm, setCForm] = useState({ code: "", title: "", creditHours: 3, capacity: 30, teacherOid: "" });
  const [eForm, setEForm] = useState({ studentOid: "", courseOid: "" });

  async function load() {
    try {
      const [t, c, s, e] = await Promise.all([
        api.get("/api/teachers"),
        api.get("/api/courses"),
        api.get("/api/students"),
        api.get("/api/enrollments"),
      ]);
      setTeachers(t);
      setCourses(c);
      setStudents(s);
      setEnrollments(e);
    } catch (err) {
      setNotice({ type: "error", text: err.message });
    }
  }
  useEffect(() => {
    load();
  }, []);

  async function run(fn, okText) {
    try {
      await fn();
      setNotice({ type: "ok", text: okText });
      load();
    } catch (err) {
      setNotice({ type: "error", text: `${err.status || ""} ${err.message}` });
    }
  }

  const addTeacher = (e) => {
    e.preventDefault();
    run(() => api.post("/api/teachers", { ...tForm, designation: "Lecturer", specializations: [] }), "Teacher object saved.");
  };
  const addCourse = (e) => {
    e.preventDefault();
    run(
      () =>
        api.post("/api/courses", {
          code: cForm.code,
          title: cForm.title,
          creditHours: Number(cForm.creditHours),
          capacity: Number(cForm.capacity),
          teacherOid: cForm.teacherOid || null,
          schedule: { dayOfWeek: "MONDAY", startTime: "09:00", endTime: "10:30", room: "A-101" },
        }),
      "Course object saved."
    );
  };
  const enroll = (e) => {
    e.preventDefault();
    run(() => api.post(`/api/students/${eForm.studentOid}/enrollments`, { courseOid: eForm.courseOid }), "Enrollment object created by Student.enroll().");
  };

  return (
    <>
      <Notice notice={notice} />
      <div className="grid-2">
        <Section title="Teachers" hint="POST /api/teachers, GET /api/teachers">
          <form onSubmit={addTeacher} className="form inline">
            <input required placeholder="Name" value={tForm.name} onChange={(e) => setTForm({ ...tForm, name: e.target.value })} />
            <input required type="email" placeholder="Email" value={tForm.email} onChange={(e) => setTForm({ ...tForm, email: e.target.value })} />
            <input required placeholder="Employee no" value={tForm.employeeNo} onChange={(e) => setTForm({ ...tForm, employeeNo: e.target.value })} />
            <input placeholder="Department" value={tForm.department} onChange={(e) => setTForm({ ...tForm, department: e.target.value })} />
            <button className="primary">Add teacher</button>
          </form>
          <DataTable
            rows={teachers.map((t) => ({ oid: shortOid(t.oid), name: t.name, department: t.department, workload: t.workloadCreditHours }))}
            maxHeight={220}
          />
        </Section>

        <Section title="Courses" hint="POST /api/courses (Course holds a reference to its Teacher)">
          <form onSubmit={addCourse} className="form inline">
            <input required placeholder="Code (CS501)" value={cForm.code} onChange={(e) => setCForm({ ...cForm, code: e.target.value })} />
            <input required placeholder="Title" value={cForm.title} onChange={(e) => setCForm({ ...cForm, title: e.target.value })} />
            <input type="number" min="1" title="Credit hours" value={cForm.creditHours} onChange={(e) => setCForm({ ...cForm, creditHours: e.target.value })} />
            <input type="number" min="1" title="Capacity" value={cForm.capacity} onChange={(e) => setCForm({ ...cForm, capacity: e.target.value })} />
            <select value={cForm.teacherOid} onChange={(e) => setCForm({ ...cForm, teacherOid: e.target.value })}>
              <option value="">Teacher...</option>
              {teachers.map((t) => (
                <option key={t.oid} value={t.oid}>{t.name}</option>
              ))}
            </select>
            <button className="primary">Add course</button>
          </form>
          <DataTable
            rows={courses.map((c) => ({ code: c.code, title: c.title, credits: c.creditHours, seats: `${c.enrolledCount}/${c.capacity}`, teacher: c.teacherName, full: c.full ? "FULL" : "" }))}
            maxHeight={220}
          />
        </Section>
      </div>

      <Section title="Enroll a student in a course" hint="POST /api/students/{oid}/enrollments. The Student object enforces the rules: a full course or a duplicate gives HTTP 422.">
        <form onSubmit={enroll} className="form inline">
          <select required value={eForm.studentOid} onChange={(e) => setEForm({ ...eForm, studentOid: e.target.value })}>
            <option value="">Student...</option>
            {students.map((s) => (
              <option key={s.oid} value={s.oid}>{s.name} ({s.rollNo})</option>
            ))}
          </select>
          <select required value={eForm.courseOid} onChange={(e) => setEForm({ ...eForm, courseOid: e.target.value })}>
            <option value="">Course...</option>
            {courses.map((c) => (
              <option key={c.oid} value={c.oid}>{c.code} {c.full ? "(FULL)" : ""}</option>
            ))}
          </select>
          <button className="primary">Enroll</button>
        </form>
      </Section>

      <Section title="Enrollments and results" hint="PUT /api/enrollments/{oid}/result: the Result object derives the grade itself">
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Student</th><th>Course</th><th>Status</th><th>Marks</th><th>Grade</th><th>Set marks (0-100)</th><th></th></tr>
            </thead>
            <tbody>
              {enrollments.map((e) => (
                <tr key={e.oid}>
                  <td>{e.studentName}</td>
                  <td>{e.courseCode}</td>
                  <td><span className={"badge st-" + e.status}>{e.status}</span></td>
                  <td>{e.result ? e.result.marks : ""}</td>
                  <td>{e.result ? e.result.grade : ""}</td>
                  <td>
                    <input
                      className="small"
                      type="number"
                      min="0"
                      max="100"
                      value={marks[e.oid] ?? ""}
                      onChange={(ev) => setMarks({ ...marks, [e.oid]: ev.target.value })}
                      disabled={e.status === "DROPPED"}
                    />
                  </td>
                  <td className="actions">
                    <button
                      disabled={e.status === "DROPPED" || marks[e.oid] === undefined || marks[e.oid] === ""}
                      onClick={() => run(() => api.put(`/api/enrollments/${e.oid}/result`, { marks: Number(marks[e.oid]), remarks: "Entered from UI" }), "Result saved and grade derived.")}
                    >
                      Save result
                    </button>
                    <button className="danger" onClick={() => run(() => api.del(`/api/enrollments/${e.oid}`), "Enrollment (and its result) deleted.")}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Section>
    </>
  );
}
