import { useEffect, useState } from "react";
import { api } from "../api";
import { Section, Json, DataTable, StoredRows, Field } from "../components/ui.jsx";

function Demo({ title, concept, children }) {
  return (
    <Section title={title} hint={concept}>
      {children}
    </Section>
  );
}

// Runs an async function, keeps result / error / loading state.
function useRun() {
  const [state, setState] = useState({ loading: false, result: null, error: null });
  async function run(fn) {
    setState({ loading: true, result: null, error: null });
    try {
      setState({ loading: false, result: await fn(), error: null });
    } catch (e) {
      setState({ loading: false, result: null, error: `${e.status || ""} ${e.message}` });
    }
  }
  return [state, run];
}

const Out = ({ s }) => (
  <>
    {s.loading && <p className="hint">Running...</p>}
    {s.error && <p className="notice error">{s.error}</p>}
  </>
);

const suffix = () => Math.random().toString(36).slice(2, 8);

function Identity() {
  const [s, run] = useRun();
  return (
    <Demo title="1. Object identity (OID)" concept="Objects with identical attribute values are still different objects because each has its own OID.">
      <button onClick={() => run(async () => {
        const list = await api.get("/api/students");
        const groups = {};
        list.forEach((x) => (groups[x.name] = [...(groups[x.name] || []), x]));
        return Object.entries(groups).filter(([, v]) => v.length > 1).map(([name, v]) => ({ name, objects: v.map((x) => ({ oid: x.oid, rollNo: x.rollNo, email: x.email })) }));
      })}>Find students with the same name</button>
      <Out s={s} />
      {s.result && (s.result.length ? <Json data={s.result} height={220} /> : <p className="empty">No two students share a name.</p>)}
    </Demo>
  );
}

function Polymorphism() {
  const [s, run] = useRun();
  return (
    <Demo title="2. Polymorphism" concept="One call, calculateFee(), runs different code for UndergraduateStudent (credits x 150) and PostgraduateStudent (credits x 220 + 500).">
      <button onClick={() => run(() => api.get("/api/students/fees"))}>GET /api/students/fees</button>
      <Out s={s} />
      {s.result && <DataTable rows={s.result.map((f) => ({ name: f.name, class: f.studentType, credits: f.totalCreditHours, feePerCredit: f.feePerCreditHour, totalFee: f.totalFee }))} maxHeight={240} />}
    </Demo>
  );
}

function Graph({ students }) {
  const [s, run] = useRun();
  const [oid, setOid] = useState("");
  const [depth, setDepth] = useState(3);
  return (
    <Demo title="3. Complex object graph" concept="Follows references Student, Enrollment, Course, Teacher. Depth limit and cycle cutting stop endless loops ($ref nodes).">
      <div className="form inline">
        <select value={oid} onChange={(e) => setOid(e.target.value)}>
          <option value="">Student...</option>
          {students.map((x) => <option key={x.oid} value={x.oid}>{x.name} ({x.rollNo})</option>)}
        </select>
        <label className="field-inline">Depth {depth}
          <input type="range" min="1" max="5" value={depth} onChange={(e) => setDepth(e.target.value)} />
        </label>
        <button disabled={!oid} onClick={() => run(() => api.get(`/api/graph/students/${oid}?depth=${depth}`))}>Load graph</button>
      </div>
      <Out s={s} />
      <Json data={s.result} height={300} />
    </Demo>
  );
}

function Reachability() {
  const [s, run] = useRun();
  const [stored, setStored] = useState(null);
  const [msg, setMsg] = useState(null);
  const oid = s.result && s.result.studentOid;

  async function save() {
    setStored(null);
    setMsg(null);
    await run(async () => {
      const courses = (await api.get("/api/courses")).filter((c) => !c.full);
      if (courses.length < 2) throw new Error("Need at least two courses with free seats.");
      const sx = suffix();
      const res = await api.post("/api/persistence/by-reachability", {
        student: { type: "UNDERGRADUATE", name: "Graph Demo " + sx, email: `graph.${sx}@student.uni.edu`, dateOfBirth: "2005-01-01", address: { street: "", city: "Karachi", country: "Pakistan" }, rollNo: "GR-" + sx, enrollmentYear: 2026, major: "Computer Science" },
        enrollments: [{ courseOid: courses[0].oid, marks: 88, remarks: "Demo" }, { courseOid: courses[1].oid }],
      });
      setStored((await api.get(`/api/inspector/objects/${res.studentOid}`)).tables);
      return res;
    });
  }
  async function del() {
    await api.del(`/api/students/${oid}`);
    try {
      await api.get(`/api/inspector/objects/${oid}`);
    } catch {
      setMsg("Deleted: no rows are left in any table for this OID (cascade removed enrollments and results too).");
      setStored(null);
    }
  }
  return (
    <Demo title="4. Persistence by reachability" concept="Only the root Student is saved with one save() call. Its Enrollments and Results are stored automatically because they are reachable from it.">
      <div className="form inline">
        <button onClick={save}>Save one student graph</button>
        {oid && <button className="danger" onClick={del}>Delete the root (cascade)</button>}
      </div>
      <Out s={s} />
      {msg && <p className="notice ok">{msg}</p>}
      {stored && (<><p className="steps">Rows created by that single save:</p><StoredRows tables={stored} /></>)}
    </Demo>
  );
}

