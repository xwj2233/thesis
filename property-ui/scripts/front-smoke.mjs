import fs from 'node:fs/promises';
import path from 'node:path';
import { chromium } from 'playwright';

const rootDir = process.cwd();
const args = new Set(process.argv.slice(2));
const headed = args.has('--headed');
const baseUrlArg = process.argv.find((arg) => arg.startsWith('--base-url='));
const baseUrl = (baseUrlArg ? baseUrlArg.split('=')[1] : 'http://127.0.0.1:8011').replace(/\/$/, '');
const reportPath = path.join(rootDir, 'ui-page-test-report.md');
const artifactDir = path.join(rootDir, 'ui-smoke-artifacts');

const results = [];

const roles = [
  {
    name: '管理员',
    username: 'admin',
    password: 'admin123',
    menus: [
      { group: '用户管理', item: '用户列表', path: '/user', actions: ['搜索', '重置', '新增用户'] },
      { group: '房屋管理', item: '楼栋管理', path: '/building', actions: ['搜索', '重置', '新增楼栋'] },
      { group: '房屋管理', item: '房屋管理', path: '/house', actions: ['搜索', '重置', '新增房屋'] },
      { item: '公告管理', path: '/notice', actions: ['搜索', '重置', '新增公告'] },
      { item: '报修管理', path: '/repair', actions: ['搜索', '重置'] },
      { item: '车位管理', path: '/parking', actions: ['搜索', '重置', '新增车位'] },
      { item: '访客登记', path: '/visitor', actions: ['搜索', '重置', '访客登记'] },
      { item: '费用管理', path: '/fee', actions: ['搜索', '重置', '生成账单'] },
      { item: '投诉建议', path: '/complaint', actions: ['搜索', '重置'] },
      { item: '数据统计', path: '/statistics', actions: [] }
    ]
  },
  {
    name: '物业人员',
    username: 'staff1',
    password: '123456',
    menus: [
      { group: '房屋管理', item: '楼栋管理', path: '/building', actions: ['搜索', '重置', '新增楼栋'] },
      { group: '房屋管理', item: '房屋管理', path: '/house', actions: ['搜索', '重置', '新增房屋'] },
      { item: '公告管理', path: '/notice', actions: ['搜索', '重置', '新增公告'] },
      { item: '报修管理', path: '/repair', actions: ['搜索', '重置'] },
      { item: '车位管理', path: '/parking', actions: ['搜索', '重置', '新增车位'] },
      { item: '访客登记', path: '/visitor', actions: ['搜索', '重置', '访客登记'] },
      { item: '费用管理', path: '/fee', actions: ['搜索', '重置', '生成账单'] },
      { item: '投诉建议', path: '/complaint', actions: ['搜索', '重置'] },
      { item: '数据统计', path: '/statistics', actions: [] }
    ]
  },
  {
    name: '业主',
    username: '1-101',
    password: '123456',
    menus: [
      { item: '公告管理', path: '/notice', actions: ['搜索', '重置'] },
      { item: '报修管理', path: '/repair', actions: ['搜索', '重置', '我要报修'] },
      { item: '访客登记', path: '/visitor', actions: ['搜索', '重置', '访客预约'] },
      { item: '费用管理', path: '/fee', actions: ['搜索', '重置'] },
      { item: '投诉建议', path: '/complaint', actions: ['搜索', '重置', '我要投诉'] }
    ]
  }
];

function addResult(role, step, status, detail) {
  results.push({ role, step, status, detail });
}

async function ensureDir(dir) {
  await fs.mkdir(dir, { recursive: true });
}

async function takeFailureShot(page, role, step) {
  await ensureDir(artifactDir);
  const safeName = `${role}-${step}`.replace(/[^\w\u4e00-\u9fa5-]+/g, '-');
  const file = path.join(artifactDir, `${safeName}.png`);
  await page.screenshot({ path: file, fullPage: true });
  return file;
}

async function runStep(page, role, step, action) {
  try {
    const detail = await action();
    addResult(role, step, 'PASS', detail || 'ok');
  } catch (error) {
    const shot = await takeFailureShot(page, role, step);
    addResult(role, step, 'FAIL', `${error.message} | screenshot=${path.basename(shot)}`);
  }
}

async function openHome(page) {
  await page.goto(`${baseUrl}/`, { waitUntil: 'networkidle' });
  await page.waitForLoadState('domcontentloaded');
  await page.waitForTimeout(800);
}

async function login(page, role) {
  await openHome(page);
  await page.locator('.header-actions .el-button').first().click();
  const dialog = page.locator('.login-dialog');
  await dialog.locator('input').nth(0).fill(role.username);
  await dialog.locator('input').nth(1).fill(role.password);
  await dialog.locator('.login-btn').click();
  await page.waitForURL('**/dashboard');
  await page.locator('.sidebar').waitFor({ state: 'visible' });
  return 'dashboard loaded';
}

