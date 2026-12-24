// node base.mjs <port> <fileUrl>: events, drag and drop, clipboard, looks, animation and the window, with real input.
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
// without focus emulation a tab among others gets no focus events and may not read the clipboard
await send("Emulation.setFocusEmulationEnabled", { enabled: true });
await send("Browser.grantPermissions", { permissions: ["clipboardReadWrite", "clipboardSanitizedWrite"] });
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

// the application and its window
await check("title from the stage", () => ev("document.title"), "Foundation: jfx2web");
await check("the scene's stylesheet is in the page", () => ev(`getComputedStyle(${$("#outer")}).borderTopStyle`), "solid");
await check("Platform.runLater ran, getScene", () => text("later"), "ran later true true");
await check("scene width binding", () => text("size"), /^scene \d{3,4}$/);

// mouse
await click("#inner");
await check("filter, then target, then parent; click with count and place", () => text("log"), "filter(true);inner;outer PRIMARY;click 1 at;outer-click PRIMARY;");
await click("#clear"); await click("#inner", { modifiers: 8 });
await check("a consumed click stops at its node", () => text("log"), "filter(true);inner;outer PRIMARY;click 1 at shift;");
await click("#clear"); await click("#inner", { button: "right" });
await check("the right button: pressed and clicked", () => text("log"), "filter(true);inner;outer SECONDARY;click 1 at;outer-click SECONDARY;");
await move([1, 1]);
const before = await text("moves");
await move(await point("#outer", 3, 3)); await move(await point("#inner")); await move([1, 1]);
await check("entered and exited once, whatever the children", async () => (await text("moves")).slice(before.length), "in;out;");
const start = await point("#handle", 20, 10);
await collect(); await move(start);
await mouse("mousePressed", start, { button: "left", clickCount: 1 });
await move([start[0] + 40, start[1]], 1); await move([start[0] + 90, start[1] - 120], 1);
await check("a drag stays with the pressed node outside it", () => text("dragged"), "dragged 110 PRIMARY");
await mouse("mouseReleased", [start[0] + 90, start[1] - 120], { button: "left", clickCount: 1 });
await check("released there, and no click", () => text("released"), "released 110");
await click("#handle");
await check("a click on it is a click", () => text("released"), "clicked");
const at = await point("#handle");
const scrolled = await ev("scrollY");
await collect(); await mouse("mouseWheel", at, { deltaX: 0, deltaY: 100 }); await sleep(200);
await check("wheel: SCROLL, consumed so the page stays", async () => [await text("wheel"), await ev("scrollY")], ["scroll down", scrolled]);
await ev("window.prevented = null; document.addEventListener('contextmenu', e => window.prevented = e.defaultPrevented, {once: true}); true");
await click("#handle", { button: "right" });
await check("context menu requested, the browser's menu held back", async () => [(await text("menu")).replace(/\d+/, "n"), await ev(`${$("#handle .text")}.closest('#handle') !== null`)], ["menu n false", true]);

await click("#fire"); await click("#off");
await check("fireEvent goes down and up; a removed handler is gone; a disabled node hears nothing", () => text("fired"), "filter;handler true true;parent;|;filter;parent;");
// keys
await click("#field"); await key("a", 65, "a");
await check("pressed, typed, released", () => text("keys"), "down A;typed a;up A;");
await key("x", 88, "x");
await check("a consumed KEY_TYPED types nothing; the scene heard the key", async () => [await ev(`${$("#field")}.value`), await text("scene-key")], ["a", "scene X"]);
await click("#clear"); await click("#field"); await key("a", 65, undefined, 2);
await check("modifiers", () => text("keys"), "down A ctrl;up A;");
await key("k", 75, undefined, 2);
await check("accelerator Shortcut+K", () => text("accel"), "accelerator K");
await key("j", 74, undefined, 9);
await check("accelerator Alt+Shift+J from its text", () => text("accel"), "accelerator J");

// hover, pressed, focus
await ev("document.activeElement.blur()"); await move([1, 1]);
await check("states at rest", () => text("states"), "h=false p=false f=false");
const w = await point("#watched");
await collect(); await move(w);
await check("hover", () => text("states"), "h=true p=false f=false");
await mouse("mousePressed", w, { button: "left", clickCount: 1 });
await check("pressed and focused", () => text("states"), "h=true p=true f=true");
await check("focus owner", () => text("owner"), "owner watched");
await mouse("mouseReleased", w, { button: "left", clickCount: 1 }); await move([1, 1]);
await check("released and left, still focused", () => text("states"), "h=false p=false f=true");
await key("Tab", 9);
await check("Tab goes on to the label made traversable", async () => [await text("states"), await text("owner")], ["h=false p=false f=false", "owner plain"]);
await check("cursor", () => ev(`${$("#watched")}.style.cursor`), "crosshair");

