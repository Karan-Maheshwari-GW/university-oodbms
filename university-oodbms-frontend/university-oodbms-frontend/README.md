# University OODBMS - React front end

A basic academic front end for the Spring Boot project `university-oodbms`.

## Run
1. Start MySQL with `sql/01_schema.sql` and `sql/02_data.sql` loaded, then start the backend (`mvn spring-boot:run`, port 8080).
2. In this folder (Node.js 18 or newer):
   ```
   npm install
   npm run dev
   ```
3. Open http://localhost:5173. Vite forwards every `/api` call to http://localhost:8080 (see `vite.config.js`).

## Pages
| Tab | What it shows | APIs used |
|---|---|---|
| 1. Concepts | Class hierarchy and the OODBMS concept map | `GET /api/oodbms/concepts` |
| 2. Students | Add a student (Undergraduate or Postgraduate), then see the exact rows stored in every table of the class hierarchy and the object graph. List with polymorphic fee, delete with cascade | `POST/GET/DELETE /api/students`, `GET /api/students/fees`, `GET /api/inspector/objects/{oid}`, `GET /api/graph/students/{oid}` |
| 3. Teachers, Courses, Results | Create teachers and courses, enroll students, record marks (grade is derived by the Result object) | `/api/teachers`, `/api/courses`, `/api/students/{oid}/enrollments`, `/api/enrollments/...` |
| 4. Live Database | The real MySQL tables, refreshed every 3 seconds. New rows turn green, table cards flash and a change log lists row count changes | `GET /api/inspector/tables`, `GET /api/inspector/tables/{table}` |
| 5. OODBMS Lab | Eight demos: OID, polymorphism, object graph, persistence by reachability, lifecycle, transactions, optimistic locking, navigation query | `/api/persistence/*`, `/api/graph/*`, `/api/queries/*`, `/api/students/*` |

## Tip for the demo
Open **4. Live Database** in a second browser window next to the app. Add or delete a student in tab 2 and watch the rows appear and disappear in `person`, `student` and `undergraduate_student`.

The backend needs the two new classes `InspectorController` and `CorsConfig` (already included in the updated backend zip).
