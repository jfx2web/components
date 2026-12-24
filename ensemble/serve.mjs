// A folder over http on a free port of this machine: as a page on a web server has it. On a file: page a browser gives no
// file's bytes to a script, so images have no size until they have arrived.
import { createServer } from "node:http";
import { readFileSync, statSync } from "node:fs";
import { extname, join, normalize } from "node:path";
const types = { ".html": "text/html", ".js": "text/javascript", ".css": "text/css", ".png": "image/png", ".jpg": "image/jpeg", ".gif": "image/gif", ".svg": "image/svg+xml", ".wav": "audio/wav", ".mp3": "audio/mpeg", ".mp4": "video/mp4" };
export function serve(folder, port = 0) {
  const server = createServer((request, answer) => {
    const file = join(folder, normalize(decodeURIComponent(new URL(request.url, "http://x").pathname)));
    try {
      if (!statSync(file).isFile()) throw new Error("not a file");
      answer.writeHead(200, { "content-type": types[extname(file).toLowerCase()] || "application/octet-stream" });
      answer.end(readFileSync(file));
    } catch {
      answer.writeHead(404).end();
    }
  });
  return new Promise(done => server.listen(port, "127.0.0.1", () => done("http://127.0.0.1:" + server.address().port)));
}
