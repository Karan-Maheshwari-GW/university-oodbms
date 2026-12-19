import { useCallback, useEffect, useRef, useState } from "react";
import { api } from "../api";
import { Section, DataTable, useInterval } from "../components/ui.jsx";

const rowKey = (r) => r.oid ?? `${r.teacher_oid}|${r.specialization}`;
const time = () => new Date().toLocaleTimeString();

export default function LiveDatabase() {
  const [summary, setSummary] = useState([]);
  const [selected, setSelected] = useState("person");
  const [data, setData] = useState(null);
  const [auto, setAuto] = useState(true);
  const [updated, setUpdated] = useState(null);
  const [log, setLog] = useState([]);
  const [flash, setFlash] = useState({});
  const [fresh, setFresh] = useState(new Set());
  const [error, setError] = useState(null);
  const prevCounts = useRef(null);
  const prevKeys = useRef({});

  const refresh = useCallback(async () => {
    try {
      const [s, d] = await Promise.all([api.get("/api/inspector/tables"), api.get(`/api/inspector/tables/${selected}?limit=100`)]);
      setError(null);

      // 1) row-count changes -> activity log + flashing card
      if (prevCounts.current) {
        const changes = s.filter((t) => prevCounts.current[t.table] !== undefined && prevCounts.current[t.table] !== t.rowCount);
        if (changes.length) {
          setLog((old) =>
            [
              ...changes.map((t) => `${time()}  ${t.table}: ${prevCounts.current[t.table]} \u2192 ${t.rowCount}  (${t.rowCount > prevCounts.current[t.table] ? "+" : ""}${t.rowCount - prevCounts.current[t.table]})`),
              ...old,
            ].slice(0, 30)
          );
          const f = Object.fromEntries(changes.map((t) => [t.table, true]));
          setFlash(f);
          setTimeout(() => setFlash({}), 3000);
        }
      }
      prevCounts.current = Object.fromEntries(s.map((t) => [t.table, t.rowCount]));

      // 2) new rows in the selected table -> green highlight
      const keys = new Set(d.rows.map(rowKey));
      const before = prevKeys.current[selected];
      if (before) {
        const added = new Set([...keys].filter((k) => !before.has(k)));
        if (added.size) {
          setFresh(added);
          setTimeout(() => setFresh(new Set()), 5000);
        }
      }
      prevKeys.current[selected] = keys;

      setSummary(s);
      setData(d);
      setUpdated(time());
    } catch (e) {
      setError(e.message);
    }
  }, [selected]);

  useEffect(() => {
    refresh();
  }, [refresh]);
  useInterval(refresh, 3000, auto);

  return (
    <>
      <Section
        title="Live physical database"
        hint="Reads the real MySQL tables every 3 seconds through GET /api/inspector/tables. Add, update or delete something in another tab and watch the rows change."
        right={
          <div className="live-controls">
            <label>
              <input type="checkbox" checked={auto} onChange={(e) => setAuto(e.target.checked)} /> Auto refresh
            </label>
            <button onClick={refresh}>Refresh now</button>
            <span className="hint">Last update: {updated || "-"}</span>
          </div>
        }
      >
        {error && <p className="notice error">{error}</p>}
        <div className="table-cards">
          {summary.map((t) => (
            <button
              key={t.table}
              className={"table-card " + (selected === t.table ? "selected " : "") + (flash[t.table] ? "flash" : "")}
              onClick={() => setSelected(t.table)}
            >
              <code>{t.table}</code>
              <strong>{t.rowCount}</strong>
              <small>{t.description}</small>
            </button>
          ))}
        </div>
      </Section>

      <div className="grid-live">
        <Section title={`Rows in ${selected}`} hint="Newest rows first. Rows that appeared since the last refresh are highlighted in green.">
          <DataTable rows={data ? data.rows : []} fresh={fresh} rowKey={rowKey} maxHeight={380} />
        </Section>
        <Section title="Change log" hint="Row count changes seen by this page">
          {log.length === 0 ? <p className="empty">No changes yet.</p> : <pre className="json log">{log.join("\n")}</pre>}
        </Section>
      </div>
    </>
  );
}
