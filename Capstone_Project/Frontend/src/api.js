// API layer: talks to the Spring Cloud Gateway (port 8080).
// If the backend is not running, it falls back to demo data in localStorage
// so the UI can still be demonstrated end to end.
const BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

const seed = {
  students: [
    { studentId: 1, studentName: "Priyanka Kumari", department: "CSE", email: "priyanka@mail.com", marks: 92 },
    { studentId: 2, studentName: "Ravi Kumar", department: "ECE", email: "ravi@mail.com", marks: 78 },
    { studentId: 3, studentName: "Asha Singh", department: "CSE", email: "asha@mail.com", marks: 88 }
  ],
  courses: [
    { courseId: 1, courseName: "Java Full Stack", courseCode: "CS501", department: "CSE", credits: 4, facultyName: "Dr. Rao" },
    { courseId: 2, courseName: "Data Structures", courseCode: "CS302", department: "CSE", credits: 4, facultyName: "Prof. Iyer" }
  ],
  marks: [
    { marksId: 1, studentId: 1, courseId: 1, marksObtained: 92, maxMarks: 100, grade: "A" },
    { marksId: 2, studentId: 1, courseId: 2, marksObtained: 88, maxMarks: 100, grade: "B" }
  ]
};
function demoData() {
  const raw = localStorage.getItem("wtn-demo-data");
  if (raw) return JSON.parse(raw);
  localStorage.setItem("wtn-demo-data", JSON.stringify(seed));
  return structuredClone(seed);
}
function saveDemo(data) { localStorage.setItem("wtn-demo-data", JSON.stringify(data)); }
export let demoMode = false;

async function request(path, options = {}) {
  const token = localStorage.getItem("wtn-token");
  const res = await fetch(BASE + path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {})
    }
  });
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.message || `Request failed (${res.status})`);
  }
  demoMode = false;
  return res.status === 204 ? null : res.json();
}
async function withFallback(fn, fallback) {
  try { return await fn(); }
  catch (err) {
    // Only fall back for network/backend-down errors, not real API errors.
    if (err instanceof TypeError) { demoMode = true; return fallback(); }
    throw err;
  }
}
const grade = (m) => m >= 90 ? "A" : m >= 80 ? "B" : m >= 70 ? "C" : m >= 60 ? "D" : m >= 40 ? "E" : "F";

export const api = {
  login: (username, password) => withFallback(
    () => request("/api/auth/login", { method: "POST", body: JSON.stringify({ username, password }) }),
    () => ({ token: "demo-token", username, role: "ADMIN" })),
  register: (username, password, role) => withFallback(
    () => request("/api/auth/register", { method: "POST", body: JSON.stringify({ username, password, role }) }),
    () => ({ token: "demo-token", username, role: role || "STUDENT" })),

  getStudents: () => withFallback(
    async () => { const page = await request("/api/students?size=100&sort=studentName");
                  return page.content || page; },
    () => demoData().students),
  searchStudents: (name) => withFallback(
    () => request(`/api/students/search?name=${encodeURIComponent(name)}`),
    () => demoData().students.filter(s => s.studentName.toLowerCase().includes(name.toLowerCase()))),
  createStudent: (student) => withFallback(
    () => request("/api/students", { method: "POST", body: JSON.stringify(student) }),
    () => { const d = demoData(); const s = { ...student, studentId: Date.now() };
            d.students.push(s); saveDemo(d); return s; }),
  updateStudent: (id, student) => withFallback(
    () => request(`/api/students/${id}`, { method: "PUT", body: JSON.stringify(student) }),
    () => { const d = demoData();
            d.students = d.students.map(s => s.studentId === id ? { ...student, studentId: id } : s);
            saveDemo(d); return { ...student, studentId: id }; }),
  deleteStudent: (id) => withFallback(
    () => request(`/api/students/${id}`, { method: "DELETE" }),
    () => { const d = demoData(); d.students = d.students.filter(s => s.studentId !== id);
            saveDemo(d); return null; }),

  getCourses: () => withFallback(() => request("/api/courses"), () => demoData().courses),
  createCourse: (course) => withFallback(
    () => request("/api/courses", { method: "POST", body: JSON.stringify(course) }),
    () => { const d = demoData(); const c = { ...course, courseId: Date.now() };
            d.courses.push(c); saveDemo(d); return c; }),
  deleteCourse: (id) => withFallback(
    () => request(`/api/courses/${id}`, { method: "DELETE" }),
    () => { const d = demoData(); d.courses = d.courses.filter(c => c.courseId !== id);
            saveDemo(d); return null; }),

  getMarks: () => withFallback(() => request("/api/marks"), () => demoData().marks),
  createMarks: (marks) => withFallback(
    () => request("/api/marks", { method: "POST", body: JSON.stringify(marks) }),
    () => { const d = demoData();
            const m = { ...marks, marksId: Date.now(), maxMarks: 100, grade: grade(marks.marksObtained) };
            d.marks.push(m); saveDemo(d); return m; }),
  deleteMarks: (id) => withFallback(
    () => request(`/api/marks/${id}`, { method: "DELETE" }),
    () => { const d = demoData(); d.marks = d.marks.filter(m => m.marksId !== id);
            saveDemo(d); return null; })
};
