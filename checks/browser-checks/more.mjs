// node more.mjs <port> <fileUrl>: tree table, editing and columns, web view, media and file choosers, with real mouse and keys.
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
const center = async expr => ev(`(() => { const b = (${expr}).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; })()`);
const mouse = (type, x, y, extra = {}) => send("Input.dispatchMouseEvent", { type, x, y, button: "left", clickCount: 1, ...extra });
const SHIFT = 8, CTRL = 2;
const clickAt = async (expr, modifiers = 0, clickCount = 1) => {
  await collect();
  const [x, y] = await center(expr);
  for (let n = 1; n <= clickCount; n++) for (const type of ["mousePressed", "mouseReleased"]) await mouse(type, x, y, { modifiers, clickCount: n });
  await sleep(80);
};
const key = async (k, vk, modifiers = 0, text) => {
  await collect();
  const e = { key: k, code: k === " " ? "Space" : k, windowsVirtualKeyCode: vk, modifiers };
  await send("Input.dispatchKeyEvent", { type: "rawKeyDown", text, ...e });
  await send("Input.dispatchKeyEvent", { type: "keyUp", ...e });
  await sleep(80);
};
const down = m => key("ArrowDown", 40, m), up = m => key("ArrowUp", 38, m), left = () => key("ArrowLeft", 37), right = () => key("ArrowRight", 39);
const home = () => key("Home", 36), end = () => key("End", 35), pageDown = () => key("PageDown", 34), pageUp = () => key("PageUp", 33);
let fails = 0, passes = 0;
const check = async (what, got, want) => {
  await sleep(60); await collect();
  const g = JSON.stringify(await got()), ok = g === JSON.stringify(want); ok ? passes++ : fails++;
  console.log((ok ? "PASS  " : "FAIL  ") + what + (ok ? "" : "\n      got  " + g + "\n      want " + JSON.stringify(want)));
};
const text = i => ev(`document.querySelector('#${i} .text').textContent`);
const press = id => clickAt(`document.querySelector('#${id}')`);
const q = sel => `document.querySelector(${JSON.stringify(sel)})`;
const el = sel => ev(`!!${q(sel)}`);
const rowsOf = id => `[...document.querySelectorAll('#${id} .table-row-cell, #${id} .tree-table-row-cell, #${id} li.list-cell')]`;
const cellsOf = id => ev(`${rowsOf(id)}.map(r => [...r.children].map(c => c.querySelector('input[type=checkbox]') ? (c.querySelector('input').checked ? '[x]' : '[ ]') : c.textContent).join('|'))`);
const cell = (id, r, c) => `${rowsOf(id)}[${r}].children[${c}]`;
const headers = id => ev(`[...document.querySelectorAll('#${id} .column-header .label')].map(e => e.textContent)`);
const header = (id, t) => `[...document.querySelectorAll('#${id} .column-header')].find(e => e.querySelector('.label').textContent === '${t}')`;
const widths = id => ev(`[...document.querySelectorAll('#${id} .column-header')].map(e => Math.round(e.getBoundingClientRect().width))`);
const type = async s => { await collect(); await send("Input.insertText", { text: s }); await sleep(60); };
const enter = () => key("Enter", 13, 0, "\r"), esc = () => key("Escape", 27);
const editor = id => ev(`(() => { const a = document.activeElement; return a && a.matches('#${id} .text-field') ? a.value : null; })()`);
const drag = async (from, toX) => {
  await collect();
  const [x, y] = await center(from);
  await mouse("mouseMoved", x, y, { buttons: 0 }); await mouse("mousePressed", x, y, { buttons: 1 });
  await mouse("mouseMoved", (x + toX) / 2, y, { buttons: 1 }); await mouse("mouseMoved", toX, y, { buttons: 1 }); await mouse("mouseReleased", toX, y, { buttons: 0 });
  await sleep(100);
};

