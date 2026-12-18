const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));
const accounts = [['admin','admin'], ['dean','dean'], ['teacher','teacher'], ['student','student']];
(async () => {
  const b = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  for (const [u, pw] of accounts) {
    const ctx = await b.newContext({ viewport: { width: 1400, height: 900 }, locale: 'ru-RU' });
    const p = await ctx.newPage(); p.setDefaultTimeout(20000);
    await p.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(2500);
    await p.fill('input[name="username"]', u);
    await p.fill('input[name="password"]', pw);
    await p.keyboard.press('Enter'); await sleep(5000);
    const body = await p.$eval('body', e => e.innerText).catch(() => '');
    const ok = body.includes('Деканат');
    const menu = /Ведомость/.test(body) ? 'yes' : 'no';
    const sysMenu = /Пользователи/.test(body) ? 'yes' : 'no';
    const err = /Access denied|Доступ запрещен|отказано/i.test(body) ? 'ACCESS-DENIED' : 'ok';
    console.log(`${u}: login=${ok ? 'OK' : 'FAIL'} menu=${menu} systemMenu=${sysMenu} ${err}`);
    await ctx.close();
  }
  await b.close();
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
