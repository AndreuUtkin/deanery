const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));
(async () => {
  const b = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const ctx = await b.newContext({ viewport: { width: 1600, height: 1000 }, locale: 'ru-RU' });
  const p = await ctx.newPage();
  p.on('console', m => { if (m.type() === 'error') console.log('CONSOLE ERR:', m.text().slice(0, 200)); });
  p.on('pageerror', e => console.log('PAGE ERR:', String(e).slice(0, 200)));
  await p.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(3000);
  await p.fill('input[name="username"]', 'admin');
  await p.fill('input[name="password"]', 'admin');
  await p.keyboard.press('Enter'); await sleep(4500);

  for (const r of ['assignments', 'students']) {
    await p.goto(`${BASE}/${r}`, { waitUntil: 'load' }); await sleep(3500);
    const body = await p.$eval('body', e => e.innerText).catch(() => '');
    console.log(`\n===== /${r} =====`);
    console.log(body.replace(/\n{2,}/g, '\n').slice(0, 700));
  }
  await b.close();
})().catch(e => console.error('FATAL', e.message));