// file dialogs without a gesture: first, before any real click gives the page one
await ev(`${q('#open-file')}.click()`);
await check("a file dialog without a user's gesture fails openly", () => text("file-out"), "refused: a file dialog opens only from the user's click or key press");

// tree table
const tree = () => ev(`${rowsOf("files")}.map(r => '  '.repeat(r.getAttribute('aria-level') - 1) + (r.dataset.fx.includes('expanded') ? '- ' : r.dataset.fx.includes('collapsed') ? '+ ' : '  ') + r.children[0].querySelector(':scope > .text').textContent)`);
const START = ["- Project", "  - src", "      Main.java", "      Util.java", "  + docs", "  + big"];
const treeRow = t => `${rowsOf("files")}.find(r => r.children[0].querySelector(':scope > .text').textContent === '${t}')`;
const arrow = t => `${treeRow(t)}.querySelector('.tree-disclosure-node')`;
await check("tree table: headers", () => headers("files"), ["Name", "Size", "Done"]);
await check("tree table: the expanded items, indented", tree, START);
await check("cells: value, number, check box", async () => (await cellsOf("files"))[2], "Main.java|40|[ ]");
await check("header and cells share the column widths", () => ev(`[...${treeRow('Main.java')}.children].map(c => Math.round(c.getBoundingClientRect().width))`), [200, 70, 60]);
await check("the TreeItem's graphic beside the arrow", () => ev(`${treeRow('docs')}.querySelector('.tree-graphic').textContent`), "*");
await check("the indent grows with the level", () => ev(`(() => { const x = t => Math.round(${rowsOf("files")}.find(r => r.children[0].querySelector(':scope > .text').textContent === t).querySelector('.arrow').getBoundingClientRect().x); return [x('src') - x('Project') > 5, x('Main.java') - x('src') > 5]; })()`), [true, true]);
await clickAt(arrow("docs"));
await check("the arrow opens without selecting", async () => [(await tree()).slice(4), await text("files-state")], [["  - docs", "      readme.txt", "  + big"], "-1 none 0"]);
await clickAt(`${treeRow('Util.java')}.children[1]`);
await check("a click selects the row", async () => [await text("files-state"), await ev(`${rowsOf("files")}.filter(r => r.dataset.fx.split(" ").includes("selected")).length`)], ["3 Util.java 1", 1]);
await left();
await check("Left goes to the parent", () => text("files-state"), "1 src 1");
await left();
await check("Left closes", async () => (await tree()).slice(1, 3), ["  + src", "  - docs"]);
await right(); await right();
await check("Right opens, then goes to the first child", () => text("files-state"), "2 Main.java 1");
await clickAt(`${treeRow('src')}.children[1]`, 0, 2);
await check("a double click on a row closes it", async () => (await tree())[1], "  + src");
await clickAt(`${treeRow('src')}.children[1]`, 0, 2);
await clickAt(arrow("docs"));
await check("back to the start", tree, START);
await clickAt(header("files", "Size"));
await check("sorting orders every item's children", tree, ["- Project", "  + docs", "  - src", "      Util.java", "      Main.java", "  + big"]);
await clickAt(header("files", "Size"));
await check("descending", async () => (await tree()).slice(0, 3), ["- Project", "  + big", "  - src"]);
await clickAt(header("files", "Size"));
await check("unsorted: the order stays, the mark goes", () => ev(`${header("files", "Size")}.getAttribute('data-fx') || '-'`), "-");
await clickAt(arrow("big"));
await check("5,000 children: only those in sight", async () => (await ev(`${rowsOf("files")}.length`)) < 40, true);
await clickAt(arrow("big"));
const mainCheck = `${treeRow('Main.java')}.children[2].querySelector('.check-box')`;
await clickAt(mainCheck);
await check("a check box cell writes its property, without selecting its row", async () => [await text("files-model"), await text("files-state").then(s => s.includes("Main.java"))], ["Main.java true", false]);
await clickAt(`${treeRow('Main.java')}.children[0].querySelector(':scope > .text')`, 0, 2);
await check("a double click edits a tree table cell", () => editor("files"), "Main.java");
await type("App.java"); await enter();
await check("Enter commits into the property", async () => [await text("files-model"), await editor("files"), (await tree()).includes("      App.java")], ["App.java true", null, true]);
await press("tree-second");
await check("treeColumn moves the arrows", () => ev(`${rowsOf("files")}.map(r => !!r.children[1].querySelector('.tree-disclosure-node'))[0]`), true);
await press("tree-second");

