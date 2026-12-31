export type { User, EventRecord, BookingRecord, Role } from './contracts';
import type { BookingRecord, EventRecord } from './contracts';
export interface Category { id: string; name: string; color: string; eventCount: number }
export interface Booking extends Omit<BookingRecord, 'status'> { status: 'pending' | 'paid' | 'cancelled' | 'expired'; event: EventRecord }
export interface Ticket { id: string; bookingId: string; userId: string; eventId: string; code: string; ticketNumber: string; createdAt: string; qrCode: string }
export interface Notification { id: string; title: string; message: string; type: string; link: string; isRead: boolean; createdAt: string }
export interface Checkin { id: string; eventId: string; ticketId: string; ticketNumber: string; attendeeName: string; attendeeEmail: string; checkedInAt: string }
export interface Attendee { id: string; bookingId: string; eventId: string; ticketNumber: string; attendeeName: string; attendeeEmail: string; eventTitle: string; checkedInAt: string | null }
export interface Report {
  events: (EventRecord & { bookings: number; ticketsSold: number; revenueCents: number; checkedIn: number })[];
  bookings: Booking[];
  attendees: Attendee[];
  checkins: Checkin[];
  stats: { events: number; ticketsSold: number; revenueCents: number; feesCents: number; checkedIn: number; attendanceRate: number };
}
