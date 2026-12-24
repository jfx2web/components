// node containers.mjs <port> <fileUrl>: the layout containers of jfx2web, measured in the browser and driven with real mouse and keyboard input.
const [port, url] = process.argv.slice(2);
const sleep = ms => new Promise(r => setTimeout(r, ms));
const tab = await (await fetch(`http://127.0.0.1:${port}/json/new?${url}`, { method: "PUT" })).json();
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise(r => ws.onopen = r);
let id = 0; const waiting = new Map(); const errors = [];
ws.onmessage = e => {
  const m = JSON.parse(e.data);
  if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
  if (m.method === "Runtime.exceptionThrown") errors.push(m.params.exceptionDetails?.exception?.description || JSON.stringify(m.params.exceptionDetails).slice(0, 700));
  if (m.method === "Runtime.consoleAPICalled" && m.params.type === "error") errors.push(m.params.args.map(a => a.value ?? a.description).join(" "));
};
const send = (method, params = {}) => new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const ev = async expr => (await send("Runtime.evaluate", { expression: expr, returnByValue: true })).result?.result?.value;
await send("Runtime.enable");
await send("Emulation.setDeviceMetricsOverride", { width: 900, height: 2200, deviceScaleFactor: 1, mobile: false });
await sleep(1500);
const gc = () => ev("typeof gc === 'function' && (gc(), gc(), true)");
await gc();
const box = sel => ev(`(() => { const e = document.querySelector(${JSON.stringify(sel)}); if (!e) return null; const b = e.getBoundingClientRect();
  return { x: Math.round(b.x), y: Math.round(b.y), w: Math.round(b.width), h: Math.round(b.height), r: Math.round(b.right), b: Math.round(b.bottom) }; })()`);
const mouse = (type, x, y, buttons = 0) => send("Input.dispatchMouseEvent", { type, x, y, button: "left", buttons, clickCount: 1 });
const click = async sel => {
  const b = await box(sel), x = b.x + b.w / 2, y = b.y + b.h / 2;
  await mouse("mousePressed", x, y, 1); await mouse("mouseReleased", x, y); await sleep(80); await gc();
};
const key = async (k, vk, text) => {
  await send("Input.dispatchKeyEvent", { type: text ? "keyDown" : "rawKeyDown", key: k, code: k === " " ? "Space" : k, windowsVirtualKeyCode: vk, ...(text ? { text } : {}) });
  await send("Input.dispatchKeyEvent", { type: "keyUp", key: k, code: k === " " ? "Space" : k, windowsVirtualKeyCode: vk });
  await sleep(80); await gc();
};
let fails = 0, passes = 0;
const check = (what, ok, got) => {
  if (ok) passes++; else fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got " + JSON.stringify(got)));
};
const near = (a, b, tol = 2) => Math.abs(a - b) <= tol;

