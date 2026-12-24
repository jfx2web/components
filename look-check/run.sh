#!/usr/bin/env bash
# run.sh <webPageUrl or file> [javafx.css] [base]
set -euo pipefail
[ $# -ge 1 ] || { echo "usage: run.sh <webPageUrl or file> [javafx.css] [base]"; exit 2; }
here=$(cd "$(dirname "$0")" && pwd -W)
page=$1; css=${2:-}; base=${3:-}
case $page in
  http://*|https://*|file:*) ;;
  *) [ -f "$page" ] || { echo "no such page: $page"; exit 2; }
     page="file:///$(cygpath -am "$page")" ;;
esac
[ -z "$css" ] || { [ -f "$css" ] || { echo "no such stylesheet: $css"; exit 2; }; css=$(cygpath -am "$css"); }

t=$here/target
m2=$(cygpath -m "$HOME")/.m2/repository/org/openjfx
mp=""
for a in base graphics controls; do mp="$mp$m2/javafx-$a/25.0.2/javafx-$a-25.0.2-win.jar;"; done

mkdir -p "$t/classes"
if [ ! -f "$t/classes/built" ] || [ -n "$(find "$here/src" -newer "$t/classes/built" -name '*.java')" ]; then
  javac -J-Xmx512m -d "$t/classes" --module-path "$mp" --add-modules javafx.controls --add-exports javafx.controls/com.sun.javafx.scene.control=ALL-UNNAMED --add-opens javafx.controls/javafx.scene.control.skin=ALL-UNNAMED "$here"/src/lookcheck/*.java
  touch "$t/classes/built"
fi
jrun() { java -Xmx512m -Dglass.win.uiScale=1 -cp "$t/classes" --module-path "$mp" --add-modules javafx.controls --add-exports javafx.controls/com.sun.javafx.scene.control=ALL-UNNAMED --add-opens javafx.controls/javafx.scene.control.skin=ALL-UNNAMED --enable-native-access=javafx.graphics "$@"; }

# the key also covers the specimen sources, so changing a specimen redraws the references
hash=$( { [ -z "$css" ] || cat "$css"; echo "|$base|"; cat "$here"/src/lookcheck/{Specimen,Specimens,DataSpecimens,ChartSpecimens,TableSpecimens,FieldSpecimens,Reference}.java; } | sha1sum | cut -c1-12)
ref=$t/ref-$hash
[ -f "$ref/specimens.json" ] || { rm -rf "$ref"; jrun lookcheck.Reference "$ref" "$css" "$base"; }

node=/c/user/Apps/cmdtools/node-v22.23.3-win-x64/node.exe
[ -x "$node" ] || node=node
port=9353
if curl -s -m 2 "http://127.0.0.1:$port/json/version" >/dev/null; then echo "port $port is already in use; not touching that browser"; exit 1; fi
rm -rf "$t/web" "$t/out"
"C:/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --remote-debugging-port=$port \
  --user-data-dir="$t/chrome-profile" --no-first-run --no-default-browser-check --disable-gpu \
  --force-device-scale-factor=1 --force-color-profile=srgb about:blank >"$t/chrome.log" 2>&1 &
chrome=$!
winpid=$(cat /proc/$chrome/winpid)
trap 'taskkill //PID $winpid //T //F >/dev/null 2>&1 || true' EXIT
for _ in $(seq 100); do curl -s -m 1 "http://127.0.0.1:$port/json/version" >/dev/null && break; sleep 0.2; done

"$node" "$here/shoot.mjs" $port "$page" "$t/web"
jrun lookcheck.Compare "$ref" "$t/web" "$t/out"
echo "reference: $ref"
echo "report:    $t/out/index.html"
