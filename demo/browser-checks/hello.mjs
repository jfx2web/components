// node hello.mjs <port> <fileUrl>: drives the jfx2web hello world and checks what the page shows after each step.
const [port, url] = process.argv.slice(2);
const sleep = ms => new Promise(r => setTimeout(r, ms));
const tab = await (await fetch(`http://127.0.0.1:${port}/json/new?${url}`, { method: "PUT" })).json();
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise(r => ws.onopen = r);
let id = 0; const waiting = new Map(); const errors = [];
ws.onmessage = e => {
  const m = JSON.parse(e.data);
  if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
  if (m.method === "Runtime.exceptionThrown" || (m.method === "Runtime.consoleAPICalled" && m.params.type === "error")) errors.push(JSON.stringify(m.params).slice(0, 300));
};
const send = (method, params = {}) => new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const ev = async expr => (await send("Runtime.evaluate", { expression: expr, returnByValue: true })).result?.result?.value;
await send("Runtime.enable");
await sleep(1500);
await ev("typeof gc === 'function' && (gc(), gc(), true)");
const state = () => ev(`(() => {
  const root = document.querySelector('#app > div');
  const [bar, greeting, history, clear] = root.children;
  const [input, hello, letters] = bar.children;
  return JSON.stringify({ input: input.value, hello: hello.disabled, letters: letters.textContent, greeting: greeting.textContent,
    history: [...history.children].map(c => c.textContent), clearHidden: getComputedStyle(clear).visibility === 'hidden' });
})()`);
const type = text => ev(`(() => { const i = document.querySelector('#app input'); i.value = ${JSON.stringify(text)}; i.dispatchEvent(new Event('input', {bubbles: true})); })()`);
const click = label => ev(`[...document.querySelectorAll('#app button')].find(b => b.textContent === ${JSON.stringify(label)}).click()`);
let fails = 0;
const check = async (what, want) => { const s = await state(); const ok = s === JSON.stringify(want); if (!ok) fails++; console.log((ok ? "PASS  " : "FAIL  ") + what + "\n      " + s); };
await check("start", { input: "", hello: true, letters: "0 letters", greeting: "Hello, world!", history: [], clearHidden: true });
await type("Ana"); await sleep(50);
await check("typed Ana", { input: "Ana", hello: false, letters: "3 letters", greeting: "Hello, world!", history: [], clearHidden: true });
await click("Say hello"); await sleep(50);
await check("said hello", { input: "", hello: true, letters: "0 letters", greeting: "Hello, Ana!", history: ["said hello to Ana"], clearHidden: false });
await type("Bo"); await click("Say hello"); await sleep(50);
await check("said hello again", { input: "", hello: true, letters: "0 letters", greeting: "Hello, Bo!", history: ["said hello to Ana", "said hello to Bo"], clearHidden: false });
await click("Clear"); await sleep(50);
await check("cleared", { input: "", hello: true, letters: "0 letters", greeting: "Hello, world!", history: [], clearHidden: true });
console.log("classes: " + await ev(`[...document.querySelectorAll('#app [class]')].map(e => e.tagName.toLowerCase() + '.' + e.className).join(' ')`));
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED" : "ALL PASSED");
process.exit(0);
