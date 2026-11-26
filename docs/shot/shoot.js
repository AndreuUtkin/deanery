const { chromium } = require('playwright-core');

const BASE = 'http://localhost:8080';
const OUT = '/home/user/deanery/docs/screenshots';
const STUDENT_ID = process.argv[2] || '';

const sleep = (ms) => new Promise(r => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await browser.newContext({
    viewport: { width: 1600, height: 1000 },
    acceptDownloads: true,
    locale: 'ru-RU',
  });
  const page = await ctx.newPage();
  page.setDefaultTimeout(30000);

  async function shot(name, fullPage = false) {
    try {
      await page.screenshot({ path: `${OUT}/${name}.png`, fullPage });
      console.log('  shot:', name);
    } catch (e) { console.log('  shot FAILED:', name, e.message); }
  }

  // ---- 1. страница входа ----
  await page.goto(BASE + '/login', { waitUntil: 'load' });
  await sleep(3500);
  await shot('01-login');

  // ---- логин ----
  try {
    await page.fill('#vaadinLoginUsername', 'admin');
    await page.fill('#vaadinLoginPassword', 'admin');
  } catch (e) {
    await page.fill('input[name="username"]', 'admin');
    await page.fill('input[name="password"]', 'admin');
  }
  await page.keyboard.press('Enter');
  await sleep(5000);
  await shot('02-main');

  // ---- списки (навигация по URL) ----
  const lists = [
    ['students', '03-students', true],
    ['grades', '05-grades', false],
    ['courseworks', '06-courseworks', false],
    ['exams', '07-exams', false],
    ['debts', '08-debts', false],
    ['groups', '11-groups', false],
    ['disciplines', '12-disciplines', false],
    ['users', '13-users', false],
  ];
  for (const [route, name, full] of lists) {
    await page.goto(`${BASE}/${route}`, { waitUntil: 'load' });
    await sleep(2800);
    await shot(name, full);
  }

  // ---- карточка студента ----
  if (STUDENT_ID) {
    await page.goto(`${BASE}/students/${STUDENT_ID}`, { waitUntil: 'load' });
    await sleep(2800);
    await shot('04-student-detail');
  }

  // ---- календарь ----
  await page.goto(`${BASE}/calendar`, { waitUntil: 'load' });
  await sleep(3000);
  await shot('09-calendar');

  // ---- ведомость (попытка заполнить фильтры) ----
  await page.goto(`${BASE}/vedomost`, { waitUntil: 'load' });
  await sleep(2500);
  try {
    // группу
    await page.locator('#groupField').locator('button').first().click();
    await sleep(1800);
    await page.locator('vaadin-grid-cell-content').first().click();
    await sleep(400);
    await page.getByText('Выбрать', { exact: false }).first().click();
    await sleep(1500);
    // дисциплину
    await page.locator('#disciplineField').locator('button').first().click();
    await sleep(1800);
    await page.locator('vaadin-grid-cell-content').first().click();
    await sleep(400);
    await page.getByText('Выбрать', { exact: false }).first().click();
    await sleep(1200);
    // семестр
    await page.locator('#semesterField').locator('input').first().fill('1');
    await sleep(300);
    // сформировать
    await page.getByText('Сформировать', { exact: false }).first().click();
    await sleep(1800);
  } catch (e) { console.log('  vedomost interaction:', e.message); }
  await shot('10-vedomost', true);

  // ---- PDF-отчёт из списка задолженностей ----
  await page.goto(`${BASE}/debts`, { waitUntil: 'load' });
  await sleep(2500);
  try {
    const [download] = await Promise.all([
      page.waitForEvent('download', { timeout: 30000 }),
      page.getByText('Отчёт PDF', { exact: false }).first().click(),
    ]);
    const p = `${OUT}/debt-report.pdf`;
    await download.saveAs(p);
    console.log('  PDF saved:', p);
  } catch (e) { console.log('  PDF download failed:', e.message); }

  await browser.close();
  console.log('DONE');
})().catch(e => { console.error('FATAL', e); process.exit(1); });
