// node ensemble/run.mjs [text]: opens every built sample in headless Chrome, records exceptions and whether anything is
// drawn, takes an 800x600 picture, and writes target/ensemble/report.html (reference.sh's picture beside it).
import { readFileSync, writeFileSync, mkdirSync, existsSync, rmSync } from "node:fs";
import { spawn } from "node:child_process";
import { join, dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { serve } from "./serve.mjs";
import { openPage } from "../demo/browser-checks/open.mjs";

const root = resolve(dirname(fileURLToPath(import.meta.url)), ".."), out = join(root, "target/ensemble"), shots = join(out, "shots");
const port = +(process.env.PORT || 9341), started = Date.now(), sleep = ms => new Promise(r => setTimeout(r, ms));
const lines = f => existsSync(join(out, f)) ? readFileSync(join(out, f), "utf8").split("\n").filter(Boolean) : [];
const paths = lines("built.txt").filter(p => new RegExp(process.argv[2] || "").test(p));
const web = await serve(join(out, "web"));
if (!process.argv[2]) rmSync(shots, { recursive: true, force: true });
mkdirSync(shots, { recursive: true });
const chrome = spawn(process.env.CHROME || "C:/Program Files/Google/Chrome/Application/chrome.exe", ["--headless=new", `--user-data-dir=${join(out, "chrome")}`,
  `--remote-debugging-port=${port}`, "--no-first-run", "--disable-gpu", "--allow-file-access-from-files", "--autoplay-policy=no-user-gesture-required", "about:blank"], { stdio: "ignore" });
for (let i = 0; i < 100; i++) { try { await fetch(`http://127.0.0.1:${port}/json/version`); break; } catch { await sleep(200); } }

async function look(path) {
  const tab = await openPage(port, "about:blank");
  const ws = new WebSocket(tab.webSocketDebuggerUrl);
  await new Promise(r => ws.onopen = r);
  let id = 0; const waiting = new Map(), errors = [];
  ws.onmessage = e => {
    const m = JSON.parse(e.data);
    if (waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); }
    if (m.method === "Runtime.exceptionThrown") errors.push(m.params.exceptionDetails?.exception?.description || m.params.exceptionDetails?.text);
    if (m.method === "Runtime.consoleAPICalled" && m.params.type === "error") errors.push(m.params.args.map(a => a.value ?? a.description).join(" "));
  };
  const send = (method, params = {}) => new Promise(r => {
    const i = ++id;
    const timer = setTimeout(() => { waiting.delete(i); r({ timeout: true }); }, 15000);
    waiting.set(i, m => { clearTimeout(timer); r(m); });
    ws.send(JSON.stringify({ id: i, method, params }));
  });
  const ev = async expression => (await send("Runtime.evaluate", { expression, returnByValue: true })).result?.result?.value;
  const picture = async () => (await send("Page.captureScreenshot", {})).result?.data;
  await send("Runtime.enable");
  await send("Page.enable");
  await send("Emulation.setDeviceMetricsOverride", { width: 800, height: 600, deviceScaleFactor: 1, mobile: false });
  await send("Page.navigate", { url: web + "/ensemble.html?sample=" + path });
  let state;
  for (let i = 0; i < 100; i++, await sleep(100)) {
    state = await ev(`document.body && (document.body.dataset.error || document.body.dataset.playing)`);
    if (state) break;
  }
  await sleep(2000);
  const failed = await ev(`document.body.dataset.error || ''`);
  const shot = await picture();
  if (shot) writeFileSync(join(shots, path.replaceAll("/", "_") + ".png"), Buffer.from(shot, "base64"));
  // empty: the same picture with the sample hidden (every window of a further stage counts as drawn)
  await ev(`(() => { const s = document.getElementById('sample'); if (s) s.style.visibility = 'hidden'; })()`);
  await sleep(100);
  const blank = await picture();
  const why = failed || errors[0] || (state === undefined ? "the page does not answer" : "");
  const status = why ? "exception" : !shot || shot === blank ? "empty" : "ok to look at";
  await send("Page.close");
  ws.close();
  return { path, status, why: String(why).split("\n")[0].slice(0, 300) };
}

const results = [];
let next = 0;
await Promise.all(Array.from({ length: 8 }, async () => {
  while (next < paths.length) {
    const path = paths[next++];
    results.push(await look(path).catch(e => ({ path, status: "exception", why: "harness: " + e.message })));
  }
}));
chrome.kill();
results.sort((a, b) => a.path.localeCompare(b.path));
const count = s => results.filter(r => r.status === s).length;
const summary = `${results.length} samples: ${count("ok to look at")} ok to look at, ${count("exception")} exception, ${count("empty")} empty; ${lines("left-out.txt").length} left out of the build`;
const esc = s => s.replaceAll("&", "&amp;").replaceAll("<", "&lt;");
const img = f => existsSync(join(out, f)) ? `<img loading="lazy" width="400" height="300" src="${f}">` : "<em>none</em>";
writeFileSync(join(out, "report.html"), `<!DOCTYPE html><meta charset="utf-8"><title>Ensemble in jfx2web</title><body style="font:13px system-ui,sans-serif">
<h1>${summary}</h1><p>Left: jfx2web in Chrome. Right: JavaFX.</p>
${results.map(r => { const n = r.path.replaceAll("/", "_") + ".png"; return `<h3><a href="web/ensemble.html?sample=${r.path}">${r.path}</a>: ${r.status}</h3><p>${esc(r.why)}</p><p style="display:flex;gap:8px;background:#ccc;padding:4px">${img("shots/" + n)}${img("reference/" + n)}</p>`; }).join("\n")}
<h2>Left out of the build</h2><pre>${esc(lines("left-out.txt").join("\n"))}</pre></body>`);
writeFileSync(join(out, "run.txt"), results.map(r => [r.status, r.path, r.why].join("\t")).join("\n") + "\n");
console.log(summary + `; ${Math.round((Date.now() - started) / 1000)} s; ${join(out, "report.html")}`);
process.exit(0);
