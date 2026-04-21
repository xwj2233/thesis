import { chromium } from 'playwright';

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage();
page.on('console', msg => console.log('CONSOLE', msg.type(), msg.text()));
page.on('pageerror', err => console.log('PAGEERROR', err.message));
page.on('response', res => {
  const url = res.url();
  if (url.includes('/assets/') || url.endsWith('/home') || url.endsWith('/')) {
    console.log('RESPONSE', res.status(), url);
  }
});
await page.goto('http://127.0.0.1:8011/', { waitUntil: 'networkidle' });
await page.waitForTimeout(3000);
console.log('URL=' + page.url());
console.log('TITLE=' + await page.title());
console.log('BODY=' + (await page.locator('body').innerText()).slice(0, 500));
await browser.close();
