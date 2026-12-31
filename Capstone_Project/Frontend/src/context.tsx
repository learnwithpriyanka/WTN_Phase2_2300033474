import { createContext, useCallback, useContext, useEffect, useRef, useState, type ReactNode } from 'react';
import { api, post } from './lib';
import type { User } from './types';

interface AppState {
  user: User | null; authLoading: boolean; demoEnabled: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: { name: string; email: string; password: string; role: string }) => Promise<void>;
  logout: () => Promise<void>; updateUser: (user: User) => void;
  authOpen: boolean; openAuth: () => void; closeAuth: () => void;
  saved: string[]; toggleSaved: (id: string) => void;
  toast: (message: string, type?: 'success' | 'error') => void;
  toastMessage: { message: string; type: string } | null;
}
const Context = createContext<AppState>(null!);
export const useApp = () => useContext(Context);
export function AppProvider({ children }: { children: ReactNode }) {
  const [user,setUser] = useState<User | null>(null);
  const [authLoading,setAuthLoading] = useState(true);
  const [demoEnabled,setDemoEnabled] = useState(false);
  const [authOpen,setAuthOpen] = useState(false);
  const [saved,setSaved] = useState<string[]>(() => {
    try { const value = JSON.parse(localStorage.getItem('evently:saved') || '[]'); return Array.isArray(value) ? value.filter(v => typeof v === 'string') : []; } catch { return []; }
  });
  const [toastMessage,setToastMessage] = useState<{ message: string; type: string } | null>(null);
  const toastTimer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  const toast = useCallback((message: string, type = 'success') => {
    clearTimeout(toastTimer.current);
    setToastMessage({ message,type });
    toastTimer.current = setTimeout(() => setToastMessage(null),4500);
  },[]);
  useEffect(() => {
    api<{ user: User | null }>('/auth/session').then(({ user }) => setUser(user)).catch(() => {}).finally(() => setAuthLoading(false));
    api<{ demoEnabled: boolean }>('/auth/config').then(data => setDemoEnabled(data.demoEnabled)).catch(() => {});
    return () => clearTimeout(toastTimer.current);
  },[]);
  useEffect(() => { try { localStorage.setItem('evently:saved',JSON.stringify(saved)); } catch { /* Private browsing may disable storage. */ } },[saved]);
  async function login(email: string,password: string) {
    const { user } = await post<{ user: User }>('/auth/login',{ email,password });
    setUser(user); setAuthOpen(false); toast(`Welcome back, ${user.name.split(' ')[0]}!`);
  }
  async function register(input: { name: string; email: string; password: string; role: string }) {
    const { user } = await post<{ user: User }>('/auth/register',input);
    setUser(user); setAuthOpen(false); toast('You’re in! Welcome to Evently.');
  }
  async function logout() { await post('/auth/logout'); setUser(null); toast('You’ve been signed out.'); }
  return <Context.Provider value={{ user,authLoading,demoEnabled,login,register,logout,updateUser:setUser,authOpen,openAuth:() => setAuthOpen(true),closeAuth:() => setAuthOpen(false),saved,toggleSaved:(id) => setSaved(list => list.includes(id) ? list.filter(x => x !== id) : [...list,id]),toast,toastMessage }}>{children}</Context.Provider>;
}