async function findSubMenu(page, text) {
  return page.locator('.el-sub-menu').filter({
    has: page.locator('.el-sub-menu__title').filter({ hasText: text })
  }).first();
}

async function openSubMenu(page, text, childText) {
  const subMenu = await findSubMenu(page, text);
  const child = subMenu.locator('.el-menu-item').filter({ hasText: childText }).first();
  if (await child.isVisible().catch(() => false)) {
    return subMenu;
  }

  const title = subMenu.locator('.el-sub-menu__title').first();
  await title.waitFor({ state: 'visible' });
  await title.click();
  await child.waitFor({ state: 'visible' });
  return subMenu;
}

async function clickMenu(page, itemText, subMenu = null) {
  const menuItem = subMenu
    ? subMenu.locator('.el-menu-item').filter({ hasText: itemText }).first()
    : page.locator('.el-menu-item').filter({ hasText: itemText }).first();
  await menuItem.waitFor({ state: 'visible' });
  await menuItem.click();
}

async function navigateMenu(page, menu) {
  let subMenu = null;
  if (menu.group) {
    subMenu = await openSubMenu(page, menu.group, menu.item);
  }
  await clickMenu(page, menu.item, subMenu);
  await page.waitForURL(`**${menu.path}`);
  await page.waitForTimeout(800);
  return page.url();
}

async function clickIfPresent(page, text) {
  const button = page.locator('button').filter({ hasText: text }).first();
  if (await button.count()) {
    await button.click();
    await page.waitForTimeout(500);
    return true;
  }
  return false;
}

async function closeDialogIfPresent(page) {
  const cancelButton = page.locator('.el-dialog button').filter({ hasText: /取消|关闭/ }).first();
  if (await cancelButton.count()) {
    await cancelButton.click();
    await page.waitForTimeout(500);
  } else {
    const closeIcon = page.locator('.el-dialog__headerbtn').first();
    if (await closeIcon.count()) {
      await closeIcon.click();
      await page.waitForTimeout(500);
    }
  }
}

async function exercisePage(page, menu) {
  for (const actionText of menu.actions) {
    const clicked = await clickIfPresent(page, actionText);
    if (!clicked) {
      continue;
    }
    if (/新增|生成|预约|登记|报修|投诉/.test(actionText)) {
      await closeDialogIfPresent(page);
    }
  }
  return 'page interactions completed';
}

async function logout(page) {
  const trigger = page.locator('.user-info').first();
  await trigger.waitFor({ state: 'visible' });
  await trigger.click();
  const logoutItem = page.locator('.el-dropdown-menu__item').filter({ hasText: '退出登录' }).first();
  await logoutItem.waitFor({ state: 'visible' });
  await logoutItem.click();
  const confirm = page.locator('.el-message-box button').filter({ hasText: '确定' }).last();
  await confirm.click();
  await page.waitForURL('**/home');
  await page.waitForTimeout(800);
  return 'logged out';
}

async function main() {
  await ensureDir(artifactDir);
  const browser = await chromium.launch({ headless: !headed });
  const page = await browser.newPage({ viewport: { width: 1440, height: 960 } });

  for (const role of roles) {
    await runStep(page, role.name, '登录', async () => login(page, role));
    for (const menu of role.menus) {
      await runStep(page, role.name, `菜单-${menu.path}`, async () => navigateMenu(page, menu));
      await runStep(page, role.name, `页面操作-${menu.path}`, async () => exercisePage(page, menu));
    }
    await runStep(page, role.name, '退出登录', async () => logout(page));
  }

  await browser.close();

  const passCount = results.filter((item) => item.status === 'PASS').length;
  const failCount = results.filter((item) => item.status === 'FAIL').length;
  const lines = [
    '# Frontend Smoke Test Report',
    '',
    `- Test time: ${new Date().toLocaleString('zh-CN', { hour12: false })}`,
    `- Base URL: ${baseUrl}`,
    `- Pass count: ${passCount}`,
    `- Fail count: ${failCount}`,
    '',
    '| Role | Step | Result | Detail |',
    '| --- | --- | --- | --- |'
  ];

  for (const item of results) {
    lines.push(`| ${item.role} | ${item.step} | ${item.status} | ${String(item.detail).replace(/\|/g, '/')} |`);
  }

  await fs.writeFile(reportPath, `${lines.join('\n')}\n`, 'utf8');
  console.log(`REPORT:${reportPath}`);
  console.log(`PASS:${passCount}`);
  console.log(`FAIL:${failCount}`);
  if (failCount > 0) {
    process.exitCode = 1;
  }
}

await main();
