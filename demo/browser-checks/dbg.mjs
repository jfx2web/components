// node dbg.mjs <port> <fileUrl> <js>: runs one expression in a demo page and prints the exceptions it causes.
import { openPage } from "./open.mjs";
const [port, url, js] = process.argv.slice(2);
const tab = await openPage(port, url); const ws = new WebSocket(tab.webSocketDebuggerUrl); await new Promise(r => ws.onopen = r);
let id = 0; const w = new Map();
ws.onmessage = e => { const m = JSON.parse(e.data); w.get(m.id)?.(m); if (m.method === "Runtime.exceptionThrown") console.log("EXC", (m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.stackTrace.callFrames.slice(0,22).map(f => f.functionName).join("\n   "))); if (m.method === "Runtime.consoleAPICalled") console.log("LOG", m.params.args.map(a => a.value ?? a.description).join(" ").slice(0, 1500)); };
const send = (method, params = {}) => new Promise(r => { w.set(++id, r); ws.send(JSON.stringify({ id, method, params })); });
await send("Runtime.enable"); await new Promise(r => setTimeout(r, 1500));
const v = await send("Runtime.evaluate", { expression: js, returnByValue: true, awaitPromise: true }); console.log(JSON.stringify(v.result?.result?.value ?? v.result?.exceptionDetails)); await new Promise(r => setTimeout(r, 500)); process.exit(0);
