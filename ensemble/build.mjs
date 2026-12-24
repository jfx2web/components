// node ensemble/build.mjs [text]: one page, target/ensemble/web/ensemble.html, with every Ensemble sample that compiles
// unchanged (or only those whose path matches the regular expression). A sample that javac or TeaVM refuses is left out, and named
// in target/ensemble/left-out.txt. Heavy (javac, TeaVM): about one or two minutes for all.
import { readFileSync, writeFileSync, readdirSync, statSync, existsSync, rmSync, mkdirSync, cpSync } from "node:fs";
import { execFileSync, spawnSync } from "node:child_process";
import { join, dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const src = process.env.ENSEMBLE_SRC || "D:/user/github-mirror/openjdk/jfx/apps/samples/Ensemble8/src/samples";
const luvsfx = process.env.LUVSFX_SRC || resolve(root, "../luvsfx/src/main/java");
const out = join(root, "target/ensemble"), gen = join(out, "gen/java"), web = join(out, "web"), samples = join(gen, "ensemble/samples");
const only = new RegExp(process.argv[2] || ""), wanted = path => only.test(path);
const started = Date.now();
const all = d => readdirSync(d).flatMap(n => { const p = d + "/" + n; return statSync(p).isDirectory() ? all(p) : [p.replaceAll("\\", "/")]; });
const run = (cmd, args, options = {}) => spawnSync(cmd, args, { cwd: root, encoding: "utf8", maxBuffer: 1 << 28, shell: cmd === "mvn", ...options });

mkdirSync(out, { recursive: true });
if (!existsSync(join(root, "target/cp.txt"))) run("mvn", ["-q", "-o", "dependency:build-classpath", "-Dmdep.outputFile=target/cp.txt"], { stdio: "inherit" });
for (const d of [gen, web, join(out, "classes"), join(out, "maven")]) rmSync(d, { recursive: true, force: true });
cpSync(join(root, "src/main/java"), gen, { recursive: true });
if (existsSync(luvsfx)) cpSync(luvsfx, gen, { recursive: true });
cpSync(join(root, "ensemble/src"), gen, { recursive: true });
cpSync(join(src, "java/ensemble/samples"), samples, { recursive: true });
execFileSync("node", [join(root, "ensemble/rewrite.mjs"), samples.replaceAll("\\", "/")]);
const base = samples.replaceAll("\\", "/");
let paths = all(base).filter(f => f.endsWith("App.java")).map(f => dirname(f).replaceAll("\\", "/").slice(base.length + 1)).sort();
const leftOut = new Map();
const leave = (path, why) => { if (!leftOut.has(path)) leftOut.set(path, why); rmSync(join(samples, path), { recursive: true, force: true }); };
for (const p of paths) if (!wanted(p)) rmSync(join(samples, p), { recursive: true, force: true });
paths = paths.filter(wanted);

/** The registry: what a sample declares decides what is called on it. */
function registry() {
  const cases = [], rows = [];
  for (const path of paths.filter(p => !leftOut.has(p))) {
    const file = readdirSync(join(samples, path)).find(n => n.endsWith("App.java"));
    const text = readFileSync(join(samples, path, file), "utf8");
    const type = "ensemble.samples." + path.replaceAll("/", ".") + "." + file.slice(0, -5);
    const call = m => new RegExp(`public\\s+void\\s+${m}\\s*\\(\\s*\\)`).test(text) ? `() -> { try { a.${m}(); } catch (Exception e) { throw new RuntimeException(e); } }` : "() -> { }";
    const name = (text.match(/@sampleName\s+(.+)/) || [])[1] || file.slice(0, -8);
    cases.push(`            case "${path}" -> { var a = new ${type}(); yield new Sample(a::createContent, ${call("play")}, ${call("stop")}); }`);
    rows.push(`        {"${path}", "${name.trim().replaceAll('"', "'")}"},`);
  }
  writeFileSync(join(gen, "jfx2web/ensemble/Samples.java"), `package jfx2web.ensemble;\n\n/** Written by build.mjs. */\nfinal class Samples {\n    private Samples() {}\n\n    static final String[][] ALL = {\n${rows.join("\n")}\n    };\n\n    static Sample make(String path) {\n        return switch (path) {\n${cases.join("\n")}\n            default -> null;\n        };\n    }\n}\n`);
}

const cp = readFileSync(join(root, "target/cp.txt"), "utf8").trim().split(";").filter(j => !existsSync(luvsfx) || !/[\\/]luvsfx[\\/]/.test(j)).join(";");
const sampleOf = file => { const m = file.replaceAll("\\", "/").match(/gen\/java\/ensemble\/samples\/(.+)\/[^/]+\.java/); return m && m[1]; };
for (let round = 0; ; round++) {
  registry();
  writeFileSync(join(out, "sources.txt"), all(gen.replaceAll("\\", "/")).filter(f => f.endsWith(".java")).map(f => `"${f}"`).join("\n"));
  const javac = run("javac", ["-J-Xmx512m", "-nowarn", "--release", "21", "-proc:none", "-Xmaxerrs", "20000", "-d", join(out, "classes"), "-cp", cp, "@" + join(out, "sources.txt")]);
  if (javac.status === 0) break;
  const bad = new Map(), others = [];
  for (const m of javac.stderr.matchAll(/^(.+\.java):\d+: error: (.*)$/gm)) {
    const path = sampleOf(m[1]);
    if (path) bad.set(path, "javac: " + m[2]); else others.push(m[0]);
  }
  if (others.length || !bad.size || round > 8) { console.error(others.slice(0, 20).join("\n") || javac.stderr.slice(0, 3000)); process.exit(1); }
  for (const [path, why] of bad) leave(path, why);
}

for (let round = 0; ; round++) {
  const mvn = run("mvn", ["-q", "-o", "-f", "ensemble/pom.xml", "process-classes"], { env: { ...process.env, MAVEN_OPTS: "-Xmx1024m" } });
  const log = (mvn.stdout || "") + (mvn.stderr || "");
  writeFileSync(join(out, "teavm.log"), log);
  if (mvn.status === 0 && existsSync(join(web, "ensemble.js")) && !/\[ERROR\]/.test(log)) break;
  const bad = new Map();
  for (const error of log.split(/(?=\[ERROR\])/)) {
    const m = error.match(/ensemble\.samples\.([a-z0-9_.]+)\.[A-Z]/);
    if (m) bad.set(m[1].replaceAll(".", "/"), "TeaVM: " + error.split("\n")[0].replace("[ERROR] ", "").slice(0, 200));
  }
  const fresh = [...bad].filter(([p]) => paths.includes(p) && !leftOut.has(p));
  if (!fresh.length || round > 6) { console.error("TeaVM failed, see target/ensemble/teavm.log\n" + log.split("\n").filter(l => l.includes("ERROR")).slice(0, 15).join("\n")); process.exit(1); }
  for (const [path, why] of fresh) leave(path, why);
  registry();
  console.log("TeaVM refused " + fresh.map(f => f[0]).join(", ") + "; again without");
}

cpSync(join(src, "resources/ensemble"), join(web, "ensemble"), { recursive: true });
// the samples' own stylesheets are JavaFX CSS: written as web CSS over the copies; what has no web form is listed
const css = run("java", ["-Xmx256m", "-cp", join(out, "classes") + ";" + cp, "luvsfx.FxCssFiles", join(src, "resources/ensemble"), join(web, "ensemble")]);
writeFileSync(join(out, "css.log"), (css.stdout || "") + (css.stderr || ""));
if (css.status !== 0) console.log("stylesheets not converted, see target/ensemble/css.log");
writeFileSync(join(web, "ensemble.html"), `<!DOCTYPE html>\n<html lang="en">\n<head>\n<meta charset="utf-8">\n<title>Ensemble</title>\n<link rel="icon" href="data:,">\n</head>\n<body style="margin:0;font:13px system-ui,sans-serif">\n<script src="ensemble.js"></script>\n<script>ensemble([]);</script>\n</body>\n</html>\n`);
const built = paths.filter(p => !leftOut.has(p));
writeFileSync(join(out, "built.txt"), built.join("\n") + "\n");
writeFileSync(join(out, "left-out.txt"), [...leftOut].map(([p, why]) => p + "\t" + why).sort().join("\n") + "\n");
console.log(`built ${built.length} of ${paths.length} samples into ${join(web, "ensemble.html")} (${statSync(join(web, "ensemble.js")).size} bytes) in ${Math.round((Date.now() - started) / 1000)} s; left out: ${leftOut.size}`);
