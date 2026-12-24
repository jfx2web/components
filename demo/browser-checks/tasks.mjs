// node tasks.mjs <port> <fileUrl>: drives the jfx2web task list and checks rows, ticks, styles and the count after each step.
const [port, url] = process.argv.slice(2);
const sleep = ms => new Promise(r => setTimeout(r, ms));
const tab = await (await fetch(`http://127.0.0.1:${port}/json/new?${url}`, { method: "PUT" })).json();
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise(r => ws.onopen = r);
let id = 0; const waiting = new Map(); const errors = [];
ws.onmessage = e => {
  const m = JSON.parse(e.data);
  if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
  if (m.method === "Runtime.exceptionThrown" || (m.method === "Runtime.consoleAPICalled" && m.params.type === "error")) errors.push(JSON.stringify(m.params).slice(0, 400));
};
const send = (method, params = {}) => new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const ev = async expr => (await send("Runtime.evaluate", { expression: expr, returnByValue: true })).result?.result?.value;
await send("Runtime.enable");
await sleep(1500);
await ev("typeof gc === 'function' && (gc(), gc(), true)");
const state = () => ev(`(() => JSON.stringify({
  rows: [...document.querySelectorAll('#app ul.list-view > li')].map(li =>
    (li.querySelector('input[type=checkbox]').checked ? '[x] ' : '[ ] ') + li.querySelector('.title').textContent + (li.classList.contains('done') ? ' (done)' : '')),
  count: document.querySelector('#app .count').textContent,
  input: document.querySelector('#app input.text-field').value
}))()`);
const type = text => ev(`(() => { const i = document.querySelector('#app input.text-field'); i.value = ${JSON.stringify(text)}; i.dispatchEvent(new Event('input', {bubbles: true})); })()`);
const enter = () => ev(`document.querySelector('#app input.text-field').dispatchEvent(new KeyboardEvent('keydown', {key: 'Enter', bubbles: true}))`);
const row = t => `[...document.querySelectorAll('#app ul.list-view > li')].find(li => li.querySelector('.title').textContent === ${JSON.stringify(t)})`;
const tick = t => ev(`${row(t)}.querySelector('input[type=checkbox]').click()`);
const remove = t => ev(`${row(t)}.querySelector('button.remove').click()`);
const filter = v => ev(`(() => { const s = document.querySelector('#app select.choice-box'); s.value = String(['All','Open','Done'].indexOf(${JSON.stringify(v)})); s.dispatchEvent(new Event('change', {bubbles: true})); })()`);
let fails = 0;
const check = async (what, want) => {
  await sleep(60);
  await ev("gc(), gc(), true");
  const s = await state(); const ok = s === JSON.stringify(want); if (!ok) fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got  " + s + "\n      want " + JSON.stringify(want)));
};
await check("start", { rows: ["[x] Write the hello world (done)", "[ ] Show it in the browser", "[ ] Build the task list"], count: "2 open", input: "" });
await type("Buy milk"); await enter();
await check("added with Enter", { rows: ["[x] Write the hello world (done)", "[ ] Show it in the browser", "[ ] Build the task list", "[ ] Buy milk"], count: "3 open", input: "" });
await tick("Show it in the browser");
await check("ticked done", { rows: ["[x] Write the hello world (done)", "[x] Show it in the browser (done)", "[ ] Build the task list", "[ ] Buy milk"], count: "2 open", input: "" });
await filter("Open");
await check("filter Open", { rows: ["[ ] Build the task list", "[ ] Buy milk"], count: "2 open", input: "" });
await tick("Buy milk");
await check("ticked while filtered: it leaves the Open view", { rows: ["[ ] Build the task list"], count: "1 open", input: "" });
await filter("Done");
await check("filter Done", { rows: ["[x] Write the hello world (done)", "[x] Show it in the browser (done)", "[x] Buy milk (done)"], count: "1 open", input: "" });
await remove("Show it in the browser");
await check("removed", { rows: ["[x] Write the hello world (done)", "[x] Buy milk (done)"], count: "1 open", input: "" });
await tick("Buy milk");
await check("unticked while filtered Done: it leaves", { rows: ["[x] Write the hello world (done)"], count: "2 open", input: "" });
await filter("All");
await check("filter All", { rows: ["[x] Write the hello world (done)", "[ ] Build the task list", "[ ] Buy milk"], count: "2 open", input: "" });
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED" : "ALL PASSED");
process.exit(0);
