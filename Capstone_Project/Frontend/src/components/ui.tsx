import { useEffect, useRef, type ReactNode } from 'react';
import { ArrowRight, AlertCircle, Check, Compass, LoaderCircle, X } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useApp } from '../context';

export function Brand({ small = false }: { small?: boolean }) {
  return <Link className={`brand ${small ? 'brand-small' : ''}`} to="/discover" aria-label="Evently home"><span className="brand-symbol"><i /><i /><i /></span><span>evently<span className="brand-dot">.</span></span></Link>;
}
export function Spinner({ label = 'Loading your next great experience…' }: { label?: string }) { return <div className="loading-state" role="status"><LoaderCircle className="spin" size={25} /><span>{label}</span></div>; }
export function ErrorState({ message, retry }: { message: string; retry?: () => void }) { return <div className="error-state" role="alert"><AlertCircle size={26} /><h3>Something needs a second try</h3><p>{message}</p>{retry && <button className="button secondary" onClick={retry}>Try again</button>}</div>; }
export function EmptyState({ title, description, action, icon = <Compass size={30} /> }: { title: string; description: string; action?: ReactNode; icon?: ReactNode }) { return <div className="empty-state"><div className="empty-icon">{icon}</div><h3>{title}</h3><p>{description}</p>{action}</div>; }
export function PageHeading({ eyebrow, title, description, action }: { eyebrow?: string; title: string; description: string; action?: ReactNode }) { return <div className="page-heading"><div>{eyebrow && <span className="eyebrow">{eyebrow}</span>}<h1>{title}</h1><p>{description}</p></div>{action}</div>; }
export function Badge({ status }: { status: string }) { return <span className={`status-badge status-${status}`}>{status === 'paid' ? 'Confirmed' : status === 'pending' ? 'Awaiting payment' : status.charAt(0).toUpperCase() + status.slice(1)}</span>; }
export function Modal({ children, title, onClose, wide = false }: { children: ReactNode; title: string; onClose: () => void; wide?: boolean }) {
  const ref = useRef<HTMLDivElement>(null);
  useEffect(() => {
    const previous = document.activeElement as HTMLElement | null;
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    ref.current?.focus();
    function key(event: KeyboardEvent) {
      if (event.key === 'Escape') onClose();
      if (event.key === 'Tab') {
        const elements = ref.current?.querySelectorAll<HTMLElement>('button, a[href], input, select, textarea, [tabindex="0"]');
        if (!elements?.length) return;
        const first = elements[0], last = elements[elements.length - 1];
        if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
        else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
      }
    }
    document.addEventListener('keydown',key);
    return () => { document.body.style.overflow = previousOverflow; document.removeEventListener('keydown',key); previous?.focus(); };
  },[onClose]);
  return <div className="modal-backdrop" onMouseDown={event => { if (event.target === event.currentTarget) onClose(); }}><div ref={ref} className={`modal ${wide ? 'modal-wide' : ''}`} role="dialog" aria-modal="true" aria-label={title} tabIndex={-1}><button className="icon-button modal-close" onClick={onClose} aria-label="Close dialog"><X size={20} /></button>{children}</div></div>;
}
export function Protected({ children, organizer = false }: { children: ReactNode; organizer?: boolean }) {
  const { user,authLoading,openAuth } = useApp();
  if (authLoading) return <Spinner />;
  if (!user) return <EmptyState title={organizer ? 'Bring your next big idea to life' : 'Your experiences, all in one place'} description={organizer ? 'Sign in with an organizer account to create events and welcome your community.' : 'Sign in to book events, see your tickets, and keep the good times going.'} action={<button className="button primary" onClick={openAuth}>Sign in to continue <ArrowRight size={16} /></button>} />;
  if (organizer && user.role === 'attendee') return <EmptyState title="A little organizer magic required" description="This space is for organizer accounts. Sign out and register as an organizer, or try the organizer demo." action={<Link className="button primary" to="/discover">Explore events <ArrowRight size={16} /></Link>} />;
  return <>{children}</>;
}
export function Toast() {
  const { toastMessage } = useApp();
  return toastMessage ? <div className={`toast toast-${toastMessage.type}`} role="status">{toastMessage.type === 'success' ? <Check size={19} /> : <AlertCircle size={19} />}<span>{toastMessage.message}</span></div> : null;
}
