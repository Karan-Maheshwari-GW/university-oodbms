import { useEffect, useState } from "react";
import { api, shortOid } from "../api";
import { Section, Notice, Field, DataTable, Json, StoredRows } from "../components/ui.jsx";

const emptyForm = {
  type: "UNDERGRADUATE",
  name: "",
  email: "",
  dateOfBirth: "2004-01-01",
  city: "Karachi",
  rollNo: "",
  enrollmentYear: 2026,
  major: "Computer Science",
  thesisTitle: "",
  supervisorOid: "",
};

export default function Students() {
  const [form, setForm] = useState(emptyForm);
  const [students, setStudents] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [filter, setFilter] = useState("");
  const [notice, setNotice] = useState(null);
  const [inspect, setInspect] = useState(null); // { oid, title, stored, graph, response }

  async function load() {
    try {
      const q = filter ? `?type=${filter}` : "";
      const [list, fees] = await Promise.all([api.get("/api/students" + q), api.get("/api/students/fees")]);
      const feeByOid = Object.fromEntries(fees.map((f) => [f.studentOid, f.totalFee]));
      setStudents(list.map((s) => ({ ...s, fee: feeByOid[s.oid] })));
    } catch (e) {
      setNotice({ type: "error", text: e.message });
    }
  }

  useEffect(() => {
    load();
  }, [filter]);
  useEffect(() => {
    api.get("/api/teachers").then(setTeachers).catch(() => {});
  }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    const body = {
      type: form.type,
      name: form.name,
      email: form.email,
      dateOfBirth: form.dateOfBirth,
      address: { street: "", city: form.city, country: "Pakistan" },
      rollNo: form.rollNo,
      enrollmentYear: Number(form.enrollmentYear),
    };
    if (form.type === "UNDERGRADUATE") body.major = form.major;
    else {
      body.thesisTitle = form.thesisTitle;
      body.supervisorOid = form.supervisorOid || null;
    }
    try {
      const created = await api.post("/api/students", body);
      setNotice({ type: "ok", text: `Object saved. OID = ${created.oid}` });
      await showObject(created.oid, "Just created: " + created.name, created);
      setForm({ ...emptyForm, type: form.type });
      load();
    } catch (err) {
      setNotice({ type: "error", text: `${err.status || ""} ${err.message}` });
    }
  }

  async function showObject(oid, title, response) {
    try {
      const [stored, graph] = await Promise.all([api.get(`/api/inspector/objects/${oid}`), api.get(`/api/graph/students/${oid}?depth=2`)]);
      setInspect({ oid, title, stored: stored.tables, graph, response });
    } catch (err) {
      setNotice({ type: "error", text: err.message });
    }
  }

  async function remove(s) {
    if (!window.confirm(`Delete ${s.name}? Their enrollments and results are deleted too (cascade).`)) return;
    try {
      await api.del(`/api/students/${s.oid}`);
      setNotice({ type: "ok", text: `Deleted ${s.name}. Check the Live Database tab: rows in every related table are gone.` });
      if (inspect && inspect.oid === s.oid) setInspect(null);
      load();
    } catch (err) {
      setNotice({ type: "error", text: err.message });
    }
  }

  const isUg = form.type === "UNDERGRADUATE";

  return (
    <>
      <Notice notice={notice} />
      <div className="grid-2">
        <Section title="Add a student object" hint="POST /api/students  (type decides which subclass is created)">
          <form onSubmit={submit} className="form">
            <Field label="Class (type)">
              <select value={form.type} onChange={set("type")}>
                <option value="UNDERGRADUATE">UndergraduateStudent</option>
                <option value="POSTGRADUATE">PostgraduateStudent</option>
              </select>
            </Field>
            <Field label="Name"><input required value={form.name} onChange={set("name")} /></Field>
            <Field label="Email"><input required type="email" value={form.email} onChange={set("email")} /></Field>
            <Field label="Date of birth"><input type="date" value={form.dateOfBirth} onChange={set("dateOfBirth")} /></Field>
            <Field label="City (embedded Address)"><input value={form.city} onChange={set("city")} /></Field>
            <Field label="Roll no"><input required value={form.rollNo} onChange={set("rollNo")} placeholder="UG-2026-300" /></Field>
            <Field label="Enrollment year"><input type="number" value={form.enrollmentYear} onChange={set("enrollmentYear")} /></Field>
            {isUg ? (
              <Field label="Major"><input value={form.major} onChange={set("major")} /></Field>
            ) : (
              <>
                <Field label="Thesis title"><input value={form.thesisTitle} onChange={set("thesisTitle")} /></Field>
                <Field label="Supervisor (reference to Teacher)">
                  <select value={form.supervisorOid} onChange={set("supervisorOid")}>
                    <option value="">- none -</option>
                    {teachers.map((t) => (
                      <option key={t.oid} value={t.oid}>{t.name}</option>
                    ))}
                  </select>
                </Field>
              </>
            )}
            <button className="primary" type="submit">Save object</button>
          </form>
        </Section>

        <Section
          title={inspect ? "How the object is stored: " + inspect.title : "How the object is stored"}
          hint="Physical rows read from MySQL through GET /api/inspector/objects/{oid}"
        >
          {!inspect ? (
            <p className="empty">Add a student, or press Inspect in the list, to see the rows created in each table of the class hierarchy.</p>
          ) : (
            <>
              <p className="steps">
                <b>OID</b> <code>{inspect.oid}</code>
                <br />
                One object became one row in <b>every table of its class hierarchy</b> (class-table inheritance), all linked by the same OID. Enrollments and results (if any) are separate rows reachable from the student.
              </p>
              <StoredRows tables={inspect.stored} />
              <details>
                <summary>Object graph (depth 2) from GET /api/graph/students/{"{oid}"}</summary>
                <Json data={inspect.graph} height={260} />
              </details>
            </>
          )}
        </Section>
      </div>

      <Section
        title="All students (polymorphic query)"
        hint="GET /api/students and GET /api/students/fees: the fee is computed by each subclass's calculateFee()"
        right={
          <select value={filter} onChange={(e) => setFilter(e.target.value)}>
            <option value="">All subclasses</option>
            <option value="UNDERGRADUATE">Only UndergraduateStudent</option>
            <option value="POSTGRADUATE">Only PostgraduateStudent</option>
          </select>
        }
      >
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>OID</th><th>Class</th><th>Name</th><th>Roll no</th><th>Credits</th><th>GPA</th><th>Fee</th><th></th>
              </tr>
            </thead>
            <tbody>
              {students.map((s) => (
                <tr key={s.oid}>
                  <td><code title={s.oid}>{shortOid(s.oid)}</code></td>
                  <td><span className={"badge " + (s.studentType === "UNDERGRADUATE" ? "ug" : "pg")}>{s.studentType}</span></td>
                  <td>{s.name}</td>
                  <td>{s.rollNo}</td>
                  <td>{s.totalCreditHours}</td>
                  <td>{s.gpa}</td>
                  <td>{s.fee}</td>
                  <td className="actions">
                    <button onClick={() => showObject(s.oid, s.name, s)}>Inspect</button>
                    <button className="danger" onClick={() => remove(s)}>Delete</button>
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
