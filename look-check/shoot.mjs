// node shoot.mjs <port> <pageUrl> <outDir>: one PNG, 10 px around, for every [data-specimen] element of the page.
import { mkdirSync, writeFileSync } from "node:fs";
import { join } from "node:path";

const [port, url, out] = process.argv.slice(2);
mkdirSync(out, { recursive: true });
const tab = await (await fetch(`http://127.0.0.1:${port}/json/new?about:blank`, { method: "PUT" })).json();
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise((ok, fail) => { ws.onopen = ok; ws.onerror = fail; });
let id = 0; const waiting = new Map(); let loaded;
const load = new Promise(r => loaded = r);
ws.onmessage = e => {
  const m = JSON.parse(e.data);
  if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
  if (m.method === "Page.loadEventFired") loaded();
  if (m.method === "Runtime.exceptionThrown") console.log("page error: " + JSON.stringify(m.params).slice(0, 300));
};
const send = async (method, params = {}) => {
  const m = await new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  if (m.error) throw new Error(method + ": " + m.error.message);
  return m.result;
};
const ev = async expression => (await send("Runtime.evaluate", { expression, returnByValue: true, awaitPromise: true })).result.value;

for (const d of ["Page", "Runtime", "DOM", "CSS"]) await send(d + ".enable");
await send("Emulation.setDeviceMetricsOverride", { width: 1280, height: 900, deviceScaleFactor: 1, mobile: false });
const nav = await send("Page.navigate", { url });
if (nav.errorText) throw new Error(`${url}: ${nav.errorText}`);
await load;
await ev("document.fonts.ready.then(() => new Promise(r => requestAnimationFrame(() => requestAnimationFrame(() => r(true)))))");

const { root } = await send("DOM.getDocument", { depth: -1 });
const { nodeIds } = await send("DOM.querySelectorAll", { nodeId: root.nodeId, selector: "[data-force]" });
for (const nodeId of nodeIds) {
  const { attributes } = await send("DOM.getAttributes", { nodeId });
  const states = attributes[attributes.indexOf("data-force") + 1].split(/\s+/).filter(Boolean);
  const inner = await send("DOM.querySelector", { nodeId, selector: "button,input,select,textarea,a,label,summary,[tabindex]" });
  const first = inner.nodeId || (await send("DOM.querySelector", { nodeId, selector: ":scope > *" })).nodeId || nodeId;
  await send("CSS.forcePseudoState", { nodeId: first, forcedPseudoClasses: states });
}
// forced states may start transitions; finish them so the end state is what is shot
await ev("new Promise(r => setTimeout(() => { document.getAnimations().forEach(a => { try { a.finish(); } catch {} }); r(true); }, 100))");

const boxes = await ev(`[...document.querySelectorAll('[data-specimen]')].map(e => { const r = e.getBoundingClientRect();
  return { name: e.dataset.specimen, x: Math.floor(r.left + scrollX), y: Math.floor(r.top + scrollY), right: Math.ceil(r.right + scrollX), bottom: Math.ceil(r.bottom + scrollY) }; })`);
let count = 0;
for (const b of boxes) {
  if (!/^[a-z0-9-]+$/i.test(b.name) || b.right <= b.x || b.bottom <= b.y) { console.log("skipped (bad name or no size): " + b.name); continue; }
  const clip = { x: b.x - 10, y: b.y - 10, width: b.right - b.x + 20, height: b.bottom - b.y + 20, scale: 1 };
  const shot = await send("Page.captureScreenshot", { format: "png", clip, captureBeyondViewport: true });
  writeFileSync(join(out, b.name + ".png"), Buffer.from(shot.data, "base64"));
  count++;
}
console.log(`${count} specimens in ${out}`);
await fetch(`http://127.0.0.1:${port}/json/close/${tab.id}`);
ws.close();
process.exit(0);
