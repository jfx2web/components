// node tutorial.mjs <port> <fileUrl>: app/Tutorial.java, what tutorials and most apps write, with real input.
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
const out = () => ev(`document.querySelector('#out').textContent`);
const center = s => ev(`(() => { const b = ${s}.getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; })()`);
const press = async (expr, more = {}) => { await collect(); const p = await center(expr), m = { button: "left", clickCount: 1, ...more }; await mouse("mousePressed", p, m); await mouse("mouseReleased", p, m); await sleep(80); };

await check("launch(args) shows the app", async () => [await ev("document.title"), await out()], ["Tutorial", "-"]);

const cell = row => `[...document.querySelectorAll('#table .table-row-cell')][${row}].querySelectorAll('.table-cell')[1]`;
await press(cell(1)); await press(cell(1)); await press(cell(1), { clickCount: 2 });
await check("a double click edits the cell", () => ev(`!!${cell(1)}.querySelector('input')`), true);
await ev(`${cell(1)}.querySelector('input').select(), true`); await send("Input.insertText", { text: "Kay" }); await key("Enter", 13, "\r");
await check("CellEditEvent: row, column, old and new value", out, "row 1 column 1 Turing to Kay");
await check("the handler wrote it into the item", () => ev(`${cell(1)}.textContent`), "Kay");

await press($("#second"));
await check("SelectionModel selects, ComboBoxBase tells", async () => [await out(), await ev(`${$("#combo")}.textContent`)], ["base Green", "Green"]);

// a window that is not at the screen's corner, as every real one: a headless browser hides a mix-up of the two
await ev(`Object.defineProperty(MouseEvent.prototype, 'screenX', { get() { return this.clientX + 70; } }), Object.defineProperty(MouseEvent.prototype, 'screenY', { get() { return this.clientY + 130; } }), true`);
await ev(`window.addEventListener('contextmenu', e => window.at = [e.clientX, e.clientY, e.screenX, e.screenY], true), true`);
await press($("#area"), { button: "right" });
await check("the browser's window is away from the corner", () => ev("at[2] - at[0] === 70 && at[3] - at[1] === 130"), true);
await check("a context menu at getScreenX and getScreenY opens where the mouse is", () => ev(`(() => { const b = ${$(".context-menu")}.getBoundingClientRect(); return [b.x - at[0], b.y - at[1]].map(Math.round); })()`), [0, 0]);
await check("a menu is a Window and among the windows", out, "shown true true 2");
await press(`document.querySelector('.context-menu .check-box')`);
await check("a control in a menu works and the menu stays", () => ev(`!!document.querySelector('.context-menu .check-box[data-fx~=selected]')`), true);
await press($("#out"));
await check("a press outside closes it", () => ev(`!document.querySelector('.context-menu') || document.querySelector('.context-menu').getBoundingClientRect().width === 0`), true);

await press($("#child"));
await check("a second stage opens", () => ev(`!!${$("#close")}`), true);
await press($("#close"));
await check("getScene().getWindow() is its stage and closes it", async () => [await out(), await ev(`!!${$("#close")} && ${$("#close")}.getBoundingClientRect().width > 0`)], ["closed, owner true", false]);
await check("parameters, screen, features, host services", () => ev(`${$("#facts")}.textContent`), "web [file.txt] true false true");
await check("a stage's width follows the window", () => ev(`${$("#width")}.textContent === innerWidth + ' wide'`), true);
await check("the scene's cursor", () => ev(`getComputedStyle(${$("#facts")}).cursor`), "crosshair");
await check("a background of two fills, a border", () => ev(`(() => { const s = getComputedStyle(${$("#area")}); return [s.backgroundImage.split('linear').length - 1, s.borderTopStyle, s.borderTopWidth, s.borderTopColor, s.borderTopLeftRadius]; })()`), [2, "dashed", "2px", "rgb(0, 128, 128)", "6px"]);
await press($("#ask"));
await check("an alert is asked", out, "asking");
await press(`[...document.querySelectorAll('.dialog-pane .button')].find(b => b.textContent === 'OK')`); await sleep(100);
await check("showAndWait waits in an app that says nothing about it, and answers", out, "answer true");
await press($("#wait"));
await check("a stage's least size", () => ev(`(() => { const b = ${$("#done")}.closest('.jfx2web-window').getBoundingClientRect(); return b.width >= 260 && b.height >= 140; })()`), true);
await press($("#done")); await sleep(100);
await check("Stage.showAndWait goes on after the close", out, "waited");
await press($("#quit"));
await check("Platform.exit takes the app away", () => ev(`!document.querySelector('#out')`), true);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