// BorderPane
let p = await box("#border"), t = await box("#b-top"), bt = await box("#b-bottom"), l = await box("#b-left"), r = await box("#b-right"), c = await box("#b-center");
check("BorderPane has its pref size", p.w === 600 && p.h === 200, p);
check("top and bottom span the width", near(t.w, p.w) && near(bt.w, p.w) && near(t.y, p.y) && near(bt.b, p.b), { t, bt });
check("center fills what the four others leave", near(c.x, l.r) && near(c.r, r.x) && near(c.y, t.b) && near(c.b, bt.y) && c.h > 100 && c.w > 400, { l, r, c, t, bt });
check("left has its pref width and the full middle height", l.w === 80 && near(l.h, c.h), { l, c });
let s = await box("#b-center > .label");
check("the label of a center StackPane is centred", near(s.x + s.w / 2, c.x + c.w / 2) && near(s.y + s.h / 2, c.y + c.h / 2), { s, c });
// GridPane
let g = await box("#grid"), gn = await box("#g-name"), gf = await box("#g-field"), ok = await box("#g-ok"), sp = await box("#g-span");
check("GridPane: hgap, padding, hgrow column takes the rest", near(gf.x, gn.r + 10) && near(gn.x, g.x + 9) && near(gf.r, g.r - 9) && gf.w > 250, { g, gn, gf });
check("GridPane: vgap and right halignment", near(ok.r, gf.r) && ok.y >= gf.b + 4, { ok, gf });
check("GridPane: column span", near(sp.x, gn.x) && near(sp.r, gf.r), { sp, gn, gf });
// StackPane
let st = await box("#stack"), m = await box("#s-middle"), co = await box("#s-corner");
check("StackPane centres a button without stretching it", near(m.x + m.w / 2, st.x + st.w / 2) && near(m.y + m.h / 2, st.y + st.h / 2) && m.w < 100, { st, m });
check("StackPane alignment and margin per child", near(co.r, st.r - 5) && near(co.b, st.b - 5), { st, co });
// FlowPane, TilePane
let fl = await box("#flow"), f1 = await box("#f1"), f2 = await box("#f2"), f6 = await box("#f6");
check("FlowPane wraps within its max width, with its gaps", fl.w <= 200 && near(f2.x, f1.r + 5) && f6.y > f1.b && f1.w >= 70, { fl, f1, f2, f6 });
let t0 = await box("#t0"), t1 = await box("#t1"), t3 = await box("#t3");
let tw = await ev(`getComputedStyle(document.querySelector('#tile')).gridTemplateColumns.split(' ').map(parseFloat)`);
check("TilePane: three equal columns as wide as the widest child, then the next row", tw.length === 3 && near(tw[0], tw[1]) && near(tw[1], tw[2]) && near(tw[0], t1.w, 2) && near(t3.x + t3.w / 2, t0.x + t0.w / 2) && t3.y > t0.b, { tw, t0, t1, t3 });
// AnchorPane
let an = await box("#anchor"), ac = await box("#a-across"), lo = await box("#a-low");
check("AnchorPane: a field stretched between two anchors", near(ac.x, an.x + 11) && near(ac.r, an.r - 21) && near(ac.y, an.y + 11), { an, ac });
check("AnchorPane: a button held to the bottom right", near(lo.r, an.r - 6) && near(lo.b, an.b - 6) && lo.w < 120, { an, lo });
// ScrollPane
let sc = await ev(`(() => { const v = document.querySelector('#scroll > .viewport'), c = document.querySelector('#scroll-content'); v.scrollTop = 50;
  return { h: v.clientHeight, sh: v.scrollHeight, top: v.scrollTop, vw: v.clientWidth, cw: Math.round(c.getBoundingClientRect().width), o: getComputedStyle(v).overflowY }; })()`);
check("ScrollPane scrolls and fits the content to its width", sc.h <= 100 && sc.sh > 300 && sc.top === 50 && near(sc.cw, sc.vw) && sc.o === "auto", sc);
// SplitPane
const split = async () => [await box("#split"), await box("#split .split-pane-divider"), await ev(`[...document.querySelectorAll('#split > div:not(.split-pane-divider)')].map(e => Math.round(e.getBoundingClientRect().width))`)];
let [sb, d, w] = await split();
check("SplitPane: two equal items around a divider", w.length === 2 && near(w[0], w[1]) && near(w[0] + w[1] + d.w, sb.w, 3) && d.h > 90, { sb, d, w });
let y = d.y + d.h / 2;
await mouse("mouseMoved", d.x + d.w / 2, y); await mouse("mousePressed", d.x + d.w / 2, y, 1);
await mouse("mouseMoved", sb.x + 300, y, 1); await gc(); await mouse("mouseMoved", sb.x + 150, y, 1); await mouse("mouseReleased", sb.x + 150, y); await sleep(100);
[sb, d, w] = await split();
check("dragging the divider resizes the items", near(d.x + d.w / 2, sb.x + 150, 5) && near(w[0], 147, 6), { d, w, sb });
await mouse("mouseMoved", sb.x + 400, y);
check("after release the divider stays", (await box("#split .split-pane-divider")).x === d.x, d);
await ev("document.querySelector('#split .split-pane-divider').focus()");
await key("ArrowRight", 39); await key("ArrowRight", 39);
let [, d2] = await split();
check("arrow keys move the divider", near(d2.x - d.x, 24, 4), { d, d2 });
// TabPane
const tabState = () => ev(`JSON.stringify({ tabs: [...document.querySelectorAll('#tabs .headers-region > .tab')].map(t => (t.dataset.fx.includes('selected') ? '>' : '') + t.querySelector('.tab-label').textContent),
  shown: [...document.querySelectorAll('#tabs > .tab-content-area')].filter(a => getComputedStyle(a).display !== 'none').map(a => a.textContent),
  focus: document.activeElement.closest('.headers-region > .tab')?.querySelector('.tab-label').textContent ?? '', status: document.querySelector('#status').textContent })`);
