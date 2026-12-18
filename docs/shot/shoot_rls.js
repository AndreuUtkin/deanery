const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const OUT = '/home/user/deanery/docs/screenshots';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

async function login(browser, u, pw) {
  const ctx = await browser.newContext({ viewport: { width: 1600, height: 1000 }, locale: 'ru-RU' });
  const p = await ctx.newPage(); p.setDefaultTimeout(25000);
  await p.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(2500);
  await p.fill('input[name="username"]', u);
  await p.fill('input[name="password"]', pw);
  await p.keyboard.press('Enter'); await sleep(5000);
  return { ctx, p };
}

(async () => {
  const b = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });
  const shot = async (p, n) => { await p.screenshot({ path: `${OUT}/${n}.png`, fullPage: true }); console.log('shot', n); };

  let { ctx, p } = await login(b, 'teacher', 'teacher');
  await p.goto(BASE + '/disciplines', { waitUntil: 'load' }); await sleep(2800); await shot(p, 'rls-teacher-disciplines');
  await p.goto(BASE + '/grades', { waitUntil: 'load' }); await sleep(2800); await shot(p, 'rls-teacher-grades');
  await ctx.close();

  ({ ctx, p } = await login(b, 'student', 'student'));
  await p.goto(BASE + '/grades', { waitUntil: 'load' }); await sleep(2800); await shot(p, 'rls-student-grades');
  await p.goto(BASE + '/students', { waitUntil: 'load' }); await sleep(2800); await shot(p, 'rls-student-students');
  await ctx.close();

  await b.close(); console.log('DONE');
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