// editable table
await ev(`${q('#edit')}.scrollIntoView({block: 'center'})`);
await check("table: cells with check boxes", () => cellsOf("edit"), ["Asha|31|[ ]|a rather long note that asks for room", "Ben|25|[ ]|short", "Chen|47|[ ]|x"]);
await check("a column left at the default width is fitted to its content", async () => { const w = await widths("edit"); return [w[0], w[1], w[2], w[3] > 180 && w[3] < 300]; }, [120, 60, 50, true]);
await clickAt(`${cell("edit", 1, 0)}`, 0, 2);
await check("not editable: a double click does nothing", () => editor("edit"), null);
await check("not editable: check boxes are disabled", () => ev(`${cell("edit", 0, 2)}.querySelector('input').disabled`), true);
await press("editable");
await check("editable: enabled", () => ev(`${cell("edit", 0, 2)}.querySelector('input').disabled`), false);
await clickAt(cell("edit", 0, 0), 0, 2);
await check("double click: a focused text field with the value, onEditStart", async () => [await editor("edit"), await text("log")], ["Asha", "start 0 Asha"]);
await check("the cell is marked editing", () => ev(`${cell("edit", 0, 0)}.dataset.fx.includes('editing')`), true);
await type("Anu");
await clickAt(`document.activeElement`);
await check("a click in the field stays in the field", () => editor("edit"), "Anu");
await enter();
await check("Enter commits: property, cell, onEditCommit; the view has the focus", async () => [await text("model"), (await cellsOf("edit"))[0].split("|")[0], await text("log"), await ev(`document.activeElement.id`)], ["Anu 31 false", "Anu", "commit 0 Asha Anu", "edit"]);
await clickAt(cell("edit", 1, 0), 0, 2); await type("Zzz"); await esc();
await check("Esc cancels", async () => [(await cellsOf("edit"))[1].split("|")[0], await editor("edit"), await text("log")], ["Ben", null, "cancel 1"]);
await clickAt(cell("edit", 1, 0), 0, 2); await type("Zzz"); await clickAt(cell("edit", 2, 3));
await check("leaving the field cancels", async () => [(await cellsOf("edit"))[1].split("|")[0], await ev(`document.querySelectorAll('#edit .text-field').length`)], ["Ben", 0]);
await clickAt(cell("edit", 0, 1), 0, 2); await type("33"); await enter();
await check("a converter cell commits its type", () => text("model"), "Anu 33 false");
await clickAt(cell("edit", 0, 2) + ".querySelector('.check-box')");
await check("a ticked box writes the property", () => text("model"), "Anu 33 true");
await press("toggle-done");
await check("and follows it", async () => (await cellsOf("edit"))[0].split("|")[2], "[ ]");
await clickAt(cell("edit", 1, 3)); await enter();
await check("Enter on a row edits its first editable cell", () => editor("edit"), "Ben");
await esc(); await down(); await key("F2", 113);
await check("F2 too, after moving down", () => editor("edit"), "Chen");
await esc();
await press("edit-api");
await check("edit(row, column)", () => editor("edit"), "Chen");
await esc();

