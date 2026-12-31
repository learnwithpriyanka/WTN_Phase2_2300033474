import { useEffect, useState } from "react";
import { api } from "../api.js";
const empty = { studentName: "", department: "CSE", email: "", marks: "" };
export default function Students() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(empty);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const load = async () => {
    setLoading(true); setError("");
    try { setStudents(await api.getStudents()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);
  const submit = async (e) => {
    e.preventDefault(); setError("");
    const payload = { ...form, marks: Number(form.marks) };
    try {
      if (editingId) await api.updateStudent(editingId, payload);
      else await api.createStudent(payload);
      setForm(empty); setEditingId(null); load();
    } catch (err) { setError(err.message); }
  };
  const doSearch = async (e) => {
    e.preventDefault();
    try { setStudents(search ? await api.searchStudents(search) : await api.getStudents()); }
    catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm("Delete this student?")) return;
    try { await api.deleteStudent(id); load(); } catch (err) { setError(err.message); }
  };
  return (
    <div>
      <h2>Students</h2>
      {error && <p className="error">{error}</p>}
      <form className="inline-form" onSubmit={doSearch}>
        <input placeholder="Search by name" value={search}
               onChange={(e) => setSearch(e.target.value)} />
        <button>Search</button>
        <button type="button" onClick={() => { setSearch(""); load(); }}>Reset</button>
      </form>
      <form className="grid-form" onSubmit={submit}>
        <input required placeholder="Student Name" value={form.studentName}
               onChange={(e) => setForm({ ...form, studentName: e.target.value })} />
        <select value={form.department}
                onChange={(e) => setForm({ ...form, department: e.target.value })}>
          <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
        </select>
        <input required type="email" placeholder="Email" value={form.email}
               onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input required type="number" min="0" max="100" placeholder="Marks" value={form.marks}
               onChange={(e) => setForm({ ...form, marks: e.target.value })} />
        <button>{editingId ? "Update Student" : "Add Student"}</button>
        {editingId && <button type="button" onClick={() => { setEditingId(null); setForm(empty); }}>Cancel</button>}
      </form>
      {loading ? <p>Loading students...</p> : students.length === 0 ? <p>No students found.</p> : (
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
          <tbody>
            {students.map((s) => (
              <tr key={s.studentId}>
                <td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td>
                <td>{s.email}</td><td>{s.marks}</td>
                <td>
                  <button onClick={() => { setEditingId(s.studentId); setForm(s); }}>Edit</button>
                  <button onClick={() => remove(s.studentId)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
