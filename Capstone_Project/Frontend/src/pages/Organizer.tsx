import { useCallback, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, ArrowUpRight, BarChart3, CalendarDays, CheckCircle2, ChevronRight, Download, Edit3, Eye, IndianRupee, LoaderCircle, Plus, QrCode, Shapes, Ticket, Trash2, Users } from 'lucide-react';
import { useApp } from '../context';
import { api, date, messageOf, money, pictures, post, useApi } from '../lib';
import type { Category, Report } from '../types';
import { Badge, EmptyState, ErrorState, Modal, PageHeading, Protected, Spinner } from '../components/ui';

export default function Organizer() { return <Protected organizer><OrganizerDashboard /></Protected>; }
function OrganizerDashboard() {
  const { user,toast } = useApp();
  const { data,loading,error,reload } = useApi<Report>('/organizer/dashboard');
  const [manageCategories,setManageCategories] = useState(false);
  const [cancelling,setCancelling] = useState<Report['events'][number] | null>(null);
  const [busy,setBusy] = useState(false);
  const closeCategories = useCallback(() => setManageCategories(false),[]);
  const closeCancel = useCallback(() => { if (!busy) setCancelling(null); },[busy]);
  async function cancelEvent() {
    if (!cancelling) return;
    setBusy(true);
    try { await api(`/events/${cancelling.id}`,{ method: 'DELETE' }); setCancelling(null); toast('Event cancelled.'); reload(); }
    catch (error) { toast(messageOf(error),'error'); }
    finally { setBusy(false); }
  }
  return <><PageHeading eyebrow="YOUR ORGANIZER WORKSPACE" title={`Good things start with you, ${user?.name.split(' ')[0]}.`} description="A little overview of the experiences you’re bringing to life." action={<Link className="button primary" to="/organizer/events/new"><Plus size={17} /> Create an event</Link>} />{loading ? <Spinner label="Gathering the little details…" /> : error || !data ? <ErrorState message={error || 'Could not load your dashboard.'} retry={reload} /> : <><Stats report={data} /><div className="organizer-quick-links"><Link to="/organizer/check-in"><span><QrCode size={21} /></span><div><strong>Welcome your people</strong><small>Scan tickets and check in attendees</small></div><ArrowUpRight size={19} /></Link><Link to="/organizer/reports"><span><BarChart3 size={21} /></span><div><strong>The bigger picture</strong><small>Booking and attendance insights</small></div><ArrowUpRight size={19} /></Link><button onClick={() => setManageCategories(true)}><span><Shapes size={21} /></span><div><strong>Keep things organized</strong><small>Create and manage event categories</small></div><ArrowUpRight size={19} /></button></div><section className="organizer-events"><div className="section-header"><div><span className="eyebrow">MADE BY YOU, REMEMBERED BY EVERYONE</span><h2>Your experiences<span className="heading-period">.</span></h2></div><a className="button secondary button-small" href="/api/organizer/export?type=events" download><Download size={15} /> Export</a></div>{data.events.length ? <div className="table-container"><table><thead><tr><th>Event</th><th>Status</th><th>Tickets sold</th><th>Revenue</th><th>Checked in</th><th className="align-right">Manage</th></tr></thead><tbody>{data.events.map(event => <tr key={event.id}><td><div className="table-event"><img src={pictures[event.image]} alt="" /><div><Link to={`/events/${event.id}`}>{event.title}</Link><span>{date(event.startsAt,{ year: 'numeric' },event.timezone)} · {event.location}</span></div></div></td><td><Badge status={event.status} /></td><td><strong>{event.ticketsSold}<span className="muted"> / {event.capacity}</span></strong><div className="mini-progress"><span style={{ width: `${Math.min(100,event.ticketsSold / event.capacity * 100)}%` }} /></div></td><td className="table-money">{money(event.revenueCents)}</td><td>{event.checkedIn}<span className="muted"> / {event.ticketsSold}</span></td><td><div className="table-actions"><Link className="icon-button" to={`/organizer/reports?eventId=${event.id}`} title="View reports" aria-label={`View reports for ${event.title}`}><BarChart3 size={16} /></Link>{event.status !== 'cancelled' && <><Link className="icon-button" to={`/organizer/events/${event.id}/edit`} title="Edit event" aria-label={`Edit ${event.title}`}><Edit3 size={16} /></Link><button className="icon-button danger-hover" title="Cancel event" aria-label={`Cancel ${event.title}`} onClick={() => setCancelling(event)}><Trash2 size={16} /></button></>}</div></td></tr>)}</tbody></table></div> : <EmptyState icon={<CalendarDays size={30} />} title="A blank calendar. So much possibility." description="Create your first event, set the scene, and invite your community." action={<Link className="button primary" to="/organizer/events/new">Create your first event <Plus size={16} /></Link>} />}</section><div className="dashboard-bottom"><section className="form-card"><div className="section-header"><h3>Fresh off the booking list</h3><Link className="text-button" to="/organizer/reports">See all <ArrowRight size={14} /></Link></div>{data.bookings.filter(b => b.status === 'paid').length ? <div className="recent-bookings">{data.bookings.filter(b => b.status === 'paid').slice(0,5).map(booking => <div key={booking.id}><span className="recent-booking-icon"><Ticket size={17} /></span><div><strong>{booking.attendeeName}</strong><small>{booking.event.title} · {booking.quantity} {booking.quantity === 1 ? 'ticket' : 'tickets'}</small></div><span>{money(booking.quantity * booking.unitPriceCents)}</span></div>)}</div> : <div className="small-empty"><Ticket size={26} /><p>Your first booking is a good feeling.<br />It’ll show up right here.</p></div>}</section><section className="organizer-tip"><span className="tip-stars">✦ <i>✦</i></span><span className="eyebrow">A LITTLE ORGANIZER WISDOM</span><h3>People won’t remember<br />every detail.<br /><em>They’ll remember<br />how it felt.</em></h3><p>Make room for connections, not just a schedule.</p></section></div></>}{manageCategories && <CategoryManager onClose={closeCategories} />}{cancelling && <Modal title="Cancel event" onClose={closeCancel}><div className="confirmation-modal"><span className="empty-icon"><CalendarDays size={27} /></span><h2>Cancel this experience?</h2><p>“{cancelling.title}” will no longer accept bookings. Events with sold or reserved tickets cannot be cancelled.</p><div className="inline-actions"><button className="button secondary" disabled={busy} onClick={closeCancel}>Keep event</button><button className="button danger" disabled={busy} onClick={cancelEvent}>{busy ? <LoaderCircle className="spin" size={16} /> : 'Cancel event'}</button></div></div></Modal>}</>;
}
export function Stats({ report }: { report: Report }) {
  const items = [
    { label: 'Experiences created',value: report.stats.events,icon: CalendarDays,color: 'purple',note: 'Ideas you brought to life' },
    { label: 'Tickets booked',value: report.stats.ticketsSold,icon: Ticket,color: 'blue',note: 'Reasons to show up' },
    { label: 'Ticket revenue',value: money(report.stats.revenueCents),icon: IndianRupee,color: 'green',note: 'Simulated · excludes fees' },
    { label: 'People welcomed',value: report.stats.checkedIn,icon: Users,color: 'orange',note: `${report.stats.attendanceRate}% attendance rate` },
  ];
  return <div className="stats-grid">{items.map(({ label,value,icon: Icon,color,note }) => <div className="stat-card" key={label}><div><span>{label}</span><span className={`stat-icon stat-${color}`}><Icon size={19} /></span></div><strong>{value}</strong><small>{note}</small></div>)}</div>;
}
export function CategoryManager({ onClose }: { onClose: () => void }) {
  const { user,toast } = useApp();
  const { data,loading,error,reload } = useApi<{ categories: Category[] }>('/categories');
  const [name,setName] = useState('');
  const [color,setColor] = useState('#7856ef');
  const [busy,setBusy] = useState(false);
  const [formError,setFormError] = useState('');
  async function create(event: FormEvent) {
    event.preventDefault(); setBusy(true); setFormError('');
    try { await post('/categories',{ name,color }); setName(''); reload(); toast('A new category, a few more possibilities.'); }
    catch (error) { setFormError(messageOf(error)); } finally { setBusy(false); }
  }
  async function remove(id: string) { setBusy(true); setFormError(''); try { await api(`/categories/${id}`,{ method: 'DELETE' }); reload(); toast('Category removed.'); } catch (error) { setFormError(messageOf(error)); } finally { setBusy(false); } }
  return <Modal title="Manage event categories" onClose={onClose}><div className="category-manager"><span className="eyebrow">A PLACE FOR EVERY PASSION</span><h2>Keep things organized.</h2><p>Add categories to help people find their kind of experience.</p><form onSubmit={create} className="category-create"><label>Category name<input value={name} onChange={e => setName(e.target.value)} placeholder="e.g. Photography" minLength={2} maxLength={40} required /></label><label>Color<input type="color" value={color} onChange={e => setColor(e.target.value)} /></label><button className="button primary" disabled={busy} aria-label="Add category"><Plus size={19} /></button></form>{formError && <div className="form-error" role="alert">{formError}</div>}{loading ? <Spinner /> : error ? <ErrorState message={error} retry={reload} /> : <div className="category-manage-list">{data?.categories.map(category => <div key={category.id}><span style={{ background: category.color }} /><strong>{category.name}</strong><small>{category.eventCount} upcoming</small>{user?.role === 'admin' && <button className="icon-button danger-hover" disabled={busy} onClick={() => remove(category.id)} aria-label={`Delete ${category.name}`}><Trash2 size={15} /></button>}</div>)}</div>}<p className="micro-copy">All organizers can add categories. Only administrators can remove unused categories.</p></div></Modal>;
}
