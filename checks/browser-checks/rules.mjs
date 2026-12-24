// node rules.mjs <port> <fileUrl>: the smaller rules of layout, cells, styles and animation that Ensemble's samples rely on.
import { openPage } from "./open.mjs";
const [port, url] = process.argv.slice(2);
const sleep = ms => new Promise(r => setTimeout(r, ms));
const tab = await openPage(port, url);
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
await send("Page.bringToFront");
await send("Emulation.setDeviceMetricsOverride", { width: 1100, height: 900, deviceScaleFactor: 1, mobile: false });
await sleep(1500);
const collect = () => ev("gc(), gc(), true");
await send("Emulation.setFocusEmulationEnabled", { enabled: true });
const fs = await import("node:fs");
const tmp = new URL("../target/", import.meta.url);
const $ = s => `document.querySelector(${JSON.stringify(s)})`;
const text = i => ev(`document.querySelector('#${i} .text').textContent`);
const point = async (sel, dx, dy) => {
  // input is hit-tested against the last frame drawn: let the scroll be drawn first
  await ev(`${$(sel)}.scrollIntoView({block: "center"})`); await sleep(50);
  return ev(`(() => { const e = ${$(sel)}; const b = e.getBoundingClientRect(); return [b.x + ${dx ?? "b.width / 2"}, b.y + ${dy ?? "b.height / 2"}]; })()`);
};
const mouse = async (type, [x, y], more = {}) => { await send("Input.dispatchMouseEvent", { type, x, y, ...more }); };
const move = async (p, buttons = 0) => { await mouse("mouseMoved", p, buttons ? { button: "left", buttons } : {}); await sleep(30); };
const click = async (sel, more = {}) => {
  await collect();
  const p = await point(sel);
  const m = { button: "left", clickCount: 1, ...more };
  await mouse("mousePressed", p, m); await mouse("mouseReleased", p, m);
  await sleep(60);
};
const key = async (k, vk, typed, modifiers = 0) => {
  await collect();
  const code = k.length === 1 ? "Key" + k.toUpperCase() : k;
  await send("Input.dispatchKeyEvent", { type: typed ? "keyDown" : "rawKeyDown", key: k, code, windowsVirtualKeyCode: vk, text: typed, modifiers });
  await send("Input.dispatchKeyEvent", { type: "keyUp", key: k, code, windowsVirtualKeyCode: vk, modifiers });
  await sleep(60);
};
let fails = 0, passes = 0;
const check = async (what, got, want) => {
  await sleep(40); await collect();
  const g = await got(), ok = want instanceof RegExp ? want.test(g) : JSON.stringify(g) === JSON.stringify(want); ok ? passes++ : fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got  " + JSON.stringify(g) + "\n      want " + (want instanceof RegExp ? want : JSON.stringify(want))));
};
const until = async (expr, ms = 8000) => { for (const end = Date.now() + ms; Date.now() < end; await sleep(20)) if (await ev(expr)) return true; return false; };

const rect = s => ev(`(() => { const b = ${$(s)}.getBoundingClientRect(); return [b.x, b.y, b.width, b.height].map(Math.round); })()`);
const inside = async (s, of) => { const [a, b] = [await rect(s), await rect(of)]; return [a[0] - b[0], a[1] - b[1], a[2], a[3]]; };

const css = (s, p) => ev(`getComputedStyle(${$(s)})[${JSON.stringify(p)}]`);
await check("a maximum size in numbers is what a child grows to", async () => (await rect("#bounded")).slice(2), [150, 60]);
await check("a pane sized by its content holds a tile pane", async () => { const [a, b] = [await rect("#empty"), await rect("#tiles")]; return b[2] > 40 && Math.abs(a[2] - b[2]) <= 1 && a[0] === b[0]; }, true);
await check("a button is never lower than its text", async () => (await rect("#low"))[3] >= 22, true);
await check("rows of 50 % each hold the higher one twice", async () => (await rect("#rows"))[3], 100);
await check("a text field fills its column but for its margin", async () => (await rect("#field"))[2], 280);
await check("a later child lies over one with an effect", () => ev(`(() => { const b = ${$("#over")}.getBoundingClientRect(); return document.elementFromPoint(b.x + b.width / 2, b.y + b.height / 2).closest(".shape") === ${$("#over")}.lastElementChild; })()`), true);
await check("a clip bounds what a group counts", async () => (await rect("#cut")).slice(2), [60, 40]);
await check("a reflection counts in a group", async () => (await rect("#mirror")).slice(2), [30, 60]);
await check("empty rows below the last", () => ev(`(() => { const l = ${$("#list")}, e = l.querySelector(".fx-empty-rows"), c = l.querySelectorAll(".list-cell"); return [c.length, Math.round(e.getBoundingClientRect().top - c[2].getBoundingClientRect().bottom), getComputedStyle(e).backgroundImage.startsWith("repeating")]; })()`), [3, 0, true]);
await check("a table whose items are null is empty", () => ev(`${$("#table")}.textContent`), /No content in table/);
await check("a node as a list's item is shown", () => ev(`${$("#nodes .list-cell .label")}.textContent`), "a node");
await check("an empty list set in place of an empty list is followed", () => ev(`${$("#filled")}.querySelectorAll(".list-cell").length`), 1);
await check("a graphic stands left of the text, 4 apart", () => ev(`(() => { const g = ${$("#graphic .graphic")}.getBoundingClientRect(), t = ${$("#graphic .text")}.getBoundingClientRect(); return [Math.round(t.left - g.right), Math.abs((t.top + t.bottom) - (g.top + g.bottom)) < 8]; })()`), [4, true]);
await check("a border without a width is 1 wide", () => css("#bordered", "borderWidth"), "1px");
await check("a border's widths by side", () => css("#thick", "borderWidth"), "3px 1px");
await check("a text's style is its font and fill", async () => [(await rect("#text"))[3] > 30, await css("#text svg text", "fill")], [true, "rgb(255, 0, 0)"]);
await check("graphic and text on top of each other", () => ev(`(() => { const g = ${$("#middle .graphic")}.getBoundingClientRect(), t = ${$("#middle .text")}.getBoundingClientRect(); return Math.abs((t.left + t.right) - (g.left + g.right)) < 2; })()`), true);
await check("a cursor's name", () => text("cursor"), "H_RESIZE");
const thumb = await point("#bar .thumb"), before = await rect("#bar .thumb");
await mouse("mousePressed", thumb, { button: "left", clickCount: 1 }); await move([thumb[0] + 20, thumb[1]], 1); await mouse("mouseReleased", [thumb[0] + 20, thumb[1]], { button: "left", clickCount: 1 });
await check("a scroll bar's thumb is dragged", async () => (await rect("#bar .thumb"))[0] > before[0] + 10, true);
await check("an endless animation in a sequence runs", async () => { const a = +await text("ticks"); await sleep(400); return +await text("ticks") > a + 3; }, true);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
