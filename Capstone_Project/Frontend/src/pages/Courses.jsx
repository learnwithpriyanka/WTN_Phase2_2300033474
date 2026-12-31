import { useEffect, useState } from "react";
import { api } from "../api.js";
const empty = { courseName: "", courseCode: "", department: "CSE", credits: 4, facultyName: "" };
export default function Courses() {
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState(empty);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const load = async () => {
    setLoading(true);
    try { setCourses(await api.getCourses()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  useEffect(() => { load(); }, []);
  const submit = async (e) => {
    e.preventDefault(); setError("");
    try { await api.createCourse({ ...form, credits: Number(form.credits) });
          setForm(empty); load(); }
    catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm("Delete this course?")) return;
    try { await api.deleteCourse(id); load(); } catch (err) { setError(err.message); }
  };
  return (
    <div>
      <h2>Courses</h2>
      {error && <p className="error">{error}</p>}
      <form className="grid-form" onSubmit={submit}>
        <input required placeholder="Course Name" value={form.courseName}
               onChange={(e) => setForm({ ...form, courseName: e.target.value })} />
        <input required placeholder="Course Code" value={form.courseCode}
               onChange={(e) => setForm({ ...form, courseCode: e.target.value })} />
        <select value={form.department}
                onChange={(e) => setForm({ ...form, department: e.target.value })}>
          <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
        </select>
        <input type="number" min="1" placeholder="Credits" value={form.credits}
               onChange={(e) => setForm({ ...form, credits: e.target.value })} />
        <input placeholder="Faculty Name" value={form.facultyName}
               onChange={(e) => setForm({ ...form, facultyName: e.target.value })} />
        <button>Add Course</button>
      </form>
      {loading ? <p>Loading courses...</p> : courses.length === 0 ? <p>No courses found.</p> : (
        <table>
          <thead><tr><th>ID</th><th>Course</th><th>Code</th><th>Department</th><th>Credits</th><th>Faculty</th><th></th></tr></thead>
          <tbody>
            {courses.map((c) => (
              <tr key={c.courseId}>
                <td>{c.courseId}</td><td>{c.courseName}</td><td>{c.courseCode}</td>
                <td>{c.department}</td><td>{c.credits}</td><td>{c.facultyName}</td>
                <td><button onClick={() => remove(c.courseId)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
