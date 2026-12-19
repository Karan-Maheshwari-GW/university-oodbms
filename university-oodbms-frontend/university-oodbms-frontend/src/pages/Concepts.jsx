import { useEffect, useState } from "react";
import { api } from "../api";
import { Section, DataTable } from "../components/ui.jsx";

const TREE = `Person (abstract)               BaseObject: oid (UUID), version, created/updated
 |- Teacher  ---- teaches ---->  Course  (embedded Schedule)
 '- Student (abstract)                |
     |- UndergraduateStudent          |  Enrollment (association object)
     '- PostgraduateStudent --- supervisor ---> Teacher
                                      |
Student 1---* Enrollment *---1 Course |
Enrollment 1---1 Result  (composition: Result cannot exist alone)`;

export default function Concepts() {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get("/api/oodbms/concepts").then(setRows).catch((e) => setError(e.message));
  }, []);

  return (
    <>
      <Section title="About this project" hint="University Management System built to demonstrate OODBMS concepts (Week 9).">
        <p>
          Teachers, students, courses, enrollments and results are modelled as <b>objects</b> with identity (OID), inheritance,
          behaviour and references. They are stored in MySQL through JPA/Hibernate, which is the object-relational
          (ORDBMS-style) approach. Use the tabs above to add objects, watch the physical tables change, and run the concept demos.
        </p>
        <pre className="json">{TREE}</pre>
      </Section>
      <Section title="OODBMS concept map" hint="Loaded from GET /api/oodbms/concepts">
        {error ? <p className="notice error">{error}</p> : <DataTable rows={rows} columns={["concept", "implementedIn", "tryIt"]} />}
      </Section>
    </>
  );
}
