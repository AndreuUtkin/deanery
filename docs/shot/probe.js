const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

(async () => {
  const browser = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await browser.newContext({ viewport: { width: 1600, height: 1000 } });
  const page = await ctx.newPage();
  page.setDefaultTimeout(20000);

  await page.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await page.fill('#vaadinLoginUsername', 'admin').catch(()=>{});
  await page.fill('#vaadinLoginPassword', 'admin').catch(()=>{});
  await page.keyboard.press('Enter'); await sleep(4000);

  await page.goto(BASE + '/vedomost', { waitUntil: 'load' }); await sleep(2500);
  const ids = await page.$$eval('[id]', els => els.map(e => e.tagName.toLowerCase() + '#' + e.id).filter(s => /group|disciplin|semester|Field|picker/i.test(s)));
  console.log('IDS:', JSON.stringify(ids, null, 0));
  const tags = await page.$$eval('*', els => [...new Set(els.map(e => e.tagName.toLowerCase()))].filter(t => /picker|combobox|button|textfield|input/.test(t)));
  console.log('TAGS:', JSON.stringify(tags));
  const bodyLen = await page.$eval('body', e => e.innerText.length).catch(()=>0);
  console.log('body text length', bodyLen);
  const btns = await page.$$eval('vaadin-button', els => els.map(e => e.textContent.trim()));
  console.log('BUTTONS:', JSON.stringify(btns));
  await browser.close();
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
