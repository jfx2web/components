// node core.mjs <port> <fileUrl>: groups, layout in Java, sizes, a further stage, Task and Service.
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
const said = () => text("sizes");

await check("the page's title and the scene's fill", () => ev(`[document.title, getComputedStyle(${$(".jfx2web-stage")}).backgroundColor]`), ["Core: jfx2web", "rgb(250, 250, 250)"]);
await check("a group covers its children, negative coordinates included", async () => (await rect("#group")).slice(2), [100, 60]);
await check("a child is where the group's corner puts it", () => inside("#left", "#group"), [0, 0, 40, 30]);
await check("a button in a group keeps its text on one line", async () => (await rect("#held"))[3] < 35, true);
await check("a Parent of one's own is as big as what is in it", async () => (await rect("#own")).slice(2), [50, 20]);
await check("layoutChildren: each half", async () => [await inside("#two", "#split"), (await inside("#one", "#split"))[0] > 30], [[100, 0, 100, 40], true]);
await check("computed sizes reach the element", async () => (await rect("#sized")).slice(2), [120, 24]);
await check("a clip cuts, and lets the mouse through", () => ev(`[getComputedStyle(${$("#clipped")}).clipPath, getComputedStyle(${$("#clipped")}).pointerEvents]`), ['path("M 0 0 L 20 0 L 20 10 L 0 10 Z")', "none"]);
await check("-fx- declarations that are translated", () => ev(`(() => { const s = getComputedStyle(${$("#styled")}); return [s.backgroundImage, s.paddingLeft, s.fontSize, s.color]; })()`), ["linear-gradient(rgb(16, 32, 48), rgb(16, 32, 48))", "7px", "20px", "rgb(255, 255, 255)"]);
await click("#ask");
await check("what Java reads back", said, "-20,-10 100x60 child=50,20 split=200x40 pref=120 resizable=truefalse file=jfx2web/demo/a.png");
await click("#grow"); await sleep(200);
await check("a moved child grows the group", async () => (await rect("#group")).slice(2), [140, 60]);
await check("a resized region lays out again", () => inside("#two", "#split"), [150, 0, 150, 40]);
await check("requestLayout computes the size again", async () => (await rect("#sized"))[2], 150);

await click("#run");
await check("a service runs on a thread that sleeps", async () => { await until(`${$("#log .text")}.textContent.includes("SUCCEEDED")`); return text("log"); }, "SCHEDULED RUNNING SUCCEEDED done false step 10");
await check("its progress is bound to the bar", () => ev(`Math.round(${$("#progress .bar")}.getBoundingClientRect().width / ${$("#progress")}.getBoundingClientRect().width * 10)`), 10);
// cancelled by the page as soon as it runs: on a loaded machine a click from outside comes after the end
await ev(`new MutationObserver((all, me) => { if (/READY SCHEDULED RUNNING/.test(${$("#log")}.textContent)) { me.disconnect(); ${$("#stop")}.click(); } }).observe(${$("#log")}, {subtree: true, childList: true, characterData: true})`);
await click("#run"); await sleep(700);
await check("restart, then cancel: no success after it", () => text("log"), /^READY SCHEDULED RUNNING CANCELLED $/);

await click("#open"); await sleep(200);
const win = ".jfx2web-window";
await check("a further stage is a window with a title, at its x and y", async () => [(await rect(win)).slice(0, 2), await ev(`${$(win + " span")}.textContent`)], [[300, 200], "Second stage"]);
await check("its scene's size and fill", () => ev(`(() => { const h = ${$(win + " [id^=jfx2web-window]")}; return [h.offsetWidth, h.offsetHeight, getComputedStyle(h).backgroundColor]; })()`), [200, 100, "rgb(255, 238, 204)"]);
const bar = await point(win + " span", 5, 5);
await mouse("mousePressed", bar, { button: "left", clickCount: 1 }); await move([bar[0] + 40, bar[1] + 30], 1); await mouse("mouseReleased", [bar[0] + 40, bar[1] + 30], { button: "left", clickCount: 1 });
await check("dragged by its title bar", async () => (await rect(win)).slice(0, 2), [340, 230]);
const cross = `${win} button`;
const press = async () => { const p = await rect(cross); const at = [p[0] + p[2] / 2, p[1] + p[3] / 2]; await collect(); await mouse("mousePressed", at, { button: "left", clickCount: 1 }); await mouse("mouseReleased", at, { button: "left", clickCount: 1 }); await sleep(100); };
await ev(`scrollTo(0, 0)`);
await ev(`${$("#keep input")}.click()`);
await press();
await check("a consumed close request keeps the window", () => ev(`document.querySelectorAll('${win}').length`), 1);
await ev(`${$("#keep input")}.click()`);
await press();
await check("closed, and onHidden told", async () => [await ev(`document.querySelectorAll('${win}').length`), await text("closed")], [0, "hidden false"]);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
