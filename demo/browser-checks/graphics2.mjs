// node graphics2.mjs <port> <fileUrl>: curves, area operations, strokes, clips, transforms, text, effects, images and shape animations,
// read back as pixels of a screenshot, boxes and computed styles.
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
await send("Emulation.setDeviceMetricsOverride", { width: 1000, height: 900, deviceScaleFactor: 1, mobile: false });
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
const click = async id => { await clickAt(`document.getElementById('${id}')`); await sleep(200); };
/** A screenshot, kept in the page as a canvas so that pixels can be read. */
const look = async () => {
  // a loaded machine may not have decoded the pictures yet
  await send("Runtime.evaluate", { awaitPromise: true, expression: "Promise.all([...document.images].map(i => i.decode().catch(() => 0))).then(() => new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r))))" });
  const shot = await send("Page.captureScreenshot", { format: "png" });
  await send("Runtime.evaluate", { awaitPromise: true, expression: `new Promise(r => { const i = new Image(); i.onload = () => { const c = document.createElement('canvas'); c.width = i.width; c.height = i.height; window.__shot = c.getContext('2d'); window.__shot.drawImage(i, 0, 0); r(); }; i.src = 'data:image/png;base64,${shot.result.data}'; })` });
};
const at = s => `document.getElementById('sheet').getBoundingClientRect().${s}`;
/** The colour at a point of the sheet, as of the last look(). */
const pixel = (x, y) => ev(`[...window.__shot.getImageData(Math.floor(${at("x")} + ${x}), Math.floor(${at("y")} + ${y}), 1, 1).data].slice(0, 3)`);
/** Whether each channel is within 6 of the wanted colour. */
const near = async (x, y, want) => { const got = await pixel(x, y); return got.every((v, i) => Math.abs(v - want[i]) <= 6) ? "near " + want : got.join(); };
const colour = async (what, x, y, want) => check(what, () => near(x, y, want), "near " + want);
/** Where the element of an id is on the sheet. */
const placed = id => ev(`(() => { const a = document.getElementById('sheet').getBoundingClientRect(), b = document.getElementById('${id}').getBoundingClientRect(); return [b.x - a.x, b.y - a.y, b.width, b.height].map(Math.round); })()`);
const style = (id, p) => ev(`getComputedStyle(document.getElementById('${id}')).getPropertyValue('${p}')`);
await look();
const white = [255, 255, 255], black = [0, 0, 0], red = [255, 0, 0], blue = [0, 0, 255], rosy = [188, 143, 143];

await colour("cubic curve: filled between the arc and its chord", 50, 50, rosy);
await check("cubic curve: the bounds of the curve with half the stroke", () => placed("cubic"), [9, 44, 182, 22]);
await colour("quad curve: filled, black nowhere", 290, 45, rosy);
await check("quad curve: its bounds reach the curve, not the control point", () => placed("quad"), [200, 33, 180, 23]);
await colour("union: the circle's part", 405, 40, [0, 128, 0]);
await colour("union: the rectangle's part", 465, 15, [0, 128, 0]);
await colour("subtract: a hole", 435, 40, white);
await check("union and subtract: one path, its bounds those of both", () => placed("holed"), [400, 10, 70, 60]);
await check("intersect: the lens", () => placed("lens"), [530, 14, 30, 52]);
await colour("intersect: filled inside", 545, 40, blue);
await colour("outside stroke: red outside the circle", 585, 50, red);
await colour("outside stroke: the fill inside its edge", 596, 50, [204, 204, 204]);
await check("outside stroke: bounds grow by the whole width", () => placed("stroke-2"), [580, 10, 80, 80]);
await colour("inside stroke: nothing outside", 685, 50, white);
await colour("inside stroke: red inside the edge", 695, 50, red);
await check("inside stroke: bounds are the circle's", () => placed("stroke-1"), [690, 20, 60, 60]);
await check("centred stroke: half outside", () => placed("stroke-0"), [785, 15, 70, 70]);
await colour("clip by a circle: the middle stays", 40, 130, red);
await colour("clip by a circle: the corner is cut", 13, 103, white);
await colour("clip by a circle: beyond it is cut", 90, 130, white);
await colour("clip of a pane by a polygon: inside", 140, 110, blue);
await colour("clip of a pane by a polygon: outside", 180, 150, white);

await check("rotate about (0,0): the box", () => placed("turned"), [272, 100, 57, 57]);
await check("shear", () => placed("sheared"), [360, 100, 60, 40]);
await check("scale about (0,0)", () => placed("scaled"), [450, 100, 40, 30]);
await check("rotate about the x axis: half as high, about its pivot", () => placed("tipped"), [510, 110, 40, 20]);
await check("translate then affine", () => placed("moved"), [590, 105, 20, 20]);

