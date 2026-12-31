import { useEffect, useRef, useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { ArrowLeft, ArrowRight, CalendarDays, Check, Clock3, CreditCard, Landmark, LoaderCircle, MapPin, ShieldCheck, Smartphone, Ticket } from 'lucide-react';
import { useApp } from '../context';
import { date, messageOf, money, pictures, post, useApi } from '../lib';
import type { Booking, EventRecord } from '../types';
import { ErrorState, PageHeading, Protected, Spinner } from '../components/ui';

export default function Checkout() { return <Protected><CheckoutForm /></Protected>; }
function CheckoutForm() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const { user,toast } = useApp();
  const { data,loading,error,reload } = useApi<{ event: EventRecord }>(`/events/${id}`);
  const resumeId = params.get('booking');
  const resume = useApi<{ booking: Booking }>(resumeId ? `/bookings/${encodeURIComponent(resumeId)}` : null);
  const parsedQuantity = Number(params.get('quantity'));
  const quantity = Number.isInteger(parsedQuantity) && parsedQuantity >= 1 && parsedQuantity <= 5 ? parsedQuantity : 1;
  const [name,setName] = useState(user?.name || '');
  const [email,setEmail] = useState(user?.email || '');
  const [method,setMethod] = useState('upi');
  const [outcome,setOutcome] = useState('success');
  const [agreed,setAgreed] = useState(false);
  const [busy,setBusy] = useState(false);
  const [formError,setFormError] = useState('');
  const [booking,setBooking] = useState<Booking | null>(null);
  const [remaining,setRemaining] = useState(0);
  const key = useRef(crypto.randomUUID());
  useEffect(() => {
    if (resume.data && resume.data.booking.eventId === id) {
      const current = resume.data.booking;
      if (current.status === 'paid') { navigate(`/tickets/${current.id}`,{ replace:true }); return; }
      if (current.status === 'pending') { setBooking(current); setName(current.attendeeName); setEmail(current.attendeeEmail); }
      else setFormError(`This booking is ${current.status}. Submit to make a new reservation.`);
    }
  },[resume.data,id]);
  useEffect(() => {
    if (!booking) return;
    function tick() { setRemaining(Math.max(0,Math.floor((Date.parse(booking!.expiresAt) - Date.now()) / 1000))); }
    tick(); const interval = setInterval(tick,1000); return () => clearInterval(interval);
  },[booking]);
  if (loading || resume.loading) return <Spinner />;
  if (error || !data) return <ErrorState message={error || 'Event not found.'} retry={reload} />;
  if (resume.error) return <ErrorState message={resume.error} retry={resume.reload} />;
  if (resume.data && (resume.data.booking.eventId !== id || resume.data.booking.quantity !== quantity)) return <ErrorState message="The booking details don’t match this checkout. Return to My tickets and open your booking again." />;
  const event = data.event;
  const subtotal = event.priceCents * quantity;
  const fees = Math.round(subtotal * 0.05);
  const total = subtotal + fees;
  async function submit(e: FormEvent) {
    e.preventDefault(); if (!agreed) return;
    setBusy(true); setFormError('');
    try {
      let current = booking;
      if (current && Date.parse(current.expiresAt) <= Date.now()) { setBooking(null); key.current = crypto.randomUUID(); current = null; }
      if (!current) {
        const result = await post<{ booking: Booking }>('/bookings',{ eventId: event.id,quantity,attendeeName: name,attendeeEmail: email,idempotencyKey: key.current });
        current = result.booking; setBooking(current);
      }
      await post('/payments/checkout',{ bookingId: current.id,method: total === 0 ? 'free' : method,outcome: total === 0 ? 'success' : outcome });
      toast('It’s a plan! Your QR entry pass is ready.');
      navigate(`/tickets/${current.id}?success=true`,{ replace: true });
    } catch (error) { setFormError(messageOf(error)); }
    finally { setBusy(false); }
  }
  async function cancelReservation() {
    if (!booking) return;
    setBusy(true); setFormError('');
    try { await post(`/bookings/${booking.id}/cancel`); setBooking(null); key.current = crypto.randomUUID(); }
    catch (error) { setFormError(messageOf(error)); }
    finally { setBusy(false); }
  }
  return <><Link className="back-link" to={`/events/${event.id}`}><ArrowLeft size={15} /> Back to event</Link><PageHeading eyebrow="ALMOST A GREAT MEMORY" title="Let’s make it a plan." description="A few little details, and you’re on the list." /><div className="checkout-steps"><span className="complete"><Check size={13} /> Choose an experience</span><span /><span className="current"><b>2</b> Make it yours</span><span /><span><b>3</b> You’re in</span></div><form onSubmit={submit} className="checkout-layout"><div className="checkout-main"><section className="form-card"><div className="form-card-heading"><span>01</span><div><h2>Who’s coming along?</h2><p>Your tickets will be linked to these attendee details.</p></div></div><div className="form-grid"><label>Full name<input value={name} onChange={e => setName(e.target.value)} required minLength={2} maxLength={100} disabled={Boolean(booking)} autoComplete="name" /></label><label>Email address<input value={email} onChange={e => setEmail(e.target.value)} type="email" required disabled={Boolean(booking)} autoComplete="email" /></label></div>{quantity > 1 && <p className="field-hint">All {quantity} passes will use the lead attendee’s details. Share one unique QR pass with each guest.</p>}{booking && <div className="reservation-timer"><Clock3 size={16} /><span>{remaining > 0 ? `Your ${quantity === 1 ? 'spot is' : 'spots are'} held for ${Math.floor(remaining / 60)}:${String(remaining % 60).padStart(2,'0')}` : 'Your hold has expired. Submit again to reserve new spots.'}</span><button type="button" className="text-button" onClick={cancelReservation} disabled={busy}>Release hold</button></div>}</section><section className="form-card"><div className="form-card-heading"><span>02</span><div><h2>{total === 0 ? 'No payment. Just possibility.' : 'A small step to a great experience.'}</h2><p>{total === 0 ? 'This experience is free. You’ll still get a QR entry pass.' : 'Choose how you’d like to simulate your payment.'}</p></div></div><div className="sandbox-banner"><ShieldCheck size={21} /><div><strong>Payment sandbox — not a real charge</strong><p>Don’t enter real card or bank details. This checkout simulates a payment for demonstration only.</p></div></div>{total > 0 && <><div className="payment-methods">{[{ id: 'upi',name: 'UPI',hint: 'Simulated instant pay',icon: Smartphone },{ id: 'card',name: 'Card',hint: 'Simulated card payment',icon: CreditCard },{ id: 'netbanking',name: 'Net banking',hint: 'Simulated bank transfer',icon: Landmark }].map(({ id,name,hint,icon: Icon }) => <label className={`payment-method ${method === id ? 'selected' : ''}`} key={id}><input type="radio" name="payment-method" value={id} checked={method === id} onChange={() => setMethod(id)} /><Icon size={21} /><span><strong>{name}</strong><small>{hint}</small></span><span className="radio-indicator">{method === id && <span />}</span></label>)}</div><label className="simulation-outcome">Sandbox result<select value={outcome} onChange={e => setOutcome(e.target.value)}><option value="success">Successful payment</option><option value="decline">Declined payment (test error handling)</option></select></label></>}</section><label className="terms-checkbox"><input type="checkbox" checked={agreed} onChange={e => setAgreed(e.target.checked)} required /><span>I understand this is a demo booking. No real money is charged, and this pass does not grant admission to a real event.</span></label>{formError && <div className="form-error" role="alert">{formError}</div>}</div><aside className="order-summary form-card"><div className="order-summary-title"><Ticket size={19} /><h2>Your next good plan</h2></div><img src={pictures[event.image]} alt="" className="order-event-image" /><span className="category-text" style={{ color: event.categoryColor }}>{event.categoryName}</span><h3>{event.title}</h3><p className="order-event-meta"><CalendarDays size={14} />{date(event.startsAt,{ weekday: 'short',year: 'numeric' },event.timezone)}</p><p className="order-event-meta"><MapPin size={14} />{event.venue}, {event.location}</p><div className="order-lines"><div><span>General admission × {quantity}</span><strong>{subtotal ? money(subtotal) : 'Free'}</strong></div><div><span>Platform fee (5%)</span><strong>{money(fees)}</strong></div><div className="order-total"><strong>Total</strong><strong>{money(total)}</strong></div></div><button className="button primary full-width" disabled={busy || !agreed}>{busy ? <><LoaderCircle size={17} className="spin" /> Getting things ready…</> : <>{total ? `Simulate payment · ${money(total)}` : 'Confirm my spot'}<ArrowRight size={17} /></>}</button><p className="booking-reassurance"><ShieldCheck size={13} /> Sandbox checkout · INR</p><p className="micro-copy">QR passes appear in My tickets after confirmation. All bookings are final in this demo.</p></aside></form></>;
}
