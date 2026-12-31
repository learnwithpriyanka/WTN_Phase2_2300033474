import { randomUUID } from 'node:crypto';
import { test,expect,type Page } from '@playwright/test';

const walkthrough = process.env.CAPTURE_WALKTHROUGH === '1';
async function capture(page: Page, name: string, fullPage = true) {
  if (!walkthrough) return;
  await page.locator('.toast').waitFor({ state: 'hidden' });
  await page.evaluate(() => window.scrollTo({ top: 0, behavior: 'instant' }));
  await page.waitForFunction(() => [...document.images].every(img => img.loading === 'lazy' || img.complete));
  await page.screenshot({ path: `test-results/live/${name}.png`, fullPage, animations: 'disabled' });
}

async function register(page:Page,name:string,email:string,organizer=false) {
  await page.goto('/discover');
  if (organizer && walkthrough) {
    await page.locator('.category-tab').first().waitFor();
    await capture(page, 'discovery', false);
    const size = page.viewportSize()!;
    await page.setViewportSize({ width: 390, height: 844 });
    await capture(page, 'mobile', false);
    await page.setViewportSize(size);
  }
  await page.getByRole('button',{ name:'Get started' }).click();
  const dialog=page.getByRole('dialog');
  await dialog.getByRole('button',{ name:'Join Evently' }).click();
  if (organizer) await capture(page, 'registration', false);
  await dialog.getByLabel('Full name',{ exact:true }).fill(name);
  await dialog.getByLabel('Email address',{ exact:true }).fill(email);
  await dialog.getByLabel('Password',{ exact:true }).fill('BrowserDemo123!');
  if(organizer) {
    await dialog.getByText('Organize events',{ exact:true }).click();
    await expect(dialog.getByRole('radio',{ name:'Organize events' })).toBeChecked();
  }
  await dialog.getByRole('button',{ name:'Create account' }).click();
  await expect(dialog).toHaveCount(0);
}

