#!/usr/bin/env bash
# all.sh: every browser check against the built demos (mvn package first), side by side in one headless Chrome of its own.
cd "$(dirname "$0")"; web="file:///$(cd ../target/web && pwd -W)"; tmp=$(cd .. && pwd -W)/target; port=9340
"C:/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --js-flags=--expose-gc --user-data-dir="$tmp/chrome-checks" --remote-debugging-port=$port --no-first-run --disable-gpu about:blank >/dev/null 2>&1 &
pid=$(cat /proc/$!/winpid); trap 'taskkill //PID $pid //T //F >/dev/null 2>&1' EXIT
for _ in $(seq 100); do curl -s -m 1 http://127.0.0.1:$port/json/version >/dev/null && break; sleep 0.2; done
jobs=()
for c in counter:index hello:hello tasks:tasks detail:tasks controls:controls containers:containers data:data popups:popups; do
  n=${c%:*}; [ -f "../target/web/${c#*:}.html" ] || { echo "$n: page not built"; continue; }
  timeout 150 node "$n.mjs" $port "$web/${c#*:}.html" > "$tmp/check-$n.txt" 2>&1 & jobs+=($!)
done
wait "${jobs[@]}"
# fields runs by itself: it holds a button down, and a tab in the background gets no frames and only one timer a second
timeout 150 node fields.mjs $port "$web/fields.html" > "$tmp/check-fields.txt" 2>&1
for f in "$tmp"/check-*.txt; do echo "$(basename "$f" .txt): $(grep -c '^PASS' "$f") passed, $(grep -c '^FAIL' "$f") failed; $(grep -i 'errors in the page' "$f")"; grep -A1 '^FAIL' "$f"; done
[ -z "$SHOTS" ] || for p in "gallery.html gallery" "gallery.html?base=3a3f44 gallery-dark"; do set -- $p; node shot.mjs $port "$web/$1" "$SHOTS/$2.png"; done
