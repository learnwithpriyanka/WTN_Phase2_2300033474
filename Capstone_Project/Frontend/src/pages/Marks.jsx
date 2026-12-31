import { useEffect, useState } from "react";
import { api } from "../api.js";
export default function Marks() {
  const [marks, setMarks] = useState([]);
  const [form, setForm] = useState({ studentId: "", courseId: "", marksObtained: "" });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const load = async () => {
    setLoading(true);
    try { setMarks(await api.getMarks()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);
  const submit = async (e) => {
    e.preventDefault(); setError("");
    try {
      await api.createMarks({
        studentId: Number(form.studentId),
        courseId: Number(form.courseId),
        marksObtained: Number(form.marksObtained)
      });
      setForm({ studentId: "", courseId: "", marksObtained: "" }); load();
    } catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm("Delete this marks record?")) return;
    try { await api.deleteMarks(id); load(); } catch (err) { setError(err.message); }
  };
  return (
    <div>
      <h2>Marks</h2>
      {error && <p className="error">{error}</p>}
      <form className="grid-form" onSubmit={submit}>
        <input required type="number" placeholder="Student ID" value={form.studentId}
               onChange={(e) => setForm({ ...form, studentId: e.target.value })} />
        <input required type="number" placeholder="Course ID" value={form.courseId}
               onChange={(e) => setForm({ ...form, courseId: e.target.value })} />
        <input required type="number" min="0" max="100" placeholder="Marks Obtained"
               value={form.marksObtained}
               onChange={(e) => setForm({ ...form, marksObtained: e.target.value })} />
        <button>Add Marks</button>
      </form>
      {loading ? <p>Loading marks...</p> : marks.length === 0 ? <p>No marks records found.</p> : (
        <table>
          <thead><tr><th>ID</th><th>Student ID</th><th>Course ID</th><th>Marks</th><th>Grade</th><th></th></tr></thead>
          <tbody>
            {marks.map((m) => (
              <tr key={m.marksId}>
                <td>{m.marksId}</td><td>{m.studentId}</td><td>{m.courseId}</td>
                <td>{m.marksObtained} / {m.maxMarks}</td><td>{m.grade}</td>
                <td><button onClick={() => remove(m.marksId)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
