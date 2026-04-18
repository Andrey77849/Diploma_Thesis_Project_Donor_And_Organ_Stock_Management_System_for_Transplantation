const { chromium } = require('playwright');

const baseURL = 'http://localhost:8080';
const shotsDir = 'diploma_thesis/screenshots';

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage();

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

  await browser.close();
})().catch(async (err) => {
  // Ensure the process fails clearly for troubleshooting
  // eslint-disable-next-line no-console
  console.error(err);
  process.exit(1);
});
