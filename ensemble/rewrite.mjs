// node rewrite.mjs <folder>: turns JavaFX sources into jfx2web sources by changing only the package of what they import.
// javafx.base (javafx.beans, collections, event, util) stays as it is: jfx2web uses JavaFX's own.
// One thing besides imports: files beside a class. A browser build has no Class.getResource, so
// X.class.getResource(n) becomes jfx2web.Resources.url(X.class, n), and new Image(X.class.getResourceAsStream(n)...)
// becomes new Image(jfx2web.Resources.address(X.class, n)...), any other stream jfx2web.Resources.stream(X.class, n).
// TeaVM's Locale has no forLanguageTag: jfx2web.Resources.locale.
import { readFileSync, writeFileSync, readdirSync, statSync } from "node:fs";
const all = d => readdirSync(d).flatMap(n => { const p = d + "/" + n; return statSync(p).isDirectory() ? all(p) : p.endsWith(".java") ? [p] : []; });
const packages = "(?:scene|stage|application|animation|geometry|concurrent|fxml|css|print|embed)(?:\\.[a-z][a-z0-9]*)*";
for (const f of all(process.argv[2])) {
  const text = readFileSync(f, "utf8");
  const owner = "((?:[\\w.]+\\.class|(?:this\\.)?getClass\\(\\)))";
  writeFileSync(f, text.replace(new RegExp(`\\bjavafx\\.${packages}\\.(?=[A-Z*])`, "g"), "jfx2web.")
    .replace(new RegExp(`new Image\\(\\s*${owner}\\s*\\.getResourceAsStream\\(`, "g"), "new Image(jfx2web.Resources.address($1, ")
    .replace(new RegExp(`${owner}\\s*\\.getResourceAsStream\\(`, "g"), "jfx2web.Resources.stream($1, ")
    .replace(new RegExp(`${owner}\\s*\\.getResource\\(`, "g"), "jfx2web.Resources.url($1, ")
    .replace(/\bLocale\.forLanguageTag\(/g, "jfx2web.Resources.locale("));
}