test('real case study: publish, student registration, payment, QR entry, check-in and reports',async({ browser,baseURL })=>{
  const organizerContext=await browser.newContext({ baseURL });
  const studentContext=await browser.newContext({ baseURL });
  try {
    const organizer=await organizerContext.newPage(),student=await studentContext.newPage();
    const health=await organizer.request.get('/api/health');expect(health.ok(),'Start the complete Compose stack before running live browser tests.').toBeTruthy();
    const suffix=randomUUID().slice(0,8),title=`Browser Technical Conference ${suffix}`;
    await register(organizer,'Browser Organizer',`browser-organizer-${suffix}@example.com`,true);
    await organizer.goto('/organizer/events/new');
    await organizer.getByLabel('Event title',{ exact:true }).fill(title);
    await organizer.getByLabel('A little introduction').fill('A full day of technical ideas, learning, and new connections.');
    await organizer.getByLabel('The whole story').fill('A welcoming technical conference with talks, hands-on sessions, and conversations for curious students. This is an automated demonstration event.');
    const start=new Date(Date.now()+30*86400000);start.setHours(10,0,0,0);
    const end=new Date(start.getTime()+4*3600000);
    const local=(date:Date)=>new Date(date.getTime()-date.getTimezoneOffset()*60000).toISOString().slice(0,16);
    await organizer.getByLabel('Starts at',{ exact:true }).fill(local(start));
    await organizer.getByLabel('Ends at',{ exact:true }).fill(local(end));
    await organizer.getByLabel('City',{ exact:true }).fill('Bengaluru');
    await organizer.getByLabel('Venue name').fill('Student Conference Centre');
    await organizer.getByLabel('Full address').fill('123 Community Road, Bengaluru');
    await organizer.getByLabel('Ticket price (₹)').fill('1000');
    await organizer.getByLabel('Total capacity').fill('20');
    await capture(organizer, 'event-editor');
    await organizer.getByRole('button',{ name:'Let’s make it happen' }).click();
    await expect(organizer).toHaveURL('/organizer');
    await expect(organizer.getByRole('link',{ name:title,exact:true })).toBeVisible();
    const discovery=await organizer.request.get(`/api/events?q=${suffix}`);
    const event=(await discovery.json()).events.find((event:any)=>event.title===title);expect(event).toBeTruthy();

    await register(student,'Browser Student',`browser-student-${suffix}@example.com`);
    await student.getByRole('textbox',{ name:'Search events',exact:true }).fill(suffix);
    await student.getByRole('button',{ name:'Find my thing' }).click();
    await student.getByRole('link',{ name:title,exact:true }).click();
    await student.getByRole('button',{ name:'Add one ticket' }).click();
    await capture(student, 'event-details', false);
    await student.getByRole('button',{ name:'Make it a plan' }).click();
    await expect(student.getByRole('heading',{ name:'Let’s make it a plan.' })).toBeVisible();
    await student.getByRole('checkbox').check();
    await capture(student, 'checkout');
    await student.getByRole('button',{ name:/Simulate payment/ }).click();
    await expect(student.getByRole('heading',{ name:'You’re on the list!' })).toBeVisible();
    const codes=student.getByRole('img',{ name:/QR entry code for ticket/ });
    await expect(codes).toHaveCount(2);
    expect(await codes.first().evaluate((image:HTMLImageElement)=>image.complete && image.naturalWidth===320)).toBeTruthy();
    const ticket=(await student.locator('.ticket-number').first().innerText()).trim();
    expect(ticket).toMatch(/^EV-/);
    const download=student.waitForEvent('download');
    await student.getByRole('link',{ name:'Save QR' }).first().click();
    expect((await download).suggestedFilename()).toBe(`${ticket}.png`);
    await expect.poll(async()=>{
      const response=await student.request.get('/api/notifications');
      return (await response.json()).notifications.some((notification:any)=>notification.type==='booking' && notification.message.includes(title));
    },{ timeout:30000,message:'Booking notification must be delivered by real Kafka.' }).toBeTruthy();

    await organizer.goto(`/organizer/check-in?eventId=${event.id}`);
    await organizer.getByLabel('Ticket number or QR content').fill(ticket);
    await organizer.getByRole('button',{ name:'Check in',exact:true }).click();
    await expect(organizer.locator('.checkin-result')).toContainText('Welcome, Browser Student!');
    if (walkthrough) {
      // Only publish the demo pass that has already been admitted.
      await student.locator('.ticket-pass').first().screenshot({ path:'test-results/live/admitted-pass.png', animations:'disabled' });
      await expect(organizer.locator('.checkin-person')).toHaveCount(1);
      await capture(organizer, 'check-in');
    }
    await organizer.getByLabel('Ticket number or QR content').fill(ticket);
    await organizer.getByRole('button',{ name:'Check in',exact:true }).click();
    await expect(organizer.locator('.checkin-result')).toContainText('already been checked in');
    await capture(organizer, 'duplicate');
    await organizer.goto(`/organizer/reports?eventId=${event.id}`);
    await expect(organizer.locator('tbody tr')).toHaveCount(2);
    await expect(organizer.locator('.attendance-donut strong')).toHaveText('50%');
    await expect(organizer.getByRole('cell',{ name:'Checked in',exact:true })).toHaveCount(1);
    const csvDownload=organizer.waitForEvent('download');
    await organizer.getByRole('link',{ name:'Export bookings' }).click();
    expect((await csvDownload).suggestedFilename()).toBe('evently-bookings.csv');
    const unusedNumber = organizer.locator('tbody tr').filter({ hasText:'Not yet arrived' }).locator('.mono-text');
    await organizer.screenshot({ path:'test-results/live/verified-report.png',fullPage:true,animations:'disabled',mask:[unusedNumber],maskColor:'#e4e1ed' });
  } finally { await organizerContext.close();await studentContext.close(); }
});
