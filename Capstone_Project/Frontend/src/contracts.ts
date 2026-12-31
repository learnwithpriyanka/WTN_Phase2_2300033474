export type Role = 'attendee' | 'organizer' | 'admin';
export interface User {
  id: string;
  name: string;
  email: string;
  role: Role;
  createdAt: string;
}
export interface EventRecord {
  id: string;
  title: string;
  description: string;
  summary: string;
  categoryId: string;
  categoryName: string;
  categoryColor: string;
  organizerId: string;
  organizerName: string;
  location: string;
  venue: string;
  address: string;
  startsAt: string;
  endsAt: string;
  timezone: string;
  priceCents: number;
  capacity: number;
  sold: number;
  reserved: number;
  available: number;
  image: string;
  status: 'draft' | 'published' | 'cancelled';
  featured: boolean;
  createdAt: string;
}
export interface BookingRecord {
  id: string;
  userId: string;
  eventId: string;
  quantity: number;
  unitPriceCents: number;
  feeCents: number;
  totalCents: number;
  status: 'pending' | 'paid' | 'cancelled' | 'expired';
  expiresAt: string;
  createdAt: string;
  paidAt: string | null;
  paymentId: string | null;
  attendeeName: string;
  attendeeEmail: string;
}
