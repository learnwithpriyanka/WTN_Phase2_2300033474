import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';
import { setTimeout as delay } from 'node:timers/promises';

// Real-stack HTTP verification. No substitute backend or in-memory database is started here.
const base=(process.env.TEST_BASE_URL || 'http://localhost:4000').replace(/\/$/,'');
let assertions=0;
const guest={ cookie:'' },organizer={ cookie:'' },student={ cookie:'' },other={ cookie:'' };
async function call(client,method,path,body,expected=200) {
  const response=await fetch(`${base}/api${path}`,{ method,headers:{ 'Content-Type':'application/json',Cookie:client.cookie },body:body===undefined?undefined:JSON.stringify(body),signal:AbortSignal.timeout(25000) });
  const cookie=response.headers.getSetCookie().find(value=>value.startsWith('evently_session='));if(cookie) client.cookie=cookie.split(';')[0];
  const data=(response.headers.get('content-type') || '').includes('json')?await response.json():await response.text();
  assert.equal(response.status,expected,`${method} ${path}: expected ${expected}, got ${response.status}: ${JSON.stringify(data)}`);assertions++;return data;
}
const pass=message=>console.log(`✓ ${message}`);
try {
  let health;
  try { health=await call(guest,'GET','/health'); }
  catch { throw new Error(`The real Spring/MySQL/Kafka stack is not ready at ${base}. Start Docker Desktop, copy .env.example to .env, run docker compose up --build -d, and wait for /api/health to be OK.`); }
  assert.equal(health.status,'ok');assert.equal(health.services.length,7);pass('Spring Cloud Gateway and all seven Spring Boot services are healthy');
  const suffix=randomUUID().slice(0,8);
  const register=(client,role)=>call(client,'POST','/auth/register',{ name:role==='organizer'?'Conference Organizer':'Student Example',email:`${role}-${suffix}-${randomUUID().slice(0,4)}@example.com`,password:'StudentDemo123!',role },201);
  await register(organizer,'organizer');await register(student,'attendee');await register(other,'organizer');
  assert.match(student.cookie,/^evently_session=ey/);
  await call(guest,'GET','/bookings',undefined,401);
  await call(guest,'POST','/auth/register',{ name:'Not an Admin',email:`admin-${suffix}@example.com`,password:'StudentDemo123!',role:'admin' },400);
  const me=await call(student,'GET','/auth/me');assert.equal(me.user.role,'attendee');assert.equal(me.user.passwordHash,undefined);
  const previousCookie=organizer.cookie;
  const updated=await call(organizer,'PATCH','/auth/me',{ name:'Updated Conference Organizer' });assert.equal(updated.user.name,'Updated Conference Organizer');assert.notEqual(organizer.cookie,previousCookie);
  pass('JWT cookie authentication, registration, and role boundaries');

  const category=(await call(organizer,'POST','/categories',{ name:`Technical ${suffix}`,color:'#7856ef' },201)).category;
  const eventInput={ title:`Technical Conference ${suffix}`,summary:'A welcoming technical conference for curious students.',description:'Join practical technical talks, hands-on sessions, and welcoming conversations with a friendly community of students and builders.',categoryId:category.id,location:'Bengaluru',venue:'Student Conference Centre',address:'123 Community Road, Bengaluru',startsAt:new Date(Date.now()+14*86400000).toISOString(),endsAt:new Date(Date.now()+14*86400000+4*3600000).toISOString(),timezone:'Asia/Kolkata',priceCents:100000,capacity:3,image:'conference',status:'published' };
  await call(student,'POST','/events',eventInput,403);
  const event=(await call(organizer,'POST','/events',eventInput,201)).event;
  assert.equal(event.organizerName,'Updated Conference Organizer');
  await call(other,'PUT',`/events/${event.id}`,eventInput,403);
  const found=await call(guest,'GET',`/events?q=${encodeURIComponent(suffix)}&category=${category.id}`);assert.ok(found.events.some(e=>e.id===event.id));
  const draft=(await call(organizer,'POST','/events',{ ...eventInput,title:`Private Draft ${suffix}`,status:'draft' },201)).event;
  await call(guest,'GET',`/events/${draft.id}`,undefined,404);await call(other,'GET',`/events/${draft.id}`,undefined,403);
  pass('Organizer conference creation, categories, discovery, ownership, and private drafts');

  const input={ eventId:event.id,quantity:2,attendeeName:'Student Example',attendeeEmail:me.user.email,idempotencyKey:randomUUID() };
  const booking=(await call(student,'POST','/bookings',input,201)).booking;
  assert.equal(booking.totalCents,210000);assert.equal(booking.feeCents,10000);
  const repeated=(await call(student,'POST','/bookings',input)).booking;assert.equal(repeated.id,booking.id);
  await call(student,'POST','/bookings',{ ...input,quantity:1 },409);
  await call(student,'POST','/bookings',{ ...input,idempotencyKey:randomUUID() },409);
  await call(other,'GET',`/bookings/${booking.id}`,undefined,403);
  await call(student,'POST','/payments/checkout',{ bookingId:booking.id,method:'free',outcome:'success' },400);
  await call(student,'POST','/payments/checkout',{ bookingId:booking.id,method:'card',outcome:'decline' },402);
  const payment=await call(student,'POST','/payments/checkout',{ bookingId:booking.id,method:'upi',outcome:'success' });assert.equal(payment.mode,'sandbox');
  const second=await call(student,'POST','/payments/checkout',{ bookingId:booking.id,method:'upi',outcome:'success' });assert.equal(second.payment.id,payment.payment.id);
  const passes=await call(student,'GET',`/bookings/${booking.id}`);assert.equal(passes.tickets.length,2);assert.notEqual(passes.tickets[0].code,passes.tickets[1].code);assert.match(passes.tickets[0].qrCode,/^data:image\/png;base64,/);
  await call(student,'POST',`/bookings/${booking.id}/cancel`,{},409);
  pass('Authoritative prices, inventory holds, idempotency, sandbox decline/retry, and separate QR passes');

  const held=(await call(student,'POST','/bookings',{ ...input,quantity:1,idempotencyKey:randomUUID() },201)).booking;
  await call(student,'POST',`/bookings/${held.id}/cancel`);
  const availability=(await call(guest,'GET',`/events/${event.id}`)).event;assert.equal(availability.available,1);
  await call(student,'POST','/checkins',{ eventId:event.id,code:passes.tickets[0].ticketNumber },403);
  await call(other,'POST','/checkins',{ eventId:event.id,code:passes.tickets[0].ticketNumber },403);
  await call(organizer,'POST','/checkins',{ eventId:event.id,code:'EV-NOTFOUND-1' },404);
  const admitted=await call(organizer,'POST','/checkins',{ eventId:event.id,code:`EVENTLY:${passes.tickets[0].code}` },201);assert.equal(admitted.checkin.attendeeName,'Student Example');
  const duplicate=await call(organizer,'POST','/checkins',{ eventId:event.id,code:passes.tickets[0].ticketNumber },409);assert.equal(duplicate.code,'ALREADY_CHECKED_IN');
  const report=await call(organizer,'GET',`/organizer/reports/${event.id}`);assert.equal(report.stats.ticketsSold,2);assert.equal(report.stats.revenueCents,200000);assert.equal(report.stats.checkedIn,1);assert.equal(report.stats.attendanceRate,50);
  await call(other,'GET',`/organizer/reports/${event.id}`,undefined,403);
  const csv=await call(organizer,'GET',`/organizer/export?type=attendance&eventId=${event.id}`);assert.ok(csv.includes(passes.tickets[0].ticketNumber));assert.ok(csv.includes('Student Example'));
  pass('Reservation release, one-time QR check-in, private reports, and CSV export');

  const freeEvent=(await call(organizer,'POST','/events',{ ...eventInput,title:`Free Student Meetup ${suffix}`,priceCents:0,capacity:5 },201)).event;
  const freeBooking=(await call(student,'POST','/bookings',{ ...input,eventId:freeEvent.id,quantity:1,idempotencyKey:randomUUID() },201)).booking;
  assert.equal(freeBooking.totalCents,0);await call(student,'POST','/payments/checkout',{ bookingId:freeBooking.id,method:'free',outcome:'success' });
  await call(organizer,'POST','/checkins',{ eventId:freeEvent.id,code:passes.tickets[1].ticketNumber },409);
  pass('Free registration and wrong-event ticket rejection');

  let notification;
  for(let attempt=0;attempt<25;attempt++) {
    const inbox=await call(student,'GET','/notifications');notification=inbox.notifications.find(n=>n.type==='booking' && n.link===`/tickets/${booking.id}`);
    if(notification) break;await delay(1000);
  }
  assert.ok(notification,'Real Kafka booking notification must arrive within 25 seconds. Check Kafka and NotificationService logs.');
  await call(student,'PATCH','/notifications/read',{});
  const csrf=await fetch(`${base}/api/auth/logout`,{ method:'POST',headers:{ Origin:'https://untrusted.example',Cookie:student.cookie } });assert.equal(csrf.status,403);assertions++;
  await call(organizer,'DELETE',`/events/${draft.id}`);
  await call(organizer,'DELETE',`/events/${event.id}`,undefined,409);
  await call(student,'POST','/auth/logout',{});await call(student,'GET','/auth/me',undefined,401);
  pass('Real Kafka notification delivery, read state, browser origin guard, cancellation rules, and logout');
  console.log(`\n${assertions} HTTP assertions passed against the real Spring/MySQL/Kafka stack.\nTest accounts/events remain as labeled sample records (${suffix}); no existing user data was deleted.\n`);
} catch(error) { console.error(`\nINTEGRATION TEST FAILED\n${error.stack || error.message}\n`);process.exitCode=1; }
