import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
export default function Header() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  return (
    <header className="header">
      <Link to="/" className="logo">Student Management</Link>
      <nav>
        <NavLink to="/">Dashboard</NavLink>
        <NavLink to="/students">Students</NavLink>
        <NavLink to="/courses">Courses</NavLink>
        <NavLink to="/marks">Marks</NavLink>
      </nav>
      <div className="userbox">
        {user ? (<>
          <span>{user.username} ({user.role})</span>
          <button onClick={() => { logout(); navigate("/login"); }}>Logout</button>
        </>) : <Link to="/login">Login</Link>}
      </div>
    </header>
  );
}
