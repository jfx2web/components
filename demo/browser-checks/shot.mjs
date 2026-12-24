// node shot.mjs <port> <fileUrl> <out.png> [js to run first]: a picture of a demo page.
import { openPage } from "./open.mjs";
import { writeFileSync } from "node:fs";
const [port, url, out, js] = process.argv.slice(2);
const tab = await openPage(port, url);
const ws = new WebSocket(tab.webSocketDebuggerUrl);
await new Promise(r => ws.onopen = r);
let id = 0; const waiting = new Map();
ws.onmessage = e => { const m = JSON.parse(e.data); waiting.get(m.id)?.(m); };
const send = (method, params = {}) => new Promise(r => { waiting.set(++id, r); ws.send(JSON.stringify({ id, method, params })); });
await new Promise(r => setTimeout(r, 1500));
if (js) console.log(JSON.stringify((await send("Runtime.evaluate", { expression: js, returnByValue: true })).result?.result?.value));
await send("Page.bringToFront");
await send("Emulation.setDeviceMetricsOverride", { width: 600, height: 400, deviceScaleFactor: 2, mobile: false });
writeFileSync(out, Buffer.from((await send("Page.captureScreenshot", { format: "png" })).result.data, "base64"));
process.exit(0);
