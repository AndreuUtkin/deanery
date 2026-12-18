const { chromium } = require('playwright-core');
const BASE = 'http://localhost:8080';
const sleep = (ms) => new Promise(r => setTimeout(r, ms));

async function login(browser, u, pw) {
  const ctx = await browser.newContext({ viewport: { width: 1400, height: 900 }, locale: 'ru-RU' });
  const p = await ctx.newPage(); p.setDefaultTimeout(25000);
  await p.goto(BASE + '/login', { waitUntil: 'load' }); await sleep(2500);
  await p.fill('input[name="username"]', u);
  await p.fill('input[name="password"]', pw);
  await p.keyboard.press('Enter'); await sleep(5000);
  return { ctx, p };
}

(async () => {
  const b = await chromium.launch({ channel: 'chrome', headless: true, args: ['--no-sandbox'] });

  // teacher
  let { ctx, p } = await login(b, 'teacher', 'teacher');
  for (const r of ['disciplines', 'grades', 'exams', 'students']) {
    await p.goto(`${BASE}/${r}`, { waitUntil: 'load' }); await sleep(2800);
    const t = await p.$eval('body', e => e.innerText).catch(() => '');
    const rows = (t.match(/\d+ (rows|строк)/) || ['?'])[0];
    console.log(`TEACHER /${r}: ${rows}`);
    if (r === 'disciplines') console.log('   disciplines text:', t.replace(/\s+/g,' ').match(/(Программирование|Базы данных|Физика|Математический анализ|Академические отпуска)/g));
  }
  await ctx.close();

  // student
  ({ ctx, p } = await login(b, 'student', 'student'));
  for (const r of ['students', 'grades', 'disciplines', 'exams']) {
    await p.goto(`${BASE}/${r}`, { waitUntil: 'load' }); await sleep(2800);
    const t = await p.$eval('body', e => e.innerText).catch(() => '');
    const rows = (t.match(/\d+ (rows|строк)/) || ['?'])[0];
    console.log(`STUDENT /${r}: ${rows}`);
    if (r === 'students') console.log('   students text:', t.replace(/\s+/g,' ').match(/(Иванов|Петров|Сидорова|Кузнецов|Смирнова|Волков)/g));
  }
  await ctx.close();

  await b.close();
})().catch(e => { console.error('FATAL', e.message); process.exit(1); });
