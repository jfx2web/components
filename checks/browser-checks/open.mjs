// Opens a page in a browser window of its own. In a tab behind another one Chrome sends no size changes and draws no
// frames, so checks running side by side would disturb each other.
export async function openPage(port, url) {
  const base = `http://127.0.0.1:${port}/json`;
  const ws = new WebSocket((await (await fetch(`${base}/version`)).json()).webSocketDebuggerUrl);
  await new Promise(r => ws.onopen = r);
  const answer = new Promise(r => ws.onmessage = e => r(JSON.parse(e.data)));
  ws.send(JSON.stringify({ id: 1, method: "Target.createTarget", params: { url, newWindow: true } }));
  const { targetId } = (await answer).result;
  ws.close();
  return (await (await fetch(`${base}/list`)).json()).find(t => t.id === targetId);
}
