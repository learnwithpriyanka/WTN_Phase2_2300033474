import {createContext,useContext,useState} from "react";
import {BrowserRouter,Routes,Route,Link,Navigate} from "react-router-dom";
const AuthContext=createContext(null);
export const useAuth=()=>useContext(AuthContext);
function Protected({children}){ const {user}=useAuth();
  return user?children:<Navigate to="/login"/>; }
export default function App(){
  const [user,setUser]=useState(null);
  return <AuthContext.Provider value={{user,setUser}}><BrowserRouter>
    <nav><Link to="/">Home</Link> <Link to="/students">Students</Link>
    <Link to="/courses">Courses</Link> <Link to="/about">About</Link></nav>
    <Routes><Route path="/" element={<h2>Home</h2>}/>
      <Route path="/students" element={<Protected><h2>Student Dashboard</h2></Protected>}/>
      <Route path="/courses" element={<h2>Courses</h2>}/>
      <Route path="/about" element={<h2>About</h2>}/>
      <Route path="/login" element={<button onClick={()=>setUser({name:"Admin"})}>Login</button>}/>
    </Routes></BrowserRouter></AuthContext.Provider>;
}