// drag and drop: Chrome hands the drag to us, and we move it
let dragged = null;
ws.addEventListener("message", e => { const m = JSON.parse(e.data); if (m.method === "Input.dragIntercepted") dragged = m.params.data; });
await send("Input.setInterceptDrags", { enabled: true });
const drag = async (type, sel, data) => { const [x, y] = await point(sel); await send("Input.dispatchDragEvent", { type, x, y, data }); await sleep(60); };
const dragFrom = async () => {
  await collect(); dragged = null;
  const p = await point("#source");
  await move(p); await mouse("mousePressed", p, { button: "left", clickCount: 1 });
  await move([p[0] + 8, p[1] + 2], 1); await move([p[0] + 20, p[1] + 4], 1);
  for (let i = 0; i < 100 && !dragged; i++) await sleep(20);
  return p;
};
const release = async sel => { await mouse("mouseReleased", await point(sel), { button: "left", clickCount: 1 }); await sleep(100); };
await dragFrom();
await check("DRAG_DETECTED starts a drag with the string", async () => dragged?.items.find(i => i.mimeType === "text/plain")?.data, "apples");
await drag("dragEnter", "#refused", dragged); await drag("dragOver", "#refused", dragged);
await check("a node that accepts nothing hears nothing", () => text("over"), "");
await drag("dragEnter", "#target", dragged); await drag("dragOver", "#target", dragged);
await check("dragged over: the string and its source; entered", async () => [await text("over"), await ev(`${$("#target")}.style.opacity`)], ["over apples true", "0.5"]);
await drag("drop", "#target", dragged); await release("#target");
await check("dropped and done", async () => [await text("dropped"), await text("drag-state")], ["got apples MOVE", "done MOVE"]);
await dragFrom();
await drag("dragEnter", "#refused", dragged); await drag("dragOver", "#refused", dragged); await drag("drop", "#refused", dragged); await release("#refused");
await check("dropped where nothing accepts: done with no mode", () => text("drag-state"), "done null");
await send("Input.setInterceptDrags", { enabled: false });
fs.writeFileSync(new URL("note.txt", tmp), "hello from a file\n");
const { fileURLToPath } = await import("node:url");
const files = { items: [], files: [fileURLToPath(new URL("note.txt", tmp))], dragOperationsMask: 1 };
await collect(); await drag("dragEnter", "#target", files); await drag("dragOver", "#target", files); await drag("drop", "#target", files); await sleep(200);
await check("a file from outside", () => text("dropped"), "file note.txt: hello from a file");

// clipboard
await click("#copy");
await check("clipboard written", () => text("copied"), "copy true");
await click("#paste"); await sleep(300);
await check("clipboard read, asynchronously", () => text("copied"), "read plain words | true");

// looks
const look = (...names) => ev(`(() => { const s = getComputedStyle(${$("#looks")}); return ${JSON.stringify(names)}.map(n => s.getPropertyValue(n)); })()`);
await click("#apply");
await check("opacity, rotate, scale, translate", () => look("opacity", "rotate", "scale", "translate"), ["0.5", "10deg", "1.5 1", "20px 5px"]);
await check("style and drop shadow", async () => [...await look("outline-color", "padding-top"), (await look("filter"))[0].startsWith("drop-shadow")], ["rgb(255, 0, 0)", "3px", true]);
await click("#change");
// InnerShadow is an svg filter (flood outside the shape, move, blur, atop): a box-shadow could not follow a shape
const inner = () => ev(`(() => { const f = getComputedStyle(${$("#looks")}).filter, e = document.querySelector('#' + f.split('#')[1].split('"')[0]); return [f.startsWith('url('), f.includes('drop-shadow'), [...e.children].map(c => c.tagName).join(), e.querySelector('[operator=out]') !== null, e.lastElementChild.getAttribute('operator')]; })()`);
await check("a new style takes the old back; inner shadow replaces the filter", async () => [...await look("color", "outline-style", "padding-top", "box-shadow"), ...await inner()],
  ["rgb(0, 128, 0)", "none", "0px", "none", true, false, "feFlood,feComposite,feOffset,feGaussianBlur,feComposite", true, "atop"]);
