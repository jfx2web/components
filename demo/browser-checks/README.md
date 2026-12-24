# Browser checks for the demos

Node scripts that drive a demo page in a real Chromium over the DevTools protocol (Node 22 or later, no packages) and print PASS or FAIL per step. Each forces a garbage collection before checking, because JavaFX's bindings listen through weak references and a test that never collects can pass while the page would stop updating in daily use.

Build the demos (`mvn package` in `demo`), start a Chromium with a throwaway profile, then run a script with the port and the page:

    chrome --headless=new --js-flags=--expose-gc --user-data-dir=<temp folder> --remote-debugging-port=9340 about:blank
    node counter.mjs 9340 file:///<path to demo>/target/web/index.html
    node hello.mjs   9340 file:///<path to demo>/target/web/hello.html
    node tasks.mjs   9340 file:///<path to demo>/target/web/tasks.html
    node detail.mjs  9340 file:///<path to demo>/target/web/tasks.html
    node containers.mjs 9340 file:///<path to demo>/target/web/containers.html
    node data.mjs 9340 file:///<path to demo>/target/web/data.html
    node popups.mjs 9340 file:///<path to demo>/target/web/popups.html
    node base.mjs 9340 file:///<path to demo>/target/web/base.html
    node graphics.mjs 9340 file:///<path to demo>/target/web/graphics.html
    node more.mjs 9340 file:///<path to demo>/target/web/more.html
    node graphics2.mjs 9340 file:///<path to demo>/target/web/graphics2.html

`detail.mjs`, `containers.mjs`, `data.mjs`, `popups.mjs`, `controls.mjs` and `base.mjs` and `more.mjs` use real mouse clicks and keys (the Input domain; `data.mjs` also the wheel); the others set values and dispatch events. `all.sh` runs them all.
