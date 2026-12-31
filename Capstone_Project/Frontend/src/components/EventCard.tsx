import { ArrowUpRight, CalendarDays, Heart, MapPin } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useApp } from '../context';
import { date, money, pictures, time } from '../lib';
import type { EventRecord } from '../types';

export default function EventCard({ event }: { event: EventRecord }) {
  const { saved,toggleSaved } = useApp();
  const isSaved = saved.includes(event.id);
  return <article className="event-card"><div className={`event-card-image image-${event.image}`}><Link to={`/events/${event.id}`} tabIndex={-1} aria-hidden="true"><img src={pictures[event.image]} alt="" loading="lazy" /></Link><span className="event-category" style={{ '--category-color': event.categoryColor } as React.CSSProperties}><span />{event.categoryName}</span><button className={`save-button ${isSaved ? 'saved' : ''}`} aria-label={isSaved ? `Unsave ${event.title}` : `Save ${event.title}`} onClick={() => toggleSaved(event.id)}><Heart size={17} fill={isSaved ? 'currentColor' : 'none'} strokeWidth={1.8} /></button>{event.available === 0 && <span className="sold-out-label">Sold out</span>}</div><div className="event-card-body"><div className="event-date"><CalendarDays size={13} />{date(event.startsAt,{ weekday: 'short' },event.timezone)}<span>·</span>{time(event.startsAt,event.timezone)}</div><Link to={`/events/${event.id}`} className="event-title">{event.title}</Link><div className="event-location"><MapPin size={14} /><span>{event.venue}, {event.location}</span></div><div className="event-card-footer"><span className="event-price">{event.priceCents === 0 ? <><strong className="free-price">Free</strong><span>Good things, no price tag</span></> : <><strong>{money(event.priceCents)}</strong><span> / person</span></>}</span><Link to={`/events/${event.id}`} className="card-arrow" aria-label={`View ${event.title}`}><ArrowUpRight size={18} /></Link></div></div></article>;
}
