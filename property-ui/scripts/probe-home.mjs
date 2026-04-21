import { chromium } from 'playwright';

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage();
await page.goto('http://127.0.0.1:8011/home', { waitUntil: 'domcontentloaded' });
await page.waitForTimeout(3000);
console.log('URL=' + page.url());
console.log('TITLE=' + await page.title());
console.log((await page.content()).slice(0, 2000));
await browser.close();
