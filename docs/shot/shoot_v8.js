const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const OUT = '/home/user/deanery/docs/screenshots';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));
(async () => {
  const b = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await b.newContext({ viewport: { width: 1600, height: 1000 }, acceptDownloads: true, locale: 'ru-RU' });
  const p = await ctx.newPage(); p.setDefaultTimeout(30000);
  const shot = async (n, full=false) => { try { await p.screenshot({ path: `${OUT}/${n}.png`, fullPage: full }); console.log('shot', n);} catch(e){console.log('fail',n,e.message);} };

  await p.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await shot('01-login');
  await p.fill('input[name="username"]', 'admin');
  await p.fill('input[name="password"]', 'admin');
  await p.keyboard.press('Enter'); await sleep(5000);
  await shot('02-main');

  for (const [r, n, full] of [['students','03-students',true],['grades','05-grades',false],
      ['exams','07-exams',false],['debts','08-debts',false],['groups','11-groups',false],
      ['courseprojects','14-courseprojects',false],['assignments','15-assignments',false],
      ['leaves','16-leaves',false]]) {
    await p.goto(`${BASE}/${r}`, { waitUntil: 'load' }); await sleep(2800); await shot(n, full);
  }

  await p.goto(BASE + '/calendar', { waitUntil: 'load' }); await sleep(3000); await shot('09-calendar');

  // ведомость: выбрать группу и семестр
  await p.goto(BASE + '/vedomost', { waitUntil: 'load' }); await sleep(2500);
  try {
    await p.click('#groupField #entityLookup'); await sleep(2200);
    await p.locator('vaadin-dialog-overlay vaadin-grid-cell-content:has-text("ПИ-21-1")').first().click(); await sleep(500);
    await p.locator('vaadin-button#selectBtn').first().click(); await sleep(1500);
    await p.locator('vaadin-dialog-overlay[opened]').waitFor({ state: 'hidden', timeout: 8000 }).catch(()=>{});
    await p.locator('#semesterField input').fill('1'); await sleep(300);
    await p.getByText('Сформировать', { exact: false }).first().click(); await sleep(2000);
  } catch (e) { console.log('vedomost:', e.message); }
  await shot('10-vedomost', true);

  await b.close(); console.log('DONE');
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