await click("#fx");
await check("setStyle: a JavaFX declaration takes effect", () => ev(`getComputedStyle(${$("#looks")}).opacity`), "0.25");
const named = errors.findIndex(e => e.includes("-fx-no-such-thing"));
await check("setStyle: one without a web form is named on the console", () => named >= 0, true);
if (named >= 0) errors.splice(named, 1);
await check("a Pane places by layoutX and layoutY", () => ev(`(() => { const p = ${$("#free")}.getBoundingClientRect(), b = ${$("#b")}.getBoundingClientRect(); return [Math.round(b.x - p.x), Math.round(b.y - p.y)]; })()`), [35, 10]);
await click("#order");
await check("toFront, layout again, bounds, getParent, lookup", () => text("found"), "order a x=100 parent=free lookup=true 3");

// the indeterminate progress controls
await ev(`${$("#bar")}.scrollIntoView({block: 'center'})`);
const sample = () => ev(`[${$("#bar .bar")}.getBoundingClientRect().x, getComputedStyle(${$("#spin .spinner")}).rotate]`);
const shot = async n => {
  const r = await ev(`(() => { const a = ${$("#bar")}.getBoundingClientRect(), b = ${$("#spin")}.getBoundingClientRect(); return {x: a.x - 10 + scrollX, y: Math.min(a.y, b.y) - 10 + scrollY, width: b.right - a.x + 20, height: Math.max(a.height, b.height) + 20}; })()`);
  const png = (await send("Page.captureScreenshot", { clip: { ...r, scale: 3 }, captureBeyondViewport: true })).result.data;
  fs.writeFileSync(new URL(`base-progress-${n}.png`, tmp), Buffer.from(png, "base64"));
};
// the first picture with the bar on its way in the track, the second a little later
await until(`(() => { const d = ${$("#bar .bar")}.getBoundingClientRect().x - ${$("#bar")}.getBoundingClientRect().x; return d > 0 && d < 30 && getComputedStyle(${$("#bar .bar")}).scale === "-1 1"; })()`);
const one = await sample(); await shot(1); await sleep(430); const two = await sample(); await shot(2);
console.log("      bar x and spinner angle: " + JSON.stringify([one, two]));
await check("the indeterminate bar moves", async () => Math.abs(two[0] - one[0]) > 5, true);
await check("the indeterminate spinner turns", async () => two[1] !== one[1], true);

// animation
const x = () => ev(`parseFloat(${$("#mover")}.style.translate || '0')`);
await click("#play");
await until(`parseFloat(${$("#mover")}.style.translate || '0') > 20`);
const x1 = await x(); await sleep(200); const x2 = await x();
await check("a transition on its way, sampled twice", async () => x1 > 0 && x2 > x1 && x2 < 200 ? "moving" : [x1, x2], "moving");
await click("#pause");
const p1 = await x(); await sleep(200);
await check("paused it stays", x, p1);
await click("#play"); await until(`${$("#moved .text")}.textContent !== ''`);
await check("resumed, finished, onFinished", () => text("moved"), "finished 200 STOPPED");
await ev(`${$("#moved .text")}.textContent = ""`); await click("#back"); await until(`${$("#moved .text")}.textContent !== ""`);
await check("playFrom with a negative rate runs back to the start", () => text("moved"), "finished 0 STOPPED");
await click("#run-seq"); await until(`${$("#order-log .text")}.textContent.includes('all')`);
await check("sequence of fade, pause, and rotate with scale", () => text("order-log"), /^fade 0\.(2|19999\d*);pause 0;all 90 2\.0 0\.(2|19999\d*)$/);
await click("#tick"); await until(`${$("#line .text")}.textContent !== ''`);
await check("timeline: three cycles, auto reversed", () => text("line"), "ticks 2 value 50 300");
await click("#timer"); await until(`${$("#frames .text")}.textContent.startsWith('10 ')`); await sleep(100);
await check("animation timer: ten frames, then stopped", () => text("frames"), /^10 [1-9]\d*$/);
await ev("window.seen = []; new MutationObserver(m => m.forEach(r => { r.removedNodes.forEach(n => seen.push('gone')); r.addedNodes.forEach(n => seen.push('back')); })).observe(document.body, {childList: true}); true");
await click("#blink"); await sleep(200);
await check("Stage.close takes the scene out, show puts it back", () => ev("seen.join()"), "gone,back");
await click("#press");
await check("a button's action is heard further up as well", () => text("heard"), "above;own;");
await click("#ask");
await check("a graphic and a list row know their parent, and lookup finds the graphic", () => text("kin"), "true true true");
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