// columns
await press("hide-age");
await check("an invisible column is gone, header and cells", async () => [await headers("edit"), (await cellsOf("edit"))[1]], [["Name", "Done", "Note"], "Ben|[ ]|short"]);
await press("hide-age");
await check("and back in its place", () => headers("edit"), ["Name", "Age", "Done", "Note"]);
const nameRight = await ev(`${header("edit", "Age")}.getBoundingClientRect().right`);
await drag(header("edit", "Name"), nameRight - 5);
await check("dragging a header reorders, without sorting", async () => [await headers("edit"), (await cellsOf("edit"))[1].split("|").slice(0, 2), await ev(`${header("edit", "Name")}.getAttribute('data-fx') || '-'`), await el(".column-drag-header")], [["Age", "Name", "Done", "Note"], ["25", "Ben"], "-", false]);
await drag(header("edit", "Name"), await ev(`${header("edit", "Age")}.getBoundingClientRect().left + 3`));
await check("and back", () => headers("edit"), ["Name", "Age", "Done", "Note"]);
await clickAt(header("edit", "Name"));
await check("a plain click still sorts", () => ev(`${header("edit", "Name")}.getAttribute('data-fx')`), "ascending");
await press("constrained");
const fill = id => ev(`(() => { const v = document.querySelector('#${id} > .virtual-flow'); return [v.scrollWidth - v.clientWidth, Math.abs([...document.querySelectorAll('#${id} .column-header')].reduce((s, h) => s + h.getBoundingClientRect().width, 0) - v.clientWidth) <= 1]; })()`);
await check("constrained: the columns share the view's width", () => fill("edit"), [0, true]);
await press("wider"); await sleep(200);
await check("and follow it when it changes", () => fill("edit"), [0, true]);
const before = await widths("edit");
const [rx] = await center(`${header("edit", "Name")}.querySelector('.resize-handle')`);
await drag(`${header("edit", "Name")}.querySelector('.resize-handle')`, rx + 30);
await check("constrained drag: the next column gives what this one takes", async () => { const w = await widths("edit"); return [w[0] - before[0], w[1] - before[1], w[3] - before[3]]; }, [30, -30, 0]);

// list
await ev(`${q('#names')}.scrollIntoView({block: 'center'})`);
await check("list: no placeholder while it has items", () => ev(`getComputedStyle(${q('#names .placeholder')}).display`), "none");
await clickAt(`${rowsOf("names")}[1]`, 0, 2);
await check("double click edits a list cell", () => editor("names"), "Green");
await type("Grey"); await enter();
await check("Enter commits into the items", async () => [await text("names-model"), await editor("names")], ["Red,Grey,Blue", null]);
await down(); await enter(); await type("Black"); await enter();
await check("keyboard only: arrow, Enter, type, Enter", () => text("names-model"), "Red,Grey,Black");
await enter(); await type("no"); await esc();
await check("Esc leaves the item", () => text("names-model"), "Red,Grey,Black");
await press("clear-list");
await check("emptied: the placeholder", () => ev(`[${rowsOf("names")}.length, getComputedStyle(${q('#names .placeholder')}).display, ${q('#names .placeholder')}.textContent]`), [0, "grid", "Nothing here"]);
await press("refill-list");
await check("refilled", async () => [await cellsOf("names").then(c => c.length), await ev(`getComputedStyle(${q('#names .placeholder')}).display`)], [2, "none"]);

