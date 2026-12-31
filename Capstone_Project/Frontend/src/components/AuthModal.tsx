import { useCallback, useState, type FormEvent } from 'react';
import { ArrowRight, Eye, EyeOff, LoaderCircle, Sparkles, Ticket, Users } from 'lucide-react';
import { useApp } from '../context';
import { messageOf } from '../lib';
import { Brand, Modal } from './ui';

export default function AuthModal() {
  const { authOpen,closeAuth,login,register,demoEnabled } = useApp();
  const [mode,setMode] = useState<'login' | 'register'>('login');
  const [name,setName] = useState('');
  const [email,setEmail] = useState('');
  const [password,setPassword] = useState('');
  const [role,setRole] = useState('attendee');
  const [visible,setVisible] = useState(false);
  const [busy,setBusy] = useState(false);
  const [error,setError] = useState('');
  const close = useCallback(() => { if (!busy) { closeAuth(); setError(''); } },[busy,closeAuth]);
  if (!authOpen) return null;
  async function submit(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError('');
    try { if (mode === 'login') await login(email,password); else await register({ name,email,password,role }); }
    catch (error) { setError(messageOf(error)); }
    finally { setBusy(false); }
  }
  async function demo(kind: 'attendee' | 'organizer') {
    setBusy(true); setError('');
    try { await login(kind === 'attendee' ? 'alex@evently.local' : 'maya@evently.local','Demo123!'); }
    catch (error) { setError(messageOf(error)); } finally { setBusy(false); }
  }
  return <Modal title={mode === 'login' ? 'Sign in to Evently' : 'Create an Evently account'} onClose={close}><div className="auth-modal"><Brand small /><div className="auth-heading"><span className="little-spark"><Sparkles size={22} /></span><h2>{mode === 'login' ? 'Good to have you back.' : 'Find your kind of people.'}</h2><p>{mode === 'login' ? 'Your next great experience is just around the corner.' : 'A world of experiences. One little account.'}</p></div><form onSubmit={submit} className="form-stack">{mode === 'register' && <label>Full name<input value={name} onChange={e => setName(e.target.value)} placeholder="Alex Morgan" required minLength={2} maxLength={100} autoComplete="name" /></label>}<label>Email address<input type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required autoComplete="email" /></label><label>Password<div className="password-input"><input type={visible ? 'text' : 'password'} value={password} onChange={e => setPassword(e.target.value)} placeholder={mode === 'register' ? 'At least 8 characters' : 'Your password'} required minLength={mode === 'register' ? 8 : 1} maxLength={128} autoComplete={mode === 'register' ? 'new-password' : 'current-password'} /><button type="button" className="icon-button" onClick={() => setVisible(!visible)} aria-label={visible ? 'Hide password' : 'Show password'}>{visible ? <EyeOff size={17} /> : <Eye size={17} />}</button></div></label>{mode === 'register' && <fieldset className="role-options"><legend>I’m here to…</legend><label className={role === 'attendee' ? 'selected' : ''}><input type="radio" name="role" value="attendee" checked={role === 'attendee'} onChange={() => setRole('attendee')} /><Ticket size={19} /><span>Discover events</span></label><label className={role === 'organizer' ? 'selected' : ''}><input type="radio" name="role" value="organizer" checked={role === 'organizer'} onChange={() => setRole('organizer')} /><Users size={19} /><span>Organize events</span></label></fieldset>}{error && <div className="form-error" role="alert">{error}</div>}<button className="button primary full-width" disabled={busy}>{busy ? <LoaderCircle className="spin" size={18} /> : <>{mode === 'login' ? 'Sign in' : 'Create account'}<ArrowRight size={17} /></>}</button></form>{demoEnabled && <><div className="or-divider"><span>just looking around?</span></div><div className="demo-buttons"><button className="button secondary" disabled={busy} onClick={() => demo('attendee')}><Ticket size={16} /> Attendee demo</button><button className="button secondary" disabled={busy} onClick={() => demo('organizer')}><Users size={16} /> Organizer demo</button></div><p className="micro-copy">Demo accounts · Sandbox payments · No real charges</p></>}<p className="auth-switch">{mode === 'login' ? 'New around here?' : 'Already part of the community?'} <button onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }} className="text-button">{mode === 'login' ? 'Join Evently' : 'Sign in'}</button></p></div></Modal>;
}
