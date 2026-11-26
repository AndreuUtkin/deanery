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
  await sleep(3000);

  const overlayGrids = await page.locator('vaadin-dialog-overlay vaadin-grid').count();
  console.log('grids in overlay:', overlayGrids);
  const overlayRows = await page.locator('vaadin-dialog-overlay vaadin-grid-row').count();
  console.log('rows in overlay grid:', overlayRows);
  const cellTexts = await page.locator('vaadin-dialog-overlay vaadin-grid-cell-content').allInnerTexts().catch(e => ['ERR ' + e.message]);
  console.log('overlay cell texts:', JSON.stringify(cellTexts.slice(0, 20)));
  const overlayText = await page.locator('vaadin-dialog-overlay').first().innerText().catch(e => 'ERR ' + e.message);
  console.log('overlay text:', JSON.stringify(overlayText.slice(0, 200)));
  await browser.close();
})().catch(e => console.error('FATAL', e.message));
