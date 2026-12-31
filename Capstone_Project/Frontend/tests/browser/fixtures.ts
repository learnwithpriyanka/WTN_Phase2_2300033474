import type { Page } from '@playwright/test';

// UI-only fixtures. These do not stand in for backend/MySQL/Kafka integration tests.
export const categories=[{ id:'technology',name:'Technology',color:'#7656ed',eventCount:1 },{ id:'design',name:'Design',color:'#ee8e58',eventCount:1 },{ id:'music',name:'Music',color:'#da68a3',eventCount:1 }];
const base={ organizerId:'organizer-1',organizerName:'Evently Collective',description:'A welcoming experience with new ideas, good conversations, and a little room for possibility.\n\nDoors open 30 minutes before the event. Bring your QR entry pass.',startsAt:new Date(Date.now()+18*86400000).toISOString(),endsAt:new Date(Date.now()+18*86400000+4*3600000).toISOString(),timezone:'Asia/Kolkata',capacity:100,sold:0,reserved:0,available:100,featured:true,status:'published',createdAt:new Date().toISOString(),address:'123 Community Road, Bengaluru' };
export const seedEvents=[
  { ...base,id:'event-tech',title:'Tech Forward Summit',summary:'Big ideas. Bold builders. A day of possibility.',categoryId:'technology',categoryName:'Technology',categoryColor:'#7656ed',location:'Bengaluru',venue:'Bangalore International Centre',priceCents:149900,image:'conference' },
  { ...base,id:'event-design',title:'Designers, After Hours',summary:'A little inspiration and a few new creative friends.',categoryId:'design',categoryName:'Design',categoryColor:'#ee8e58',location:'Mumbai',venue:'The Design Foundry',priceCents:79900,image:'design' },
  { ...base,id:'event-music',title:'Sunset Sessions',summary:'An evening of local artists and warm lights.',categoryId:'music',categoryName:'Music',categoryColor:'#da68a3',location:'Pune',venue:'The Urban Amphitheatre',priceCents:0,image:'music' },
];
export async function fixtures(page: Page,role: 'guest'|'attendee'|'organizer'='attendee') {
  let user: any=role==='guest'?null:{ id:role==='organizer'?'organizer-1':'student-1',name:role==='organizer'?'Maya Sharma':'Alex Morgan',email:role==='organizer'?'maya@evently.local':'alex@evently.local',role,createdAt:new Date().toISOString() };
  const events=[...seedEvents];let booking: any=null;let paid=false;
  await page.route('**/api/**',async route=>{
    const request=route.request(),url=new URL(request.url()),path=url.pathname,method=request.method();
    let status=200,data: unknown;
    if(path==='/api/auth/session') data={ user };
    else if(path==='/api/auth/config') data={ demoEnabled:true,paymentMode:'sandbox' };
    else if(path==='/api/auth/login') { user={ id:'student-1',name:'Alex Morgan',email:'alex@evently.local',role:'attendee',createdAt:new Date().toISOString() };data={ user }; }
    else if(path==='/api/notifications') data={ notifications:[],unread:0 };
    else if(path==='/api/categories') data={ categories };
    else if(path==='/api/events/managed') data={ events };
    else if(path==='/api/events' && method==='POST') { const input=request.postDataJSON();events.push({ ...base,...input,id:'created-event',categoryName:'Technology',categoryColor:'#7656ed',sold:0,available:input.capacity,reserved:0 });status=201;data={ event:events.at(-1) }; }
    else if(path==='/api/events') {
      let result=events.filter(e=>(!url.searchParams.get('q') || e.title.toLowerCase().includes(url.searchParams.get('q')!.toLowerCase())) && (!url.searchParams.get('category') || e.categoryId===url.searchParams.get('category')) && (!url.searchParams.get('location') || e.location===url.searchParams.get('location')) && (url.searchParams.get('free')!=='true' || e.priceCents===0));
      if(url.searchParams.get('sort')==='price') result=result.sort((a,b)=>a.priceCents-b.priceCents);
      data={ events:result,total:result.length,locations:['Bengaluru','Mumbai','Pune'] };
    }
    else if(path.startsWith('/api/events/')) { const event=events.find(e=>e.id===path.split('/').at(-1));status=event?200:404;data=event?{ event }:{ error:'Event not found.' }; }
    else if(path==='/api/organizer/dashboard') data={ events:events.map(e=>({ ...e,bookings:0,ticketsSold:0,revenueCents:0,checkedIn:0 })),bookings:[],attendees:[],checkins:[],stats:{ events:events.length,ticketsSold:0,revenueCents:0,feesCents:0,checkedIn:0,attendanceRate:0 } };
    else if(path==='/api/bookings' && method==='POST') {
      const input=request.postDataJSON(),event=events.find(e=>e.id===input.eventId)!;const subtotal=event.priceCents*input.quantity;
      booking={ ...input,id:'booking-1',userId:user.id,unitPriceCents:event.priceCents,feeCents:Math.round(subtotal*.05),totalCents:subtotal+Math.round(subtotal*.05),status:'pending',expiresAt:new Date(Date.now()+15*60000).toISOString(),createdAt:new Date().toISOString(),paidAt:null,paymentId:null,event };status=201;data={ booking };
    }
    else if(path==='/api/payments/checkout') { paid=true;booking.status='paid';booking.paidAt=new Date().toISOString();booking.paymentId='payment-1';data={ booking,payment:{ id:'payment-1',status:'succeeded' },mode:'sandbox' }; }
    else if(path==='/api/bookings/booking-1') data={ booking,tickets:paid?[{ id:'ticket-1',bookingId:'booking-1',eventId:booking.eventId,userId:user.id,code:'fixture-qr-code',ticketNumber:'EV-UIFIXTURE-1',createdAt:new Date().toISOString(),qrCode:'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+cfo8AAAAASUVORK5CYII=' }]:[] };
    else if(path==='/api/bookings') data={ bookings:booking?[booking]:[] };
    else { status=404;data={ error:`Unhandled UI fixture: ${method} ${path}` }; }
    await route.fulfill({ status,contentType:'application/json',body:JSON.stringify(data) });
  });
}
