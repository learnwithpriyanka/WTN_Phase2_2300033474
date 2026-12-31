import { defineConfig } from '@playwright/test';

// No API fixtures or development substitute: this suite uses the running Java stack.
export default defineConfig({
  testDir: './tests/live',
  timeout: 120000,
  expect: { timeout: 15000 },
  workers: 1,
  retries: 0,
  reporter: 'list',
  outputDir: 'test-results/live',
  use: { baseURL: process.env.TEST_BASE_URL || 'http://localhost:4000', channel: process.env.PLAYWRIGHT_CHANNEL || undefined, viewport: { width:1440,height:1000 },actionTimeout:15000,trace:'retain-on-failure',screenshot:'only-on-failure' },
});