// web view
await ev(`${q('#web')}.scrollIntoView({block: 'center'})`);
await press("html"); await sleep(400);
await check("loadTrustedContent: loaded, title read", () => text("web-state"), "SUCCEEDED title=Inside location= cross=false");
await press("script");
await check("executeScript on its own content", () => text("web-result"), "Inside 42 42");
await ev(`window.said = []; window.addEventListener('message', m => window.said.push(m.data)); window.ownTitle = document.title`);
await press("hostile"); await sleep(500);
await check("loadContent: its scripts run, and reach nothing of this page", () => ev(`[window.said.join(), document.title === window.ownTitle, location.hash]`), ["reached: ", true, ""]);
await check("its title is known, and it is no foreign page", () => text("web-state"), "SUCCEEDED title=Hostile location= cross=false");
await press("script");
await check("executeScript is closed too", async () => (await text("web-result")).startsWith("refused: loadContent shows its HTML closed off"), true);
await press("address");
await check("a javascript: address is refused, however it is written", async () => [(await text("web-result")).startsWith("refused: a javascript: address"), await ev(`document.title === window.ownTitle`)], [true, true]);
await press("trusted"); await sleep(500);
await check("the same HTML as the app's own reaches the page", () => ev(`[window.said[1].startsWith("reached: page"), document.title]`), [true, "taken"]);
await ev(`document.title = window.ownTitle; if (location.hash) history.replaceState(null, "", location.pathname)`);
await press("foreign"); await sleep(500);
await check("another origin: no title, said openly", async () => [await text("web-state"), await text("web-error")], ["SUCCEEDED title=null location=data:text/html,<title>Far</title>away cross=true", "the page is from another origin: the browser does not let its title, location or scripts be read"]);
await press("script");
await check("and executeScript throws", async () => (await text("web-result")).startsWith("refused: the page is from another origin"), true);

// media
await ev(`${q('#media')}.scrollIntoView({block: 'center'})`);
await sleep(300);
await check("media: ready with its duration", async () => [await text("media-state"), await text("media-events")], ["READY 2000 vol=1.0 mute=false rate=1.0", " ready"]);
await check("the view holds the player's element at its fit width", () => ev(`Math.round(${q('#media video')}.getBoundingClientRect().width)`), 200);
await press("play");
// a headless browser can take seconds to open its audio output
for (let i = 0; i < 120 && !(+(await text("media-time")) > 100); i++) await sleep(50);
await check("play", async () => [(await text("media-state")).split(" ")[0], +(await text("media-time")) > 100, await ev(`${q('#media video')}.paused`)], ["PLAYING", true, false]);
await press("pause");
const at = await text("media-time"); await sleep(300);
await check("pause holds the time", async () => [(await text("media-state")).split(" ")[0], Math.abs(+(await text("media-time")) - +at) < 100], ["PAUSED", true]);
await press("seek"); await sleep(200);
await check("seek", () => text("media-time"), "1500");
await press("stop"); await sleep(200);
await check("stop goes back to the start", async () => [(await text("media-state")).split(" ")[0], await text("media-time")], ["STOPPED", "0"]);
await press("mute"); await press("quieter"); await press("faster");
await check("mute, volume, rate reach the element", async () => [await text("media-state"), await ev(`[${q('#media video')}.muted, ${q('#media video')}.volume, ${q('#media video')}.playbackRate]`)], ["STOPPED 2000 vol=0.25 mute=true rate=2.0", [true, 0.25, 2]]);
await press("play");
for (let i = 0; i < 120 && !(await text("media-events")).includes(" end"); i++) await sleep(50);
await check("the end of media is told, without a pause event", async () => (await text("media-events")).trim(), "ready playing paused stopped playing end");
await press("media-bad"); await sleep(400);
await check("media that cannot play: HALTED and an error", async () => (await text("media-events")).startsWith("error HALTED media error"), true);

