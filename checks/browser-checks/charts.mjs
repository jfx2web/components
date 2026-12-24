// node charts.mjs <port> <fileUrl>: animated changes, the nodes of values, mouse handlers on them, charts of a program's own, streaming.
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
await send("Emulation.setDeviceMetricsOverride", { width: 1100, height: 1400, deviceScaleFactor: 1, mobile: false });
await sleep(1500);
const collect = () => ev("gc(), gc(), true");
const clickAt = async expr => {
  await collect();
  const r = await ev(`(() => { const b = (${expr}).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; })()`);
  for (const type of ["mousePressed", "mouseReleased"]) await send("Input.dispatchMouseEvent", { type, x: r[0], y: r[1], button: "left", clickCount: 1 });
  await sleep(60);
};
let fails = 0, passes = 0;
const check = async (what, got, want) => {
  await sleep(40); await collect();
  const g = JSON.stringify(await got()), ok = g === JSON.stringify(want); ok ? passes++ : fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got  " + g + "\n      want " + JSON.stringify(want)));
};
const click = async id => { await clickAt(`document.getElementById('${id}')`); await sleep(120); };
const all = (s, f) => ev(`[...document.querySelectorAll(${JSON.stringify(s)})].map(e => ${f})`);
const attr = (s, a) => ev(`document.querySelector(${JSON.stringify(s)}).getAttribute(${JSON.stringify(a)})`);
const count = s => ev(`document.querySelectorAll(${JSON.stringify(s)}).length`);
const rect = s => ev(`(() => { const b = document.querySelector(${JSON.stringify(s)}).getBoundingClientRect(); return [b.x, b.y, b.width, b.height].map(Math.round); })()`);
const tall = async s => (await rect(s))[3];
const pause = ms => sleep(ms);
const text = s => ev(`document.querySelector(${JSON.stringify(s)}).textContent`);
const bar0 = "#bar .plot-content .chart-bar.series0.data0";

await check("a value's node is there with JavaFX's classes and the program's own", () => ev(`document.querySelector('${bar0}').className.split(' ').sort()`),
  ["chart-bar", "data0", "default-color0", "mine", "series0"]);
await clickAt(`document.querySelector('${bar0}')`);
await check("a mouse handler on a bar", () => text("#clicked"), "bar Jan");
const high = await tall(bar0);
// every frame is looked at: on a busy machine a single look after a fixed time can come too late
await ev(`(() => { window.heights = []; const look = () => { const e = document.querySelector('${bar0}'); if (e) heights.push(e.getBoundingClientRect().height); if (heights.length < 400) requestAnimationFrame(look); }; look(); })()`);
await click("change");
await pause(1300);
const low = await tall(bar0);
const between = await ev(`heights.filter(h => h < ${high} - 5 && h > ${low} + 5).length`);
await check("an animated bar moves to its new value", async () => [high > low * 3, between > 0], [true, true]);
await click("series");
await pause(150);
const rising = await tall("#bar .plot-content .chart-bar.series1.data0");
await pause(900);
await check("added bars rise from zero", async () => { const full = await tall("#bar .plot-content .chart-bar.series1.data0"); return [full > 20, rising < full - 5]; }, [true, true]);

// the page notes every frame itself: on a loaded machine a look from outside comes too late
const line = "#line .chart-series-line path";
await ev(`window.seen = []; (function note() { seen.push(document.querySelector('${line}')?.getAttribute('d')); window.noting = requestAnimationFrame(note); })()`);
await click("append");
await pause(1050);
const lines = JSON.parse(await ev("cancelAnimationFrame(noting); JSON.stringify([...new Set(seen)].filter(d => d && d.split('L').length === 4))"));
await check("an appended point travels from the line's end", async () => [lines.length > 1, lines.at(-1) === await ev(`document.querySelector('${line}').getAttribute('d')`)], [true, true]);
await ev(`window.fading = 0; (function note() { const all = [...document.querySelectorAll('#line .plot-content .chart-line-symbol')]; if (all.length === 4 && all.filter(e => +getComputedStyle(e).opacity < 0.95).length === 1) fading++; window.noting = requestAnimationFrame(note); })()`);
await click("drop");
await pause(950);
await check("a removed point's symbol fades before it goes", () => ev("cancelAnimationFrame(noting); fading > 0"), true);
await check("and is gone then", () => count("#line .plot-content .chart-line-symbol"), 3);

const slice = "#pie .chart-content .chart-pie.data0";
await check("pie slices have nodes", () => count("#pie .chart-content .chart-pie"), 2);
const b = await rect(slice);
// a point inside the first slice: it runs anticlockwise from three o'clock in JavaFX's clockwise pie, so take its box's middle
for (const type of ["mousePressed", "mouseReleased"]) await send("Input.dispatchMouseEvent", { type, x: b[0] + b[2] / 2, y: b[1] + b[3] / 2, button: "left", clickCount: 1 });
await pause(200);
const growing = await ev(`document.querySelector('${slice}').style.clipPath`);
await pause(900);
await check("a click on a slice sets new data, and the slices grow into place", async () => [await count("#pie .chart-content .chart-pie"), growing !== await ev(`document.querySelector('${slice}').style.clipPath`)], [3, true]);

await check("an axis' formatter, fill, font and rotation", () => ev(`(() => { const y = document.querySelector('#stream .axis[data-fx=left] .tick-label'), x = document.querySelector('#stream .axis[data-fx=bottom] .tick-label'); return [y.textContent, getComputedStyle(y).fill, getComputedStyle(y).fontSize, x.getAttribute('transform').includes('rotate(45')]; })()`),
  ["$0", "rgb(255, 0, 0)", "14px", true]);
await click("run");
await pause(2500);
await check("streamed data: 30 points kept, the axis moved on", async () => [await ev(`document.querySelector('#stream .chart-series-line path').getAttribute('d').split('L').length`), +(await text("#stream .axis[data-fx=bottom] .tick-label")) > 4], [30, true]);

await check("a chart of one's own: its groups and line", async () => [await count("#own .plot-content .range-mark"), await count("#own .plot-content .range-line"), await count("#own .range-mark .range-dot")], [3, 1, 3]);
await check("its axis covers what it invalidated, and its nodes are where its layout put them", () => ev(`(() => { const p = document.querySelector('#own .plot-content').getBoundingClientRect(); return [...document.querySelectorAll('#own .range-mark .range-dot')].map(d => { const r = d.getBoundingClientRect(); return r.x + 4 >= p.x && r.x + 4 <= p.right && r.y + 4 >= p.y && r.y + 4 <= p.bottom && r.width === 8; }); })()`), [true, true, true]);
await check("the stem reaches up to the second value", async () => (await rect("#own .range-mark.data1 .range-stem"))[3] > 40, true);
await click("less");
await check("a removed value's node goes", () => count("#own .plot-content .range-mark"), 2);
await check("a subclass of AreaChart bends the path the chart laid out", () => ev(`(() => { const d = document.querySelector('#bent .chart-series-area-line path').getAttribute('d'); return [d.includes('C'), d.includes('L'), !!document.querySelector('#bent .chart-series-area-fill path')]; })()`), [true, false, true]);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
