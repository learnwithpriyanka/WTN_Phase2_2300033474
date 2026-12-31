import { test,expect } from '@playwright/test';
import { fixtures } from './fixtures';

test('discovers, filters, and saves events without horizontal overflow',async({ page },info)=>{
  await fixtures(page);await page.goto('/discover');
  await expect(page.getByRole('heading',{ name:'Find your next thing.' })).toBeVisible();
  await expect(page.getByRole('link',{ name:'Tech Forward Summit',exact:true })).toBeVisible();
  await page.getByRole('button',{ name:'Technology',exact:true }).click();
  await expect(page.getByRole('link',{ name:'Designers, After Hours',exact:true })).toHaveCount(0);
  await page.getByRole('button',{ name:'Save Tech Forward Summit' }).click();
  if(info.project.name==='mobile') await page.getByRole('button',{ name:'Open navigation' }).click();
  await page.getByRole('link',{ name:/Saved events/ }).click();
  await expect(page.getByRole('heading',{ name:'For another day. Or this one.' })).toBeVisible();
  await expect(page.getByRole('link',{ name:'Tech Forward Summit',exact:true })).toBeVisible();
  expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth)).toBeTruthy();
});
test('guest can open the sign-in dialog and use an explicit demo account',async({ page })=>{
  await fixtures(page,'guest');await page.goto('/discover');await page.getByRole('button',{ name:'Get started' }).click();
  await expect(page.getByRole('dialog')).toBeVisible();await page.getByRole('button',{ name:'Attendee demo' }).click();
  await expect(page.getByRole('dialog')).toHaveCount(0);await expect(page.getByRole('status')).toContainText('Welcome back, Alex!');
});
test('completes UI sandbox checkout and displays a downloadable entry pass',async({ page })=>{
  await fixtures(page);await page.goto('/events/event-tech');
  await page.getByRole('button',{ name:'Make it a plan' }).click();
  await expect(page.getByRole('heading',{ name:'Let’s make it a plan.' })).toBeVisible();
  await page.getByRole('checkbox').check();await page.getByRole('button',{ name:/Simulate payment/ }).click();
  await expect(page.getByRole('heading',{ name:'You’re on the list!' })).toBeVisible();
  await expect(page.getByRole('img',{ name:'QR entry code for ticket EV-UIFIXTURE-1' })).toBeVisible();
  await expect(page.getByRole('link',{ name:'Save QR' })).toHaveAttribute('download','EV-UIFIXTURE-1.png');
  expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth)).toBeTruthy();
});
test('organizer can fill and submit the event creation form',async({ page })=>{
  await fixtures(page,'organizer');await page.goto('/organizer/events/new');
  await page.getByLabel('Event title',{ exact:true }).fill('Student Technical Conference');
  await page.getByLabel('A little introduction').fill('A full day of technical ideas, learning, and new connections.');
  await page.getByLabel('The whole story').fill('A welcoming technical conference with talks, hands-on sessions, and conversations for curious students.');
  await page.getByLabel('Starts at',{ exact:true }).fill('2030-12-10T10:00');
  await page.getByLabel('Ends at',{ exact:true }).fill('2030-12-10T18:00');
  await page.getByLabel('City',{ exact:true }).fill('Bengaluru');
  await page.getByLabel('Venue name').fill('Student Conference Centre');
  await page.getByLabel('Full address').fill('123 Community Road, Bengaluru');
  await page.getByRole('button',{ name:'Let’s make it happen' }).click();
  await expect(page).toHaveURL('/organizer');
  await expect(page.getByRole('link',{ name:'Student Technical Conference',exact:true })).toBeVisible();
  expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth)).toBeTruthy();
});