const text = id => ev(`(() => { const a = document.getElementById('sheet').getBoundingClientRect(), b = document.getElementById('${id}').getBoundingClientRect(); return [Math.round(b.y - a.y), Math.round(b.height)]; })()`);
const h = (await text("origin-baseline"))[1];
await check("text origin: top, centre, bottom and baseline place the line box", async () => [h >= 33 && h <= 36, (await text("origin-baseline"))[0], (await text("origin-top"))[0], Math.abs((await text("origin-center"))[0] - (200 - h / 2)) <= 1, Math.abs((await text("origin-bottom"))[0] - (200 - h)) <= 1], [true, 173, 200, true, true]);
await check("wrapping width: several right-aligned, underlined lines", () => ev(`(() => { const t = [...document.querySelectorAll('#wrapped tspan')], r = t.map(e => Math.round(+e.getAttribute('x') + e.getComputedTextLength())); return [t.length >= 3, t.every(e => e.getComputedTextLength() <= 90), Math.max(...r) - Math.min(...r) <= 1, getComputedStyle(t[0].parentNode).textDecorationLine]; })()`), [true, true, true, "underline"]);
await check("wrapped bounds are the wrapping width", async () => (await placed("wrapped"))[2], 90);
await check("gradient fill on text: a paint server", () => ev(`getComputedStyle(document.querySelector('#gradient text')).fill.startsWith('url("#')`), true);
await check("a font by its full name", () => ev(`(() => { const s = getComputedStyle(document.querySelector('#named text')); return [s.fontFamily.startsWith('Arial'), s.fontWeight, s.fontStyle]; })()`), [true, "700", "italic"]);
await check("bounds of a text never shown: logical and visual", () => ev(`(() => { const p = document.querySelector('#early').textContent.split(' '); return [+p[0] > 80, +p[1] >= 22 && +p[1] <= 23, p[2]]; })()`), [true, true, "true"]);

await colour("drop shadow: its colour, offset", 70, 360, red);
await colour("drop shadow: the node over it", 30, 330, blue);
await check("inner shadow: dark at the edge, not in the middle", async () => [(await pixel(101, 325))[0] < 200, (await pixel(125, 325))[0] > 240], [true, true]);
await colour("sepia 0.5: JavaFX's arithmetic", 195, 325, [87, 91, 137]);
await colour("glow 1: the colour plus its blur, in the middle", 265, 325, [197, 117, 39]);
await check("bloom: a bright colour grows brighter", async () => (await pixel(335, 325))[1] > 240, true);
await colour("bloom: a dark one does not", 405, 325, [40, 40, 40]);
await check("box blur: soft along x, not along y", async () => [(await pixel(445, 325))[0] > 20 && (await pixel(445, 325))[0] < 230, (await pixel(475, 298))[0]], [true, 255]);
await check("motion blur: along its angle only", async () => [(await pixel(535, 325))[0] > 20 && (await pixel(535, 325))[0] < 240, (await pixel(565, 297))[0] > 245], [true, true]);
await check("gaussian blur: soft all round", async () => [(await pixel(628, 325))[0] > 20, (await pixel(655, 297))[0] < 250], [true, true]);
await check("reflection: a fading mirror below, after the offset", async () => [(await pixel(735, 351))[0], (await pixel(735, 354))[2] > 240 && (await pixel(735, 354))[0] < 150, (await pixel(735, 385))[0] > 190, (await pixel(735, 394))[0]], [255, true, true, 255]);
await check("an effect's input is drawn first: inner then drop", async () => (await style("chain", "filter")).replace(/url\([^)]*\)/, "url").replace(/drop-shadow\(.*\)/, "drop"), "url drop");
await check("lighting: lit from the upper right, shaded on the other side", async () => { const a = await pixel(55, 415), b = await pixel(25, 445); return [a[2] > b[2], a.join() !== "28,137,244"]; }, [true, true]);
await check("point light: brighter near the light", async () => (await pixel(105, 415))[2] > (await pixel(135, 445))[2], true);
await check("perspective: the box on its four corners", async () => [await near(230, 430, [0, 128, 0]), await near(172, 402, white), await near(173, 455, white), await near(255, 402, [0, 128, 0])], ["near 0,128,0", "near 255,255,255", "near 255,255,255", "near 0,128,0"]);
await colour("blend mode: multiply", 325, 425, [78, 39, 20]);

await check("a stream's picture has its size at once", () => ev(`document.querySelector('#size').textContent`), "40x20");
await check("image view of it", async () => [await near(85, 510, red), await near(115, 510, blue)], ["near 255,0,0", "near 0,0,255"]);
await check("viewport: only the blue half, enlarged", async () => [await placed("part"), await near(145, 505, blue)], [[140, 500, 30, 30], "near 0,0,255"]);
await check("requested size keeps the ratio", async () => (await placed("sized")).slice(2), [100, 50]);
await check("written pixels are shown", async () => [await near(315, 510, [0, 200, 0]), await near(335, 510, [200, 0, 200])], ["near 0,200,0", "near 200,0,200"]);
await check("and drawn on a canvas", async () => [await near(355, 510, [0, 200, 0]), await near(375, 510, [200, 0, 200])], ["near 0,200,0", "near 200,0,200"]);

await click("half");
await look();
await colour("fill transition half way", 30, 580, [128, 0, 128]);
await colour("stroke transition half way", 70, 580, [128, 0, 128]);
await check("path transition: centre on the path, turned along it", async () => [await placed("rider"), await style("rider", "rotate")], [[295, 600, 10, 20], "90deg"]);
await check("tangent interpolator: JavaFX's Bezier", async () => (await placed("tangent"))[0], 525);
await colour("a write after showing reaches the view", 500, 560, black);
await check("pixel reader of a loaded picture", () => ev(`document.querySelector('#read').textContent`), "0 255");

console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
