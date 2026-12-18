const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const OUT = '/home/user/deanery/docs/screenshots';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await browser.newContext({ viewport: { width: 1600, height: 1000 }, acceptDownloads: true, locale: 'ru-RU' });
  const page = await ctx.newPage();
  page.setDefaultTimeout(25000);

  await page.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await page.fill('input[name="username"]', 'admin');
  await page.fill('input[name="password"]', 'admin');
  await page.keyboard.press('Enter'); await sleep(4500);

  const routes = ['students','groups','disciplines','curricula','grades','courseprojects',
                  'assignments','debts','exams','leaves','vedomost','calendar','users'];
  for (const r of routes) {
    await page.goto(`${BASE}/${r}`, { waitUntil: 'load' });
    await sleep(2500);
    const err = await page.locator('vaadin-dialog-overlay[opened]').count();
    const body = await page.$eval('body', e => e.innerText).catch(() => '');
    const hasErrorDialog = /Undefined exception|Внутренняя ошибка|Internal error|Details >>/.test(body);
    console.log(`${r}: errorDialog=${err} errText=${hasErrorDialog} textLen=${body.length}`);
    if (hasErrorDialog) {
      const snippet = body.replace(/\s+/g, ' ').slice(0, 300);
      console.log('   >>', snippet);
    }
  }

  // students: показать средний балл
  await page.goto(`${BASE}/students`, { waitUntil: 'load' }); await sleep(3500);
  await page.screenshot({ path: `${OUT}/v8-students.png`, fullPage: true });
  // debts PDF
  await page.goto(`${BASE}/debts`, { waitUntil: 'load' }); await sleep(2500);
  const fs = require('fs');
  ctx.on('response', async (r) => {
    try { if ((r.headers()['content-type']||'').includes('application/pdf')) {
      fs.writeFileSync(`${OUT}/v8-debts-report.pdf`, await r.body()); } } catch (e) {}
  });
  try {
    const [dl] = await Promise.all([
      page.waitForEvent('download', { timeout: 15000 }),
      page.locator('vaadin-button:has-text("Отчёт PDF")').first().click(),
    ]);
    await dl.saveAs(`${OUT}/v8-debts-report.pdf`); console.log('PDF via download');
  } catch (e) {
    const [popup] = await Promise.all([
      page.waitForEvent('popup', { timeout: 10000 }),
      page.locator('vaadin-button:has-text("Отчёт PDF")').first().click(),
    ]).catch(() => [null]);
    await sleep(2500);
    console.log('PDF via popup/response');
  }
  await browser.close();
  console.log('DONE');
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
