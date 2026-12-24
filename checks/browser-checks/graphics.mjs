// node graphics.mjs <port> <fileUrl>: shapes, text, pictures, canvas pixels and charts that follow their data.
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
await send("Emulation.setDeviceMetricsOverride", { width: 1100, height: 1500, deviceScaleFactor: 1, mobile: false });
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
/** What a shape is painted with, whether an attribute or its style says so. */
const drawn = (s, p) => ev(`getComputedStyle(document.querySelector(${JSON.stringify(s)}))[${JSON.stringify(p)}]`);
const count = s => ev(`document.querySelectorAll(${JSON.stringify(s)}).length`);
const pixel = (x, y) => ev(`(() => { const c = document.querySelector('#canvas canvas'), k = window.devicePixelRatio; return [...c.getContext('2d').getImageData(${x} * k, ${y} * k, 1, 1).data]; })()`);
/** Where an element is inside the drawing pane. */
const placed = s => ev(`(() => { const a = document.querySelector('#drawing').getBoundingClientRect(), b = document.querySelector(${JSON.stringify(s)}).getBoundingClientRect(); return [b.x - a.x, b.y - a.y, b.width, b.height].map(Math.round); })()`);

await check("rectangle: placed by its own x and y, with rounded corners", async () => [await placed("#rect"), await attr("#rect rect", "rx")], [[10, 10, 60, 40], "6"]);
await check("rectangle: a proportional linear gradient", async () => [await count("#rect linearGradient stop"), (await drawn("#rect rect", "fill")).startsWith('url("#')], [2, true]);
await check("circle: centre, radius and stroke", () => placed("#circle"), [89, 9, 42, 42]);
await check("polyline: not filled, dashed", async () => [await drawn("#zigzag polyline", "fill"), (await attr("#zigzag polyline", "stroke-dasharray")).trim().split(" ").map(Number)], ["none", [8, 4]]);
await check("every shape is inline svg", () => all("#drawing > .shape > svg > :first-child", "e.tagName"), ["rect", "circle", "polyline", "line", "ellipse", "path", "polygon", "path", "path", "text"]);
await check("the path's elements", () => ev(`document.querySelector('#drawing > .path path').getAttribute('d').replace(/\\.0\\b/g, '').replace(/[0-9 ]+/g, ' ').trim()`), "M L Q C A");
await check("a plain pane reaches its furthest child", () => ev(`document.querySelector('#drawing').getBoundingClientRect().height > 80`), true);
await check("text is measured by the browser", async () => (await placed("#text"))[2] > 80, true);
await check("text flow: texts inline, in their fonts and colours", () => all("#flow .text-shape span", "getComputedStyle(e).color + ' ' + getComputedStyle(e).fontWeight"),
  ["rgb(0, 0, 0) 700", "rgb(255, 0, 0) 400", "rgb(0, 0, 0) 400", "rgb(0, 0, 0) 400"]);
await check("text flow wraps at its width", () => ev(`(() => { const r = document.querySelector('#flow').getBoundingClientRect(); return r.width <= 260 && r.height > 30; })()`), true);
await check("image view keeps the ratio", () => ev(`(() => { const i = document.querySelector('#view img'); return [i.offsetWidth, i.offsetHeight]; })()`), [120, 60]);

await check("canvas: fillRect", () => pixel(20, 20), [255, 0, 0, 255]);
await check("canvas: strokeLine", () => pixel(70, 25), [0, 0, 255, 255]);
await check("canvas: a filled path", () => pixel(120, 30), [0, 255, 0, 255]);
await check("canvas: translate and scale", () => pixel(165, 25), [0, 0, 0, 255]);
await check("canvas: restore gives the fill and the place back", () => pixel(20, 70), [0, 255, 0, 255]);
await check("canvas: a gradient runs from black to white", async () => { const a = (await pixel(52, 70))[0], b = (await pixel(148, 70))[0]; return [a < 20, b > 235]; }, [true, true]);
await check("canvas: fillOval", () => pixel(175, 65), [255, 165, 0, 255]);
await check("canvas: fillText drew something", () => ev(`(() => { const c = document.querySelector('#canvas canvas'), k = window.devicePixelRatio; return c.getContext('2d').getImageData(0, 90 * k, 70 * k, 20 * k).data.some((v, i) => i % 4 === 3 && v > 0); })()`), true);
await check("canvas: nothing there yet", () => pixel(180, 100), [0, 0, 0, 0]);
await click("draw");
await check("canvas: drawn on after it is shown", () => pixel(180, 100), [255, 0, 255, 255]);