function Lifecycle() {
  const [s, run] = useRun();
  return (
    <Demo title="5. Object lifecycle and transparent persistence" concept="Transient, persistent, modified (no save call) and deleted. The server checks the real database after every step.">
      <button onClick={() => run(() => api.post("/api/persistence/lifecycle-demo"))}>Run lifecycle demo</button>
      <Out s={s} />
      {s.result && (
        <ol className="timeline">
          {s.result.map((st) => (
            <li key={st.step}>
              <b>{st.state}</b>
              <span>{st.action}</span>
              <small>in persistence context: {String(st.managedByPersistenceContext)} | row in database: {String(st.existsInDatabase)} | name in database: {String(st.nameInDatabase)}</small>
            </li>
          ))}
        </ol>
      )}
    </Demo>
  );
}

function Transaction() {
  const [s, run] = useRun();
  return (
    <Demo title="6. Transactions (atomicity)" concept="fail=true saves a student and then throws an error: everything is rolled back, so the counts do not change.">
      <div className="form inline">
        <button onClick={() => run(() => api.post("/api/persistence/transaction-demo?fail=true"))}>Run with failure (rollback)</button>
        <button onClick={() => run(() => api.post("/api/persistence/transaction-demo?fail=false"))}>Run successfully (commit)</button>
      </div>
      <Out s={s} />
      <Json data={s.result} />
    </Demo>
  );
}

function Locking({ students }) {
  const [s, run] = useRun();
  const [oid, setOid] = useState("");
  return (
    <Demo title="7. Optimistic concurrency control" concept="Two updates are sent with the same version number. The second one is stale, so the server answers 409 Conflict.">
      <div className="form inline">
        <select value={oid} onChange={(e) => setOid(e.target.value)}>
          <option value="">Student...</option>
          {students.map((x) => <option key={x.oid} value={x.oid}>{x.name} ({x.rollNo})</option>)}
        </select>
        <button disabled={!oid} onClick={() => run(async () => {
          const st = await api.get(`/api/students/${oid}`);
          const body = (name) => ({
            type: st.studentType, name, email: st.email, dateOfBirth: st.dateOfBirth, address: st.address, rollNo: st.rollNo,
            enrollmentYear: st.enrollmentYear, major: st.details.major, thesisTitle: st.details.thesisTitle, supervisorOid: st.details.supervisorOid, version: st.version,
          });
          const newName = st.name.endsWith(" (edited)") ? st.name.replace(" (edited)", "") : st.name + " (edited)";
          const steps = [{ step: "Loaded student", version: st.version }];
          const first = await api.put(`/api/students/${oid}`, body(newName));
          steps.push({ step: `Update #1 with version ${st.version}`, result: "accepted", newVersion: first.version });
          try {
            await api.put(`/api/students/${oid}`, body(st.name));
          } catch (e) {
            steps.push({ step: `Update #2 with the same old version ${st.version}`, result: `HTTP ${e.status}`, message: e.message });
          }
          return steps;
        })}>Run demo</button>
      </div>
      <Out s={s} />
      <Json data={s.result} height={260} />
    </Demo>
  );
}

function Navigation() {
  const [s, run] = useRun();
  const [name, setName] = useState("Sara");
  return (
    <Demo title="8. Query by navigating references" concept="Enrollment, then Course, then Teacher name: a path expression instead of manual joins.">
      <div className="form inline">
        <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Teacher name" />
        <button onClick={() => run(() => api.get(`/api/queries/students-taught-by?teacherName=${encodeURIComponent(name)}`))}>Students taught by...</button>
      </div>
      <Out s={s} />
      {s.result && <DataTable rows={s.result.map((x) => ({ name: x.name, class: x.studentType, rollNo: x.rollNo, gpa: x.gpa }))} maxHeight={220} />}
    </Demo>
  );
}

export default function Lab() {
  const [students, setStudents] = useState([]);
  useEffect(() => {
    api.get("/api/students").then(setStudents).catch(() => {});
  }, []);
  return (
    <div className="grid-2 lab">
      <Identity />
      <Polymorphism />
      <Graph students={students} />
      <Reachability />
      <Lifecycle />
      <Transaction />
      <Locking students={students} />
      <Navigation />
    </div>
  );
}
