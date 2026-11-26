const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const OUT = '/home/user/deanery/docs/screenshots';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await browser.newContext({ viewport: { width: 1600, height: 1000 }, acceptDownloads: true, locale: 'ru-RU' });
  const page = await ctx.newPage();
  page.setDefaultTimeout(30000);

  const fs = require('fs');
  ctx.on('response', async (resp) => {
    try {
      const ct = resp.headers()['content-type'] || '';
      if (ct.includes('application/pdf')) {
        const body = await resp.body();
        fs.writeFileSync(`${OUT}/debt-report.pdf`, body);
        console.log('  PDF captured via response:', body.length, 'bytes');
      }
    } catch (e) {}
  });

  const shot = async (n, full = false) => { try { await page.screenshot({ path: `${OUT}/${n}.png`, fullPage: full }); console.log('  shot', n); } catch (e) { console.log('  FAIL', n, e.message); } };

  // login
  await page.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await page.fill('input[name="username"]', 'admin');
  await page.fill('input[name="password"]', 'admin');
  await page.keyboard.press('Enter'); await sleep(4500);

  // calendar
  await page.goto(BASE + '/calendar', { waitUntil: 'load' }); await sleep(3000);
  await shot('09-calendar');

  // vedomost
  await page.goto(BASE + '/vedomost', { waitUntil: 'load' }); await sleep(2500);
  async function picker(id, rowText) {
    await page.click(`#${id} #entityLookup`);
    await sleep(2500);
    await page.locator(`vaadin-dialog-overlay vaadin-grid-cell-content:has-text("${rowText}")`).first().click();
    await sleep(600);
    await page.locator('vaadin-button#selectBtn').first().click();
    await sleep(1600);
    await page.locator('vaadin-dialog-overlay[opened]').waitFor({ state: 'hidden', timeout: 8000 }).catch(() => {});
    await sleep(500);
  }
  try { await picker('groupField', 'ПИ-21-1'); } catch (e) { console.log('  group pick failed', e.message); }
  try { await picker('disciplineField', 'Базы данных'); } catch (e) { console.log('  disc pick failed', e.message); }
  try { await page.locator('#semesterField input').fill('1'); } catch (e) {}
  await sleep(400);
  try { await page.getByRole('button', { name: /Сформировать/i }).first().click(); } catch (e) { await page.locator('vaadin-button:has-text("Сформировать")').click(); }
  await sleep(2000);
  await shot('10-vedomost', true);

  // debts PDF
  await page.goto(BASE + '/debts', { waitUntil: 'load' }); await sleep(2500);
  try {
    const btn = page.locator('vaadin-button:has-text("Отчёт PDF")').first();
    const [download] = await Promise.all([
      page.waitForEvent('download', { timeout: 20000 }),
      btn.click(),
    ]);
    await download.saveAs(`${OUT}/debt-report.pdf`);
    console.log('  PDF saved');
  } catch (e) {
    console.log('  download event failed:', e.message, '-> try popup');
    try {
      const [popup] = await Promise.all([
        page.waitForEvent('popup', { timeout: 15000 }),
        page.locator('vaadin-button:has-text("Отчёт PDF")').first().click(),
      ]);
      await popup.waitForLoadState('load');
      await sleep(3000);
      await popup.screenshot({ path: `${OUT}/debt-report-popup.png` });
      console.log('  PDF popup captured');
    } catch (e2) { console.log('  popup failed:', e2.message); }
  }

  await browser.close();
  console.log('DONE');
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
