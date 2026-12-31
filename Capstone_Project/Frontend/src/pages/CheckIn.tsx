import { useEffect, useRef, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ArrowUpRight, Camera, CameraOff, CheckCircle2, Clock3, LoaderCircle, QrCode, ScanLine, Search, ShieldCheck, Ticket, Users, XCircle } from 'lucide-react';
import { useApp } from '../context';
import { date, HttpError, messageOf, post, time, useApi } from '../lib';
import type { Checkin, EventRecord } from '../types';
import { EmptyState, ErrorState, PageHeading, Protected, Spinner } from '../components/ui';
import type { IScannerControls } from '@zxing/browser';

export default function CheckIn() { return <Protected organizer><CheckInDesk /></Protected>; }
function CheckInDesk() {
  const [params,setParams] = useSearchParams();
  const eventId = params.get('eventId') || '';
  const { data: events,loading: eventsLoading,error: eventsError,reload: reloadEvents } = useApi<{ events: EventRecord[] }>('/events/managed');
  const { data,reload,loading,error } = useApi<{ checkins: Checkin[]; total: number }>(eventId ? `/checkins/${eventId}` : null);
  const [code,setCode] = useState('');
  const [busy,setBusy] = useState(false);
  const [camera,setCamera] = useState(false);
  const [cameraStarting,setCameraStarting] = useState(false);
  const [cameraError,setCameraError] = useState('');
  const [result,setResult] = useState<{ ok: boolean; message: string; detail: string } | null>(null);
  const videoRef = useRef<HTMLVideoElement>(null);
  const controls = useRef<IScannerControls | null>(null);
  const cameraGeneration = useRef(0);
  const checking = useRef(false);
  const publishedEvents = events?.events.filter(e => e.status === 'published') || [];
  const event = events?.events.find(e => e.id === eventId);
  useEffect(() => { if (!eventId && publishedEvents.length) setParams({ eventId:publishedEvents[0].id },{ replace:true }); },[events,eventId]);
  function stopCamera() { cameraGeneration.current++; controls.current?.stop(); controls.current = null; setCamera(false); setCameraStarting(false); }
  useEffect(() => {
    stopCamera(); setResult(null); setCode('');
    return () => { cameraGeneration.current++; controls.current?.stop(); controls.current = null; };
  },[eventId]);
  async function checkTicket(value: string) {
    if (checking.current || !eventId) return;
    checking.current = true; setBusy(true); setResult(null); stopCamera();
    try {
      const { checkin,message } = await post<{ checkin: Checkin; message: string }>('/checkins',{ code:value.trim(),eventId });
      setResult({ ok:true,message,detail:`${checkin.ticketNumber} · Checked in at ${time(checkin.checkedInAt)}` });
      setCode(''); reload();
    } catch (error) {
      const checkin = error instanceof HttpError ? error.data?.checkin : null;
      setResult({ ok:false,message:messageOf(error),detail:checkin ? `Previously admitted at ${time(checkin.checkedInAt)} on ${date(checkin.checkedInAt)}. Do not admit again.` : 'Check the event selection and ticket number, then try again.' });
    } finally { checking.current = false; setBusy(false); }
  }
  async function startCamera() {
    setCameraError(''); setCameraStarting(true); setCamera(true);
    const generation = ++cameraGeneration.current;
    try {
      const { BrowserQRCodeReader } = await import('@zxing/browser');
      if (generation !== cameraGeneration.current || !videoRef.current) return;
      const reader = new BrowserQRCodeReader();
      const scanner = await reader.decodeFromVideoDevice(undefined,videoRef.current,(result,_error,scannerControls) => {
        if (result && generation === cameraGeneration.current) { scannerControls.stop(); void checkTicket(result.getText()); }
      });
      if (generation !== cameraGeneration.current) scanner.stop();
      else { controls.current = scanner; setCameraStarting(false); }
    } catch (error) {
      if (generation !== cameraGeneration.current) return;
      stopCamera(); setCameraError('We couldn’t open your camera. Allow camera access in your browser, use localhost or HTTPS, or enter the ticket number below.');
    }
  }
  function submit(event: FormEvent) { event.preventDefault(); void checkTicket(code); }
  return <><PageHeading eyebrow="THE BEST PART? SAYING WELCOME." title="Good people. Right this way." description="Scan an entry pass or enter a ticket number. We’ll take care of the list." action={<Link className="button secondary" to="/organizer/reports">Attendance report <ArrowUpRight size={16} /></Link>} />{eventsLoading ? <Spinner /> : eventsError ? <ErrorState message={eventsError} retry={reloadEvents} /> : !publishedEvents.length ? <EmptyState icon={<QrCode size={30} />} title="First, something to welcome people to." description="Publish an event and sell your first tickets. Your check-in desk will be ready when you are." action={<Link className="button primary" to="/organizer/events/new">Create an event <ArrowUpRight size={16} /></Link>} /> : <><div className="checkin-event-selector"><span className="fact-icon"><Ticket size={21} /></span><label>Your check-in desk<select value={eventId} onChange={e => setParams({ eventId:e.target.value })}>{publishedEvents.map(event => <option key={event.id} value={event.id}>{event.title} — {date(event.startsAt)}</option>)}</select></label><span className="checkin-live"><span className="online-dot" /> DESK OPEN</span></div><div className="checkin-layout"><div className="checkin-scanner form-card"><div className="scanner-heading"><QrCode size={21} /><h2>A quick scan. A warm welcome.</h2></div><div className={`camera-area ${camera ? 'camera-active' : ''}`}><video ref={videoRef} autoPlay playsInline muted hidden={!camera} />{camera ? <><div className="scan-corners"><i /><i /><i /><i /></div>{cameraStarting && <div className="camera-loading"><LoaderCircle className="spin" size={27} /><span>Opening your camera…</span></div>}<button type="button" className="button secondary camera-stop" onClick={stopCamera}><CameraOff size={16} /> Stop camera</button></> : <><div className="scanner-illustration"><QrCode size={68} strokeWidth={1} /><span /><i /><i /><i /><i /></div><h3>Every good time starts here.</h3><p>Point your camera at an Evently QR pass.<br />We’ll check it in instantly.</p><button className="button primary" type="button" onClick={startCamera} disabled={busy}><Camera size={17} /> Open camera</button></>}</div>{cameraError && <div className="form-error" role="alert">{cameraError}</div>}<div className="or-divider"><span>or keep it simple</span></div><form onSubmit={submit} className="manual-checkin"><label>Ticket number or QR content<div><input value={code} onChange={e => setCode(e.target.value)} placeholder="EV-XXXXXXXX-1 or EVENTLY:…" minLength={5} maxLength={100} required autoComplete="off" /><button className="button primary" disabled={busy || !eventId}>{busy ? <LoaderCircle className="spin" size={18} /> : <><CheckCircle2 size={17} /> Check in</>}</button></div></label></form>{result && <div className={`checkin-result ${result.ok ? 'success' : 'failure'}`} role="status">{result.ok ? <CheckCircle2 size={28} /> : <XCircle size={28} />}<div><strong>{result.message}</strong><p>{result.detail}</p></div></div>}<p className="booking-reassurance"><ShieldCheck size={13} /> Every QR pass is unique. Every entry is checked once.</p></div><aside><div className="checkin-count-card"><span className="stat-icon stat-purple"><Users size={23} /></span><span>Good people welcomed</span><strong>{data?.total || 0}<small> / {event?.sold || 0}</small></strong><div className="mini-progress"><span style={{ width:`${event?.sold ? (data?.total || 0) / event.sold * 100 : 0}%` }} /></div><p>{event?.sold ? `${Math.round((data?.total || 0) / event.sold * 100)}% of ticket holders checked in` : 'Your first guest is a great feeling.'}</p></div><div className="form-card recent-checkins"><h3><Clock3 size={17} />Just walked in</h3>{loading ? <Spinner label="Updating the list…" /> : error ? <ErrorState message={error} retry={reload} /> : data?.checkins.length ? data.checkins.slice(0,8).map(checkin => <div className="checkin-person" key={checkin.id}><span><CheckCircle2 size={17} /></span><div><strong>{checkin.attendeeName}</strong><small>{checkin.ticketNumber}</small></div><time>{time(checkin.checkedInAt)}</time></div>) : <div className="small-empty"><Users size={27} /><p>The room is waiting.<br />Your first check-in will appear here.</p></div>}<button className="text-button" onClick={reload}>Refresh guest list</button></div></aside></div></>}</>;
}
