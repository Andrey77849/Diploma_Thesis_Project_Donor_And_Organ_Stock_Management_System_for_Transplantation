const { test } = require('@playwright/test');

const baseURL = 'http://localhost:8080';
const shotsDir = 'diploma_thesis/screenshots';

test('capture UI screenshots', async ({ page }) => {
  // Login page
  await page.goto(`${baseURL}/login`, { waitUntil: 'networkidle' });
  await page.screenshot({ path: `${shotsDir}/login.png`, fullPage: true });

  // Sign in
  await page.fill('#username', 'admin');
  await page.fill('#password', 'admin123');
  await page.click('button[type="submit"]');
  await page.waitForLoadState('networkidle');

  // Donors list
  await page.goto(`${baseURL}/donors`, { waitUntil: 'networkidle' });
  await page.screenshot({ path: `${shotsDir}/donors.png`, fullPage: true });

  // Organs list
  await page.goto(`${baseURL}/organs`, { waitUntil: 'networkidle' });
  await page.screenshot({ path: `${shotsDir}/organs.png`, fullPage: true });

  // Trigger matching if button exists
  const matchButton = page.getByRole('button', { name: /match/i }).first();
  if (await matchButton.count()) {
    await matchButton.click();
    await page.waitForLoadState('networkidle');
  }

  // Matching result (transplants)
  await page.goto(`${baseURL}/transplants`, { waitUntil: 'networkidle' });
  await page.screenshot({ path: `${shotsDir}/matching_result.png`, fullPage: true });
});
