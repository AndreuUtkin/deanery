const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await browser.newContext({ viewport: { width: 1600, height: 1000 }, locale: 'ru-RU' });
  const page = await ctx.newPage();
  page.setDefaultTimeout(20000);
  await page.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await page.fill('input[name="username"]', 'admin');
  await page.fill('input[name="password"]', 'admin');
  await page.keyboard.press('Enter'); await sleep(4000);
  await page.goto(BASE + '/vedomost', { waitUntil: 'load' }); await sleep(2500);

  await page.click('#groupField #entityLookup');
  await sleep(2500);

  const btns = await page.$$eval('vaadin-button', els => els.map(e => ({ t: e.textContent.trim(), id: e.id })).filter(b => b.t));
  console.log('BUTTONS:', JSON.stringify(btns));
  const rows = await page.locator('vaadin-grid-row').count();
  console.log('grid rows:', rows);
  console.log('selectBtn count:', await page.locator('vaadin-button#selectBtn').count());
  const cells = await page.locator('vaadin-grid-cell-content').allInnerTexts();
  console.log('cells sample:', JSON.stringify(cells.slice(0, 12)));
  await browser.close();
})().catch(e => { console.error('FATAL', e.message); });
