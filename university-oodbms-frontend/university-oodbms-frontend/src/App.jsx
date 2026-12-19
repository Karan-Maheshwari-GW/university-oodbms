import { useEffect, useState } from "react";
import { api } from "./api";
import { useInterval } from "./components/ui.jsx";
import Concepts from "./pages/Concepts.jsx";
import Students from "./pages/Students.jsx";
import Academics from "./pages/Academics.jsx";
import LiveDatabase from "./pages/LiveDatabase.jsx";
import Lab from "./pages/Lab.jsx";

const TABS = [
  ["concepts", "1. Concepts"],
  ["students", "2. Students (objects)"],
  ["academics", "3. Teachers, Courses, Results"],
  ["live", "4. Live Database"],
  ["lab", "5. OODBMS Lab"],
];

export default function App() {
  const [tab, setTab] = useState("concepts");
  const [online, setOnline] = useState(null);

  const ping = () =>
    api
      .get("/api/oodbms/concepts")
      .then(() => setOnline(true))
      .catch(() => setOnline(false));
  useEffect(() => {
    ping();
  }, []);
  useInterval(ping, 8000, true);

  return (
    <div className="app">
      <header className="top">
        <div>
          <div className="uni">SZABIST Karachi &nbsp;|&nbsp; Advance Data Base &nbsp;|&nbsp; Dr. Fizza Abbas Alvi</div>
          <h1>OODBMS University Management System</h1>
        </div>
        <div className={"status " + (online ? "on" : "off")}>
          {online === null ? "Checking backend..." : online ? "Backend connected" : "Backend offline (start Spring Boot on port 8080)"}
        </div>
      </header>

      <nav className="tabs">
        {TABS.map(([key, label]) => (
          <button key={key} className={tab === key ? "active" : ""} onClick={() => setTab(key)}>
            {label}
          </button>
        ))}
      </nav>

      <main>
        {tab === "concepts" && <Concepts />}
        {tab === "students" && <Students />}
        {tab === "academics" && <Academics />}
        {tab === "live" && <LiveDatabase />}
        {tab === "lab" && <Lab />}
      </main>

      <footer className="foot">
        Karan Kumar (2573107) &nbsp;&bull;&nbsp; Rohan Kumar (2573116) &nbsp;&bull;&nbsp; Jatin Kumar (2573127)
      </footer>
    </div>
  );
}
