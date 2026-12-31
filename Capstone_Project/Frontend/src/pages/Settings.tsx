import { useEffect, useState, type FormEvent } from 'react';
import { Check, Globe, LoaderCircle, LogOut, Save, ShieldCheck, Sparkles, UserRound } from 'lucide-react';
import { useApp } from '../context';
import { api, initials, messageOf, useApi } from '../lib';
import type { User } from '../types';
import { PageHeading, Protected } from '../components/ui';

export default function Settings() { return <Protected><AccountSettings /></Protected>; }
function AccountSettings() {
  const { user,updateUser,toast,logout } = useApp();
  const [name,setName] = useState(user?.name || '');
  const [busy,setBusy] = useState(false);
  const [profileBusy,setProfileBusy] = useState(false);
  const [error,setError] = useState('');
  const [profileError,setProfileError] = useState('');
  const organizer = user?.role !== 'attendee';
  const { data: profile } = useApi<{ profile: { organization: string; bio: string; website: string } }>(organizer ? '/organizer/profile' : null);
  const [organization,setOrganization] = useState('');
  const [bio,setBio] = useState('');
  const [website,setWebsite] = useState('');
  useEffect(() => { if (profile) { setOrganization(profile.profile.organization); setBio(profile.profile.bio); setWebsite(profile.profile.website); } },[profile]);
  async function submit(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError('');
    try { const { user } = await api<{ user: User }>('/auth/me',{ method:'PATCH',body:JSON.stringify({ name }) }); updateUser(user); toast('Looking good. Your profile is updated.'); }
    catch (error) { setError(messageOf(error)); } finally { setBusy(false); }
  }
  async function saveProfile(event: FormEvent) {
    event.preventDefault(); setProfileBusy(true); setProfileError('');
    try { await api('/organizer/profile',{ method:'PUT',body:JSON.stringify({ organization,bio,website }) }); toast('Your organizer profile is up to date.'); }
    catch (error) { setProfileError(messageOf(error)); } finally { setProfileBusy(false); }
  }
  return <><PageHeading eyebrow="THE PERSON BEHIND THE PLANS" title="A little about you." description="Make yourself at home. Keep your details up to date." /><div className="settings-layout"><div className="form-stack"><form className="form-card form-stack" onSubmit={submit}><div className="settings-profile"><span className="avatar large-avatar">{initials(user!.name)}</span><div><h2>{user?.name}</h2><span>{user?.role === 'attendee' ? 'Experience seeker' : user?.role === 'admin' ? 'Platform administrator' : 'Community builder'}<Check size={13} /></span></div></div><label>Your name<input value={name} onChange={e => setName(e.target.value)} required minLength={2} maxLength={100} autoComplete="name" /></label><label>Email address<input type="email" value={user?.email} disabled /><small className="field-hint">Your email is your sign-in identity and can’t be changed in this demo.</small></label>{error && <div className="form-error">{error}</div>}<button className="button primary fit-content" disabled={busy}>{busy ? <LoaderCircle className="spin" size={17} /> : <><Save size={16} /> Save my details</>}</button></form>{organizer && <form className="form-card form-stack" onSubmit={saveProfile}><div><h2>Your organizer identity</h2><p className="muted">A little background on the people bringing everyone together.</p></div><label>Organization<input value={organization} onChange={e => setOrganization(e.target.value)} minLength={2} maxLength={120} required /></label><label>A little about your organization<textarea value={bio} onChange={e => setBio(e.target.value)} rows={4} maxLength={2000} /></label><label>Website<input type="url" value={website} onChange={e => setWebsite(e.target.value)} placeholder="https://your-website.com" pattern="https://.*" /><small className="field-hint">HTTPS websites only. Leave blank if you don’t have one.</small></label>{profileError && <div className="form-error">{profileError}</div>}<button className="button primary fit-content" disabled={profileBusy}>{profileBusy ? <LoaderCircle className="spin" size={17} /> : <><Save size={16} /> Save organizer profile</>}</button></form>}</div><aside><div className="form-card account-info"><ShieldCheck size={27} /><h3>Your space, kept safe.</h3><p>Your password is securely hashed. A signed JWT is kept in an HTTP-only cookie and validated by Spring Cloud Gateway. QR passes are unique and checked once.</p><div><span>Account type</span><strong>{user?.role}</strong></div><div><span>Member since</span><strong>{new Date(user!.createdAt).toLocaleDateString('en-IN',{ month:'short',year:'numeric' })}</strong></div><div><span>Payment mode</span><strong>Sandbox only</strong></div></div><button className="button secondary full-width settings-signout" onClick={() => logout().catch(error => toast(messageOf(error),'error'))}><LogOut size={16} /> Sign out of Evently</button><div className="soft-note"><Sparkles size={20} /><p>A little more you. A lot more possibility.</p></div></aside></div></>;
}
