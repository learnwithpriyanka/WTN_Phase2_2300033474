import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, demoMode } from "../api.js";
export default function Dashboard() {
  const [counts, setCounts] = useState(null);
  const [error, setError] = useState("");
  useEffect(() => {
    Promise.all([api.getStudents(), api.getCourses(), api.getMarks()])
      .then(([s, c, m]) => setCounts({ students: s.length, courses: c.length, marks: m.length }))
      .catch((e) => setError(e.message));
  }, []);
  if (error) return <p className="error">{error}</p>;
  if (!counts) return <p>Loading dashboard...</p>;
  return (
    <div>
      <h2>Dashboard</h2>
      {demoMode && <p className="notice">Backend not reachable - showing demo data. Start the gateway on port 8080 for live data.</p>}
      <div className="cards">
        <Link className="stat" to="/students"><strong>{counts.students}</strong><span>Students</span></Link>
        <Link className="stat" to="/courses"><strong>{counts.courses}</strong><span>Courses</span></Link>
        <Link className="stat" to="/marks"><strong>{counts.marks}</strong><span>Marks Records</span></Link>
      </div>
      <p>Student, Course and Marks microservices behind an API Gateway with Eureka
         discovery, JWT security, Kafka events and Resilience4J circuit breaker.</p>
    </div>
  );
}
