import { chromium } from 'playwright';

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage();
await page.goto('http://127.0.0.1:8011/', { waitUntil: 'networkidle' });
await page.locator('.header-actions .el-button').first().click();
await page.locator('.login-dialog input').nth(0).fill('admin');
await page.locator('.login-dialog input').nth(1).fill('admin123');
await page.locator('.login-dialog .login-btn').click();
await page.waitForURL('**/dashboard');
await page.waitForTimeout(2000);
const menuInfo = await page.evaluate(() => Array.from(document.querySelectorAll('.el-menu-item, .el-sub-menu__title')).map((el, i) => ({
  i,
  text: (el.textContent || '').trim().replace(/\s+/g, ' '),
  dataIndex: el.getAttribute('data-index'),
  classes: el.className
})));
console.log(JSON.stringify(menuInfo, null, 2));
await browser.close();
