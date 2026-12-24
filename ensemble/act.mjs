// node ensemble/act.mjs [regular expression]: tries the main action of every built sample once, with real mouse and
// keyboard input in headless Chrome, and says whether the page answered as the sample's code asks. A sample without
// anything to do (a shape, a chart) is named as such; run.mjs and the eye judge those. Result: target/ensemble/act.txt
import { readFileSync, writeFileSync, mkdirSync } from "node:fs";
import { spawn } from "node:child_process";
import { join, dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { openPage } from "../demo/browser-checks/open.mjs";
import { serve } from "./serve.mjs";

const root = resolve(dirname(fileURLToPath(import.meta.url)), ".."), out = join(root, "target/ensemble"), shots = join(out, "acted");
const port = +(process.env.PORT || 9342), sleep = ms => new Promise(r => setTimeout(r, ms));
const wanted = new RegExp(process.argv[2] || "");
const paths = readFileSync(join(out, "built.txt"), "utf8").split("\n").filter(p => p && wanted.test(p));
mkdirSync(shots, { recursive: true });

// what to do: an async function of the page p; it returns true, or what went wrong
const moves = p => p.moves(400);
const has = (...texts) => async p => { for (const t of texts) if (!await p.text(t)) return "no " + t; return true; };
const each = (...all) => async p => { for (const one of all) { const r = await one(p); if (r !== true) return r; } return true; };
const click = (text, wait = 300) => async p => await p.click(text) ? (await sleep(wait), true) : "nothing to click: " + text;
const changes = act => async p => { const was = await p.picture(); const r = await act(p); if (r !== true) return r; return await p.picture() !== was || "nothing changed"; };
const js = (expression, name = expression) => async p => await p.ev(expression) ? true : "not so: " + name;
const type = text => async p => { await p.type(text); await sleep(200); return true; };
const key = (name, times = 1) => async p => { for (let i = 0; i < times; i++) await p.key(name); await sleep(250); return true; };
const at = (x, y) => async p => { await p.press(x, y); await sleep(300); return true; };
const drag = (x, y, a, b) => async p => { await p.drag(x, y, a, b); await sleep(300); return true; };
const focus = selector => async p => await p.click(null, selector) ? true : "no " + selector;
const none = "nothing to do";

const acts = {
  "animation/timeline": each(click("Start"), moves, click("Stop")),
  "charts/pie/drilldown": changes(async p => { const s = await p.ev(`(() => { const e = document.querySelector('.chart-pie'); const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; })()`); await p.press(...s); await sleep(1200); return true; }),
  "controls/accordion": each(click("String", 700), has("Hello World."), click("Control", 700), has("Press")),
  "controls/button/colorbutton": changes(async p => { await p.hover("Red"); await sleep(200); return true; }),
  "controls/button/graphicbutton": changes(focus("button")),
  "controls/button/pillbutton": changes(click("Center")),
  "controls/checkbox": changes(click("Simple checkbox")),
  "controls/choicebox": each(changes(focus(".choice-box")), changes(async p => { const s = await p.box(".choice-box"); await p.press(s[0], s[1]); await sleep(200); await p.key("ArrowDown"); await p.key("Enter"); await sleep(300); return true; })),
  "controls/colorpicker": changes(focus(".color-picker")),
  "controls/dialog": each(click("Create Alert", 600), js("!!document.querySelector('.dialog-pane')", "a dialog")),
  "controls/htmleditor": changes(click("Show the HTML below", 500)),
  "controls/hyperlink": changes(click("Hyperlink")),
  "controls/listview/horizontallistview": changes(click("Row 2")),
  "controls/listview/listviewcellfactory": changes(at(100, 40)),
  "controls/listview/simplelistview": each(changes(click("Row 2")), changes(key("ArrowDown"))),
  "controls/menu": changes(click("Options", 500)),
  "controls/pagination": each(click("3", 800), has("PAGE 3")),
  "controls/radiobutton": changes(click("Bye")),
  "controls/scrollbar": changes(async p => { const s = await p.box(".scroll-bar .thumb"); await p.drag(s[0], s[1], s[0] + 60, s[1]); await sleep(300); return true; }),
  "controls/spinner": changes(focus(".increment-arrow-button")),
  "controls/splitpane": changes(async p => { const s = await p.box(".split-pane-divider"); await p.drag(s[0], s[1], s[0] + 40, s[1]); await sleep(300); return true; }),
  "controls/tab": each(click("Longer Tab", 400), has("Closing policy for tabs:"), click("Tab 1", 400), changes(click("Add Tab", 400))),
  "controls/tablecellfactory": changes(focus(".check-box")),
  "controls/tableview": each(click("First", 400), js("document.querySelector('.table-row-cell .table-cell').textContent.trim() === 'Emma'", "sorted by first name")),
  "controls/text/searchbox": each(focus("input"), type("abc"), js("document.querySelector('input').value === 'abc'", "typed"), js("getComputedStyle(document.querySelector('.search-box .button')).visibility === 'visible'", "the clear button shows")),
  "controls/text/textfield": each(focus("input"), type("abc"), js("document.querySelector('input').value.includes('abc')", "typed")),
  "controls/text/textflow": changes(click("click me")),
  "controls/text/textformatter": each(focus("input"), changes(type("12"))),
  "controls/text/textvalidator": each(focus("input"), type("abc"), js("!!document.querySelector('.validation-error')", "marked as an error")),
  "controls/togglebutton": each(click("Dog"), js("[...document.querySelectorAll('svg text, .label')].some(e => e.textContent === 'Dog')", "names the dog")),
  "controls/toolbar/styledtoolbar": changes(click("Button 1")),
  "controls/toolbar/toolbar": changes(click("Options")),
  "controls/treetableview": changes(focus(".tree-disclosure-node")),
  "controls/treeview": changes(click("Child Node 1")),
  "controls/webview": each(focus("input"), type("x")),
  "graphics2d/bouncingballs": async p => { await p.press(264, 146); await sleep(200); return p.moves(400); },
  "graphics2d/brickbreaker": async p => { await p.press(400, 420); await sleep(3000); await p.press(400, 420); await sleep(300); return p.moves(500); },
  "graphics2d/calc": changes(at(330, 330)),
  "graphics2d/displayshelf": changes(async p => { await p.press(640, 300); await sleep(900); return true; }),
  "graphics2d/puzzle": each(changes(click("Shuffle", 1300)), changes(click("Solve", 1300))),
  "graphics2d/stopwatch": async p => { await p.press(481, 166); await sleep(300); return p.moves(500); },
  "language/changelistener": each(click("Add listener"), has("listener added")),
  "language/concurrency/service": async p => { await sleep(3500); return p.text("5000"); },
  "language/concurrency/task": async p => { await sleep(3500); return p.text("5000"); },
  "language/observablelist": changes(each(click("Add list listener"), click("Replace random integer"))),
  "language/stringbinding": each(focus("input"), changes(type("7"))),
  "layout/anchorpane": changes(click("Submit")), "layout/borderpane": changes(click("left")), "layout/gridpane": changes(click("Help")),
  "layout/hbox": each(focus("input"), changes(type("abc"))), "layout/tilepane": changes(click("button3")), "layout/vbox": changes(click("Lunch")),
  "media/audioclip": at(130, 300),
  "scenegraph/advancedstage": each(click("Create a Stage", 600), has("Close me")),
  "scenegraph/events/keyevent": each(focus("input"), changes(type("a"))),
  "scenegraph/events/keystrokemotion": each(at(400, 200), changes(type("a"))),
  "scenegraph/events/mouseevent": changes(at(500, 250)),
  "scenegraph/events/multitouch": changes(async p => { const s = await p.box("#sample .stack-pane .image-view"); await p.drag(s[0], s[1], s[0] - 50, s[1] - 40); await sleep(300); return true; }),
  "scenegraph/stage": changes(click("Create a Stage", 600)),
};
const running = /^animation|^charts\/(line\/stock|scatter\/animated)|^controls\/progressindicator|^graphics2d\/(canvas|colorfulcircles|digitalclock|gauge)/;

const base = await serve(join(out, "web"));
const chrome = spawn(process.env.CHROME || "C:/Program Files/Google/Chrome/Application/chrome.exe", ["--headless=new", `--user-data-dir=${join(out, "chrome-act")}`,
  `--remote-debugging-port=${port}`, "--no-first-run", "--disable-gpu", "--autoplay-policy=no-user-gesture-required", "about:blank"], { stdio: "ignore" });
for (let i = 0; i < 100; i++) { try { await fetch(`http://127.0.0.1:${port}/json/version`); break; } catch { await sleep(200); } }

async function attempt(path) {
  const act = acts[path] || (running.test(path) ? moves : none);
  if (act === none) return none;
  const tab = await openPage(port, "about:blank"), ws = new WebSocket(tab.webSocketDebuggerUrl);
  await new Promise(r => ws.onopen = r);
  let id = 0; const waiting = new Map(), errors = [];
  ws.onmessage = e => {
    const m = JSON.parse(e.data);
    if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
    if (m.method === "Runtime.exceptionThrown") errors.push(m.params.exceptionDetails?.exception?.description || m.params.exceptionDetails?.text);
  };
  const send = (method, params = {}) => new Promise(r => { const i = ++id; const t = setTimeout(() => { waiting.delete(i); r({}); }, 15000); waiting.set(i, m => { clearTimeout(t); r(m); }); ws.send(JSON.stringify({ id: i, method, params })); });
  const ev = async expression => (await send("Runtime.evaluate", { expression, returnByValue: true })).result?.result?.value;
  const mouse = (kind, x, y, buttons = 0) => send("Input.dispatchMouseEvent", { type: kind, x, y, button: kind === "mouseMoved" && !buttons ? "none" : "left", buttons, clickCount: kind === "mouseMoved" ? 0 : 1 });
  // the smallest shown element with exactly this text, or the first of a selector
  const place = (text, selector) => ev(`(() => { const all = [...document.querySelectorAll(${JSON.stringify(selector || "body *")})].filter(e => ${text === null ? "true" : `e.textContent.trim() === ${JSON.stringify(text)}`} && getComputedStyle(e).visibility !== 'hidden');
    for (const e of all.reverse()) { const r = e.getBoundingClientRect(); if (r.width > 0 && r.height > 0) return [r.x + r.width / 2, r.y + r.height / 2]; } return null; })()`);
  const p = {
    ev, picture: async () => (await send("Page.captureScreenshot", {})).result?.data,
    async press(x, y) { await mouse("mouseMoved", x, y); await mouse("mousePressed", x, y, 1); await sleep(40); await mouse("mouseReleased", x, y); },
    async click(text, selector) { const s = await place(text, selector); if (s) await p.press(...s); return !!s; },
    async hover(text) { const s = await place(text); if (s) await mouse("mouseMoved", ...s); },
    async drag(x, y, a, b) { await mouse("mouseMoved", x, y); await mouse("mousePressed", x, y, 1); for (let i = 1; i <= 5; i++) { await mouse("mouseMoved", x + (a - x) * i / 5, y + (b - y) * i / 5, 1); await sleep(30); } await mouse("mouseReleased", a, b); },
    box: selector => place(null, selector), text: async t => !!await place(t),
    async type(text) { for (const c of text) { await send("Input.dispatchKeyEvent", { type: "keyDown", text: c, key: c, code: /[a-z]/.test(c) ? "Key" + c.toUpperCase() : "Digit" + c, windowsVirtualKeyCode: c.toUpperCase().charCodeAt(0) }); await send("Input.dispatchKeyEvent", { type: "keyUp", key: c, windowsVirtualKeyCode: c.toUpperCase().charCodeAt(0) }); } },
    async key(name) { const code = { ArrowDown: 40, Enter: 13 }[name]; for (const type of ["rawKeyDown", "keyUp"]) await send("Input.dispatchKeyEvent", { type, key: name, code: name, windowsVirtualKeyCode: code }); },
    async moves(ms) { const a = await p.picture(); await sleep(ms); if (await p.picture() !== a) return true; await sleep(ms * 3); return await p.picture() !== a || "nothing moves"; },
  };
  await send("Runtime.enable"); await send("Page.enable");
  await send("Emulation.setDeviceMetricsOverride", { width: 800, height: 600, deviceScaleFactor: 1, mobile: false });
  await send("Page.navigate", { url: base + "/ensemble.html?sample=" + path });
  for (let i = 0; i < 100; i++, await sleep(100)) if (await ev("document.body && (document.body.dataset.error || document.body.dataset.playing)")) break;
  await sleep(500);
  let result = await act(p).catch(e => "harness: " + e.message);
  if (result === true && errors.length) result = "exception: " + String(errors[0]).split("\n")[0].slice(0, 200);
  const shot = await p.picture();
  if (shot) writeFileSync(join(shots, path.replaceAll("/", "_") + ".png"), Buffer.from(shot, "base64"));
  await send("Page.close"); ws.close();
  return result === true ? "works" : result || "not as the sample asks";
}

const results = []; let next = 0;
await Promise.all(Array.from({ length: 6 }, async () => { while (next < paths.length) { const path = paths[next++]; results.push([path, await attempt(path).catch(e => "harness: " + e.message)]); } }));
chrome.kill();
results.sort((a, b) => a[0].localeCompare(b[0]));
writeFileSync(join(out, "act.txt"), results.map(r => r[1] + "\t" + r[0]).join("\n") + "\n");
const count = s => results.filter(r => r[1] === s).length;
for (const [path, r] of results) if (r !== "works" && r !== none) console.log(path + ": " + r);
console.log(`${results.length} samples: ${count("works")} actions work, ${results.length - count("works") - count(none)} do not, ${count(none)} have nothing to do`);
process.exit(0);
