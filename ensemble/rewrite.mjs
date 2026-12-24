// node rewrite.mjs <folder>: turns JavaFX sources into jfx2web sources by changing only the package of what they import.
// javafx.base (javafx.beans, collections, event, util) stays as it is: jfx2web uses JavaFX's own.
import { readFileSync, writeFileSync, readdirSync, statSync } from "node:fs";
const all = d => readdirSync(d).flatMap(n => { const p = d + "/" + n; return statSync(p).isDirectory() ? all(p) : p.endsWith(".java") ? [p] : []; });
const packages = "(?:scene|stage|application|animation|geometry|concurrent|fxml|css|print|embed)(?:\\.[a-z][a-z0-9]*)*";
for (const f of all(process.argv[2])) {
  const text = readFileSync(f, "utf8");
  writeFileSync(f, text.replace(new RegExp(`\\bjavafx\\.${packages}\\.(?=[A-Z*])`, "g"), "jfx2web."));
}
