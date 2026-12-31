import { createContext, useContext, useState } from "react";
const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem("wtn-user");
    return raw ? JSON.parse(raw) : null;
  });
  const login = (auth) => {
    localStorage.setItem("wtn-token", auth.token);
    const u = { username: auth.username, role: auth.role };
    localStorage.setItem("wtn-user", JSON.stringify(u));
    setUser(u);
  };
  const logout = () => {
    localStorage.removeItem("wtn-token");
    localStorage.removeItem("wtn-user");
    setUser(null);
  };
  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
}
