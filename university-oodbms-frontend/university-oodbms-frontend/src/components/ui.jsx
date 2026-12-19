import { useEffect, useRef } from "react";

export function Section({ title, hint, children, right }) {
  return (
    <section className="card">
      <div className="card-head">
        <div>
          <h3>{title}</h3>
          {hint && <p className="hint">{hint}</p>}
        </div>
        {right}
      </div>
      {children}
    </section>
  );
}

export function Notice({ notice }) {
  if (!notice) return null;
  return <div className={"notice " + notice.type}>{notice.text}</div>;
}

export function Json({ data, height }) {
  if (data === undefined || data === null) return null;
  return (
    <pre className="json" style={height ? { maxHeight: height } : undefined}>
      {JSON.stringify(data, null, 2)}
    </pre>
  );
}

export function Field({ label, children }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
    </label>
  );
}

// Calls fn every `ms` milliseconds while `active` is true.
export function useInterval(fn, ms, active) {
  const saved = useRef(fn);
  useEffect(() => {
    saved.current = fn;
  });
  useEffect(() => {
    if (!active) return undefined;
    const id = setInterval(() => saved.current(), ms);
    return () => clearInterval(id);
  }, [ms, active]);
}

function fmt(v) {
  if (v === null || v === undefined) return <span className="null">NULL</span>;
  if (typeof v === "object") return JSON.stringify(v);
  return String(v);
}

// Generic table. `fresh` is a Set of row keys that should be highlighted (new rows).
export function DataTable({ rows, columns, fresh, rowKey, maxHeight, onRowClick }) {
  if (!rows || rows.length === 0) return <p className="empty">No rows.</p>;
  const cols = columns || Object.keys(rows[0]);
  return (
    <div className="table-wrap" style={maxHeight ? { maxHeight } : undefined}>
      <table>
        <thead>
          <tr>
            {cols.map((c) => (
              <th key={c}>{c}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((r, i) => {
            const key = rowKey ? rowKey(r) : i;
            return (
              <tr
                key={key + "-" + i}
                className={(fresh && fresh.has(key) ? "fresh " : "") + (onRowClick ? "clickable" : "")}
                onClick={onRowClick ? () => onRowClick(r) : undefined}
              >
                {cols.map((c) => (
                  <td key={c} title={typeof r[c] === "string" ? r[c] : undefined}>
                    {fmt(r[c])}
                  </td>
                ))}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

// Shows rows grouped by table: used to display the physical representation of one object.
export function StoredRows({ tables }) {
  if (!tables) return null;
  return (
    <div>
      {Object.entries(tables).map(([name, rows]) => (
        <div key={name} className="stored-table">
          <div className="stored-name">
            table <code>{name}</code> <span className="badge">{rows.length} row{rows.length > 1 ? "s" : ""}</span>
          </div>
          <DataTable rows={rows} rowKey={(r) => r.oid || JSON.stringify(r)} />
        </div>
      ))}
    </div>
  );
}
