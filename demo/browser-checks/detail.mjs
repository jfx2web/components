// node detail.mjs <port> <fileUrl>: selection and the detail pane of the jfx2web task list, with real mouse and keyboard input.
const [port, url] = process.argv.slice(2);
const sleep = ms => new Promise(r => setTimeout(r, ms));
const tab = await (await fetch(`http://127.0.0.1:${port}/json/new?${url}`, { method: "PUT" })).json();
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise(r => ws.onopen = r);
let id = 0; const waiting = new Map(); const errors = [];
ws.onmessage = e => {
  const m = JSON.parse(e.data);
  if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
  if (m.method === "Runtime.exceptionThrown") errors.push(m.params.exceptionDetails?.exception?.description || "exception");
  if (m.method === "Runtime.consoleAPICalled" && m.params.type === "error") errors.push(m.params.args.map(a => a.value ?? a.description).join(" "));
};
const send = (method, params = {}) => new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const ev = async expr => (await send("Runtime.evaluate", { expression: expr, returnByValue: true })).result?.result?.value;
await send("Runtime.enable");
await send("Emulation.setDeviceMetricsOverride", { width: 1100, height: 800, deviceScaleFactor: 1, mobile: false });
await sleep(1500);
const row = t => `[...document.querySelectorAll('#app ul.list-view > li')].find(li => li.querySelector('.title').textContent === ${JSON.stringify(t)})`;
const clickAt = async expr => {
  const r = await ev(`(() => { const b = (${expr}).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; })()`);
  for (const type of ["mousePressed", "mouseReleased"]) await send("Input.dispatchMouseEvent", { type, x: r[0], y: r[1], button: "left", clickCount: 1 });
  await sleep(60);
};
const key = async (k, vk) => { for (const type of ["rawKeyDown", "keyUp"]) await send("Input.dispatchKeyEvent", { type, key: k, code: k, windowsVirtualKeyCode: vk }); await sleep(60); };
const typeInto = (selector, text) => ev(`(() => { const i = document.querySelector(${JSON.stringify(selector)}); i.value = ${JSON.stringify(text)}; i.dispatchEvent(new Event('input', {bubbles: true})); })()`);
const choose = (selector, index) => ev(`(() => { const s = document.querySelector(${JSON.stringify(selector)}); s.value = '${index}'; s.dispatchEvent(new Event('change', {bubbles: true})); })()`);
const state = () => ev(`(() => {
  const shown = el => getComputedStyle(el).display !== 'none' && getComputedStyle(el).visibility !== 'hidden';
  const detail = document.querySelector('.detail'), none = document.querySelector('.none');
  return JSON.stringify({
    rows: [...document.querySelectorAll('#app ul.list-view > li')].map(li => (li.classList.contains('selected') ? '> ' : '  ') + li.querySelector('.title').textContent + (li.classList.contains('done') ? ' (done)' : '')),
    detail: shown(detail) ? { title: detail.querySelector('input.text-field').value, done: detail.querySelector('input[type=checkbox]').checked,
      priority: ['Low', 'Normal', 'High'][+detail.querySelector('select').value], notes: detail.querySelector('textarea').value } : null,
    placeholder: shown(none), count: document.querySelector('.count').textContent });
})()`);
let fails = 0;
const check = async (what, want) => {
  await sleep(60); await ev("typeof gc === 'function' && (gc(), gc(), true)");
  const s = await state(); const ok = s === JSON.stringify(want); if (!ok) fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got  " + s + "\n      want " + JSON.stringify(want)));
};
const D = (title, done, priority, notes) => ({ title, done, priority, notes });
await check("start: nothing selected", { rows: ["  Write the hello world (done)", "  Show it in the browser", "  Build the task list"], detail: null, placeholder: true, count: "2 open" });
await clickAt(`${row("Show it in the browser")}.querySelector('.title')`);
await check("a real click selects the row and shows it", { rows: ["  Write the hello world (done)", "> Show it in the browser", "  Build the task list"], detail: D("Show it in the browser", false, "Normal", ""), placeholder: false, count: "2 open" });
await typeInto(".detail input.text-field", "Show it in Vivaldi");
await check("editing the title in the detail renames the row", { rows: ["  Write the hello world (done)", "> Show it in Vivaldi", "  Build the task list"], detail: D("Show it in Vivaldi", false, "Normal", ""), placeholder: false, count: "2 open" });
await clickAt(`document.querySelector('.detail input[type=checkbox]')`);
await check("ticking done in the detail ticks the row and the count", { rows: ["  Write the hello world (done)", "> Show it in Vivaldi (done)", "  Build the task list"], detail: D("Show it in Vivaldi", true, "Normal", ""), placeholder: false, count: "1 open" });
await choose(".detail select", 2);
await typeInto(".detail textarea", "check the dropdown");
await check("priority and notes", { rows: ["  Write the hello world (done)", "> Show it in Vivaldi (done)", "  Build the task list"], detail: D("Show it in Vivaldi", true, "High", "check the dropdown"), placeholder: false, count: "1 open" });
await ev("document.querySelector('ul.list-view').focus()");
await key("ArrowDown", 40);
await check("ArrowDown selects the next task, the detail shows it", { rows: ["  Write the hello world (done)", "  Show it in Vivaldi (done)", "> Build the task list"], detail: D("Build the task list", false, "Normal", ""), placeholder: false, count: "1 open" });
await key("ArrowUp", 38);
await check("ArrowUp goes back, its edits kept", { rows: ["  Write the hello world (done)", "> Show it in Vivaldi (done)", "  Build the task list"], detail: D("Show it in Vivaldi", true, "High", "check the dropdown"), placeholder: false, count: "1 open" });
await key("Home", 36);
await check("Home selects the first", { rows: ["> Write the hello world (done)", "  Show it in Vivaldi (done)", "  Build the task list"], detail: D("Write the hello world", true, "Normal", ""), placeholder: false, count: "1 open" });
await choose("select.choice-box:not(.detail select)", 1);
await check("filtering out the selected task clears the selection", { rows: ["  Build the task list"], detail: null, placeholder: true, count: "1 open" });
await choose("select.choice-box:not(.detail select)", 0);
await clickAt(`${row("Build the task list")}.querySelector('.title')`);
await clickAt(`${row("Build the task list")}.querySelector('button.remove')`);
await check("removing the selected task clears the selection", { rows: ["  Write the hello world (done)", "  Show it in Vivaldi (done)"], detail: null, placeholder: true, count: "0 open" });
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED" : "ALL PASSED");
process.exit(0);