const tabIs = async (what, tabs, shown, focus, status) => { const got = await tabState(), want = JSON.stringify({ tabs, shown, focus, status }); check(what, got === want, got); };
const head = n => `#tabs .headers-region > .tab:nth-child(${n})`;
let ts = await box("#tabs"), tf = await box("#tab-field");
check("the content of the first tab fills the width", near(tf.w, ts.w) && ts.h === 150, { ts, tf });
await ev(`(() => { const i = document.querySelector('#tab-field'); i.value = 'kept'; i.dispatchEvent(new Event('input', {bubbles: true})); })()`);
await click(head(2) + " .tab-label");
await tabIs("a click selects a tab", ["First", ">Second", "Locked", "Third"], ["second content"], "Second", "tab Second");
await key("ArrowRight", 39);
await tabIs("ArrowRight skips the disabled tab", ["First", "Second", "Locked", ">Third"], ["third content"], "Third", "tab Third");
await key("Home", 36);
await tabIs("Home selects the first", [">First", "Second", "Locked", "Third"], [""], "First", "tab First");
check("content survives a switch of tabs", await ev("document.querySelector('#tab-field').value") === "kept", null);
await click(head(3) + " .tab-label");
check("a disabled tab is not selected", (await tabState()).includes('">First"'), await tabState());
await click(head(2) + " .tab-label");
await click(head(2) + " .tab-close-button");
await tabIs("the close button of the selected tab closes it and calls onClosed", ["First", ">Locked", "Third"].map(x => x), ["never"], "", "closed Second");
await click(head(3) + " .tab-label");
await tabIs("selection goes on after a close", ["First", "Locked", ">Third"], ["third content"], "Third", "tab Third");
// TitledPane and Accordion
const open = sel => ev(`(() => { const p = document.querySelector('${sel}'), c = p.querySelector(':scope > .content'); return p.dataset.fx + ' ' + (c.getBoundingClientRect().height > 0); })()`);
check("TitledPane starts expanded", await open("#titled") === "expanded true", await open("#titled"));
await click("#titled > .title");
check("a click on the title collapses it", await open("#titled") === "collapsed false", await open("#titled"));
await key("Enter", 13, "\r");
check("Enter on the title expands it", await open("#titled") === "expanded true", await open("#titled"));
await key(" ", 32, " ");
check("Space on the title collapses it", await open("#titled") === "collapsed false", await open("#titled"));
const acc = async () => [await open("#acc1"), await open("#acc2"), await open("#acc3")].map(x => x.startsWith("expanded") ? 1 : 0).join("");
check("Accordion starts closed", await acc() === "000", await acc());
await click("#acc2 > .title");
check("a click opens one pane", await acc() === "010", await acc());
await click("#acc3 > .title");
check("opening another closes it", await acc() === "001", await acc());
await click("#acc3 > .title");
check("the open one can be closed", await acc() === "000", await acc());
check("first pane has first-titled-pane", await ev("document.querySelector('#acc1').classList.contains('first-titled-pane') && !document.querySelector('#acc2').classList.contains('first-titled-pane')"), null);
// changes after the scene is shown
await click("#change");
g = await box("#grid"); ok = await box("#g-ok"); gn = await box("#g-name");
check("GridPane follows a changed column index", ok.x < gn.x + 40 && ok.r <= gn.r + 30, { ok, gn });
l = await box("#b-left"); c = await box("#b-center"); p = await box("#border");
check("removing left gives its room to the center", l === null && near(c.x, p.x + 1, 2), { c, p });
[sb, d, w] = await split();
const widths = await ev(`[...document.querySelectorAll('#split > div:not(.split-pane-divider)')].map(e => e.textContent)`);
check("an item added to SplitPane brings a divider", widths.join() === "one,two,three" && await ev("document.querySelectorAll('#split > .split-pane-divider').length") === 2 && w.every(x => x > 50), { w, widths });
t0 = await box("#t0"); t1 = await box("#t1");
check("TilePane with a prefTileWidth", near(t1.x + t1.w / 2 - (t0.x + t0.w / 2), 154), { t0, t1 });
check("ALL_TABS shows a close button on every tab", await ev("[...document.querySelectorAll('#tabs .tab-close-button')].filter(b => getComputedStyle(b).display !== 'none').length") === 3, null);
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(passes + " passed, " + fails + " failed");
console.log(fails || errors.length ? "FAILED" : "ALL PASSED");
process.exit(0);
