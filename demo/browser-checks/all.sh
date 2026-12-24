#!/usr/bin/env bash
# all.sh: every browser check against the built demos (mvn package first), side by side in one headless Chrome of its own.
cd "$(dirname "$0")"; web="file:///$(cd ../target/web && pwd -W)"; tmp=$(cd .. && pwd -W)/target; port=9340
"C:/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --js-flags=--expose-gc --user-data-dir="$tmp/chrome-checks" --remote-debugging-port=$port --no-first-run --disable-gpu about:blank >/dev/null 2>&1 &
pid=$(cat /proc/$!/winpid); trap 'taskkill //PID $pid //T //F >/dev/null 2>&1' EXIT
for _ in $(seq 100); do curl -s -m 1 http://127.0.0.1:$port/json/version >/dev/null && break; sleep 0.2; done
jobs=()
for c in counter:index hello:hello tasks:tasks detail:tasks controls:controls containers:containers; do
  n=${c%:*}; [ -f "../target/web/${c#*:}.html" ] || { echo "$n: page not built"; continue; }
  timeout 60 node "$n.mjs" $port "$web/${c#*:}.html" > "$tmp/check-$n.txt" 2>&1 & jobs+=($!)
done
wait "${jobs[@]}"
# data.mjs and more.mjs need their page in front throughout (sizes are only observed there, and more.mjs answers file dialogs): each runs alone
for n in data more; do [ -f "../target/web/$n.html" ] && timeout 90 node "$n.mjs" $port "$web/$n.html" > "$tmp/check-$n.txt" 2>&1; done
for f in "$tmp"/check-*.txt; do echo "$(basename "$f" .txt): $(grep -c '^PASS' "$f") passed, $(grep -c '^FAIL' "$f") failed; $(grep -i 'errors in the page' "$f")"; grep -A1 '^FAIL' "$f"; done
[ -z "$SHOTS" ] || for p in "gallery.html gallery" "gallery.html?base=3a3f44 gallery-dark"; do set -- $p; node shot.mjs $port "$web/$1" "$SHOTS/$2.png"; done