const line = "#line-chart";
const paths = () => all(line + " .chart-series-line path", "e.getAttribute('d')");
const ticks = (chart, side) => all(`${chart} .axis[data-fx=${side}] .tick-label`, "e.textContent");
const legend = chart => all(chart + " .chart-legend-item span", "e.textContent");
await check("line chart: JavaFX's ticks", async () => [await ticks(line, "left"), await ticks(line, "bottom")], [["0", "10", "20", "30", "40", "50"], ["Jan", "Feb", "Mar", "Apr", "May"]]);
await check("line chart: two lines, ten symbols, a legend", async () => [await count(line + " .chart-series-line"), await count(line + " .plot-content .chart-line-symbol"), await legend(line)], [2, 10, ["Sales", "Costs"]]);
const before = await paths();
await click("change");
await check("a changed value moves its line", async () => { const now = await paths(); return [now[0] !== before[0], now[1] !== before[1]]; }, [true, true]);
await check("and the axis ranges again", () => ticks(line, "left"), ["0", "25", "50", "75", "100"]);
await click("add");
await check("an added series gets the third colour", async () => [await count(line + " .chart-series-line"), await count(line + " .chart-series-line.default-color2"), await legend(line)], [3, 1, ["Sales", "Costs", "New"]]);
await click("remove");
await check("a removed series goes, the others keep their colours", async () => [await all(line + " .chart-series-line", "e.getAttribute('class')"), await legend(line)],
  [["chart-series-line series0 default-color1", "chart-series-line series1 default-color2"], ["Costs", "New"]]);
await click("point");
await check("an added point makes a new category", () => ticks(line, "bottom"), ["Jan", "Feb", "Mar", "Apr", "May", "Jun"]);

await check("bar chart: ticks with a negative value", () => ticks("#bar-chart", "left"), ["-100", "0", "100", "200", "300"]);
await check("bar chart: eight bars, one negative", async () => [await count("#bar-chart .plot-content .chart-bar"), await count("#bar-chart .plot-content .chart-bar.negative")], [8, 1]);
await click("rename");
await check("title, series name and a removed bar follow", async () => [await ev(`document.querySelector('#bar-chart .chart-title').textContent`), await legend("#bar-chart"), await count("#bar-chart .plot-content .chart-bar")],
  ["Renamed", ["Older", "2026"], 7]);
const slice = () => ev(`document.querySelector('#pie-chart .chart-content .chart-pie.data0').style.clipPath`);
const was = await slice();
await click("slice");
await check("pie chart follows a changed and an added value", async () => [await slice() !== was, await count("#pie-chart .chart-content .chart-pie"), await legend("#pie-chart")], [true, 5, ["Apples", "Pears", "Plums", "Figs", "Dates"]]);
await check("scatter and bubble: a box for every value", async () => [await count("#scatter-chart .plot-content .chart-symbol"), await count("#bubble-chart .plot-content .chart-bubble")], [12, 6]);
await check("stacked area: the top line is the sum", () => ev(`(() => { const y = [...document.querySelectorAll('#stacked-area .chart-area-symbol.series1.data0, #stacked-area .chart-area-symbol.series0.data0')].filter(e => e.closest('.plot-content')).map(e => parseFloat(e.style.top)); return y[1] < y[0]; })()`), true);
await check("stacked bar is horizontal, its parts end to end", () => ev(`(() => { const c = document.querySelector('#stacked-bar'); const [a, b] = [...c.querySelectorAll('.plot-content .chart-bar.data0')].map(e => e.getBoundingClientRect()); return [c.getAttribute('data-fx').includes('horizontal'), Math.round(a.right - b.left), Math.round(a.top - b.top)]; })()`), [true, 0, 0]);
await ev(`document.querySelector('#line-chart').style.width = '500px'`); await sleep(200);
await check("a resized chart draws itself again", () => ev(`Math.round(document.querySelector('#line-chart .chart-plot-background').getBoundingClientRect().width) > 400`), true);

await click("move");
await check("shapes follow their properties", async () => [await placed("#circle"), (await placed("#rect"))[1], await drawn("#circle circle", "fill"), (await attr("#zigzag polyline", "points")).includes("210.0 50.0")],
  [[79, -1, 62, 62], 15, "rgb(0, 128, 128)", true]);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