// files
const fs = await import("node:fs"), path = await import("node:path"), os = await import("node:os");
const dir = fs.mkdtempSync(path.join(os.tmpdir(), "jfx2web-files-"));
fs.mkdirSync(path.join(dir, "chosen"));
fs.writeFileSync(path.join(dir, "chosen", "a.txt"), "héllo");
fs.writeFileSync(path.join(dir, "chosen", "b.md"), "bee");
await send("Page.enable");
await send("Page.setInterceptFileChooserDialog", { enabled: true });
const choose = async (button, files) => {
  let opened; const got = new Promise(r => opened = r);
  const old = ws.onmessage;
  ws.onmessage = e => { const m = JSON.parse(e.data); if (m.method === "Page.fileChooserOpened") opened(m.params); old(e); };
  await press(button);
  const chooser = await Promise.race([got, sleep(3000).then(() => null)]);
  ws.onmessage = old;
  if (!chooser) return null;
  const accept = await ev(`${q('input.fx-file-chooser')}.accept`);
  if (files) await send("DOM.setFileInputFiles", { files, backendNodeId: chooser.backendNodeId });
  else await ev(`(() => { const i = ${q('input.fx-file-chooser')}; i.dispatchEvent(new Event('cancel')); })()`);
  await sleep(200);
  return [chooser.mode, accept];
};
await ev(`${q('#open-file')}.scrollIntoView({block: 'center'})`);
const one = await choose("open-file", [path.join(dir, "chosen", "a.txt")]);
await check("open: a dialog with the filters, the file read as text", async () => [one, await text("file-out")], [["selectSingle", ".txt,.md"], "a.txt 6 héllo"]);
await choose("open-file", null);
await check("cancel gives null", () => text("file-out"), "cancelled");
const many = await choose("open-many", [path.join(dir, "chosen", "a.txt"), path.join(dir, "chosen", "b.md")]);
await check("open many, read as bytes", async () => [many[0], await text("file-out")], ["selectMultiple", "a.txt,b.md 6 104"]);
await choose("open-folder", [path.join(dir, "chosen")]);
await check("a folder: its files with their paths", () => text("file-out"), "chosen: chosen/a.txt,chosen/b.md");
await check("no file input is left behind", () => ev(`document.querySelectorAll('input.fx-file-chooser').length`), 0);
await send("Browser.setDownloadBehavior", { behavior: "allow", downloadPath: dir });
await press("save"); await sleep(800);
await check("save downloads under the initial file name", () => fs.existsSync(path.join(dir, "saved.txt")) && fs.readFileSync(path.join(dir, "saved.txt"), "utf8"), "saved text");
fs.rmSync(dir, { recursive: true, force: true });

// the specimens for look-check, from the components' own HTML
await press("specimens"); await sleep(300);
await check("specimens: tree table, constrained, check boxes, an editing cell", () => ev(`[...document.querySelectorAll('#specimens-holder > *')].map(e => e.id)`), ["spec-tree", "spec-constrained", "spec-check", "spec-editing"]);
if (process.env.LOOKDUMP) {
  const html = id => ev(`(() => { const c = ${q('#spec-tree')}.parentNode.querySelector('#${id}').cloneNode(true); c.removeAttribute('id'); c.querySelectorAll('[id]').forEach(e => e.removeAttribute('id'));
    c.querySelectorAll('input.text-field').forEach(i => i.setAttribute('value', i.value)); c.querySelectorAll('input[type=checkbox]').forEach(i => { if (i.checked) i.setAttribute('checked', ''); }); return c.outerHTML; })()`);
  const specimen = async (name, id, extra = "") => `<div data-specimen="${name}"${extra}>${await html(id)}</div>\n`;
  const tree = await specimen("tree-table-view", "spec-tree");
  const focused = tree.replace('"tree-table-view"', '"tree-table-view-focused" data-force="focus-within"').replace(/ selected focused/, " selected").replace(/(data-fx="filled odd expanded)/, "$1 focused");
  fs.writeFileSync(process.env.LOOKDUMP + "/tree-table-view.html", tree + focused);
  fs.writeFileSync(process.env.LOOKDUMP + "/table-view-cells.html", await specimen("table-view-constrained", "spec-constrained") + await specimen("table-view-check", "spec-check") + await specimen("table-view-editing", "spec-editing"));
}
if (process.env.SHOTS) {
  await ev(`scrollTo(0, 0)`); await sleep(200);
  const shot = await send("Page.captureScreenshot", { format: "png", captureBeyondViewport: true });
  fs.writeFileSync(process.env.SHOTS + "/more.png", Buffer.from(shot.result.data, "base64"));
}
console.log("errors in the page: " + (errors.length ? errors.join("\n") : "none"));
console.log(fails ? fails + " FAILED, " + passes + " passed" : "ALL PASSED (" + passes + ")");
process.exit(0);
