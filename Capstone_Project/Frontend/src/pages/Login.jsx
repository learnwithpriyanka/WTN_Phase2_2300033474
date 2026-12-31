import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api.js";
import { useAuth } from "../context/AuthContext.jsx";
export default function Login() {
  const [form, setForm] = useState({ username: "", password: "", role: "ADMIN" });
  const [isRegister, setIsRegister] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();
  const submit = async (e) => {
    e.preventDefault(); setError(""); setLoading(true);
    try {
      const auth = isRegister
        ? await api.register(form.username, form.password, form.role)
        : await api.login(form.username, form.password);
      login(auth); navigate("/");
    } catch (err) { setError(err.message); }
    finally { setLoading(false); }
  };
  return (
    <div className="auth-card">
      <h2>{isRegister ? "Register" : "Login"}</h2>
      <p className="muted">WTN Java FS Phase 2 Capstone - Roll 2300033474</p>
      <form onSubmit={submit}>
        <label>Username<input required value={form.username}
          onChange={(e) => setForm({ ...form, username: e.target.value })} /></label>
        <label>Password<input required type="password" value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })} /></label>
        {isRegister && (
          <label>Role
            <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
              <option>ADMIN</option><option>FACULTY</option><option>STUDENT</option>
            </select></label>
        )}
        {error && <p className="error">{error}</p>}
        <button disabled={loading}>{loading ? "Please wait..." : isRegister ? "Register" : "Login"}</button>
      </form>
      <button className="link" onClick={() => setIsRegister(!isRegister)}>
        {isRegister ? "Already have an account? Login" : "New user? Register"}
      </button>
      <p className="muted">If the backend is not running, demo mode lets you explore the UI.</p>
    </div>
  );
}
