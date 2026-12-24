package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** The in-page window of a further stage: a title bar with a close button, dragged by the bar, above the page. */
final class StageWindow {
    private StageWindow() {}

    @JSFunctor
    interface Action extends JSObject { void run(); }

    /** A window element, not yet in the page: its first child is the title bar, its second the body. */
    @JSBody(params = {"bar", "transparent", "close"}, script = "var box = document.createElement('div'); box.className = 'jfx2web-window'; "
        + "box.style.cssText = 'position:fixed;z-index:500;display:flex;flex-direction:column;left:50%;top:50%;transform:translate(-50%,-50%);max-width:100vw;max-height:100vh'; "
        + "if (!transparent) box.style.cssText += ';background:#f4f4f4;border:1px solid #888;box-shadow:0 6px 24px rgba(0,0,0,0.35)'; "
        + "var head = document.createElement('div'); head.className = 'jfx2web-window-title'; head.style.cssText = 'display:flex;gap:8px;align-items:center;padding:2px 4px 2px 8px;background:#ddd;cursor:move;user-select:none;font:13px system-ui,sans-serif'; "
        + "var name = document.createElement('span'); name.style.flex = '1'; var cross = document.createElement('button'); cross.textContent = '\\u00d7'; cross.setAttribute('aria-label', 'Close'); "
        + "cross.onclick = function () { close(); }; head.appendChild(name); head.appendChild(cross); if (!bar) head.style.display = 'none'; "
        + "var body = document.createElement('div'); body.style.cssText = 'display:grid;overflow:auto'; box.appendChild(head); box.appendChild(body); "
        + "head.addEventListener('pointerdown', function (down) { if (down.target === cross) return; var r = box.getBoundingClientRect(); var fromX = down.clientX - r.left; var fromY = down.clientY - r.top; "
        + "var move = function (e) { box.style.transform = 'none'; box.style.left = (e.clientX - fromX) + 'px'; box.style.top = (e.clientY - fromY) + 'px'; }; "
        + "var up = function () { window.removeEventListener('pointermove', move); window.removeEventListener('pointerup', up); }; window.addEventListener('pointermove', move); window.addEventListener('pointerup', up); }); "
        + "return box;")
    static native JSObject create(boolean bar, boolean transparent, Action close);

    @JSBody(params = {"box", "id"}, script = "var d = document.createElement('div'); d.id = id; d.style.display = 'grid'; box.children[1].appendChild(d);")
    static native void host(JSObject box, String id);

    @JSBody(params = {"box", "h"}, script = "box.children[1].appendChild(h);")
    static native void adopt(JSObject box, JSObject h);

    @JSBody(params = {"box", "modal"}, script = "if (modal && !box.__shade) { var s = document.createElement('div'); s.style.cssText = 'position:fixed;inset:0;z-index:499;background:rgba(0,0,0,0.25)'; box.__shade = s; } "
        + "if (box.__shade) document.body.appendChild(box.__shade); document.body.appendChild(box);")
    static native void open(JSObject box, boolean modal);

    @JSBody(params = {"box"}, script = "if (box.__shade) box.__shade.remove(); box.remove();")
    static native void remove(JSObject box);

    @JSBody(params = {"box", "t"}, script = "box.children[0].firstChild.textContent = t || '';")
    static native void title(JSObject box, String t);

    @JSBody(params = {"box", "x", "y"}, script = "var r = box.getBoundingClientRect(); box.style.transform = 'none'; box.style.left = (isNaN(x) ? r.left : x) + 'px'; box.style.top = (isNaN(y) ? r.top : y) + 'px';")
    static native void move(JSObject box, double x, double y);

    @JSBody(params = {"box"}, script = "box.style.left = '50%'; box.style.top = '50%'; box.style.transform = 'translate(-50%,-50%)';")
    static native void center(JSObject box);

    @JSBody(params = {"box", "w", "h"}, script = "if (w > 0) box.style.width = w + 'px'; if (h > 0) box.style.height = h + 'px';")
    static native void size(JSObject box, double w, double h);

    /** Rolled up to its title bar, which brings it back. */
    @JSBody(params = {"box", "on", "bar"}, script = "var head = box.children[0]; box.children[1].style.display = on ? 'none' : 'grid'; head.style.display = on || bar ? 'flex' : 'none'; "
        + "head.ondblclick = on ? function () { box.children[1].style.display = 'grid'; head.style.display = bar ? 'flex' : 'none'; } : null;")
    static native void roll(JSObject box, boolean on, boolean bar);

    @JSBody(params = {"box", "on"}, script = "box.style.resize = on ? 'both' : 'none'; box.style.overflow = on ? 'hidden' : 'visible';")
    static native void resizable(JSObject box, boolean on);

    @JSBody(params = {"box", "o"}, script = "box.style.opacity = o;")
    static native void opacity(JSObject box, double o);

    @JSBody(params = {"box", "axis"}, script = "return box.getBoundingClientRect()[axis];")
    static native double measure(JSObject box, String axis);

    @JSBody(params = {"el", "on"}, script = "if (on) { if (el.requestFullscreen) el.requestFullscreen().catch(function () { document.dispatchEvent(new Event('fullscreenchange')); }); } else if (document.fullscreenElement) document.exitFullscreen();")
    static native void fullScreen(JSObject el, boolean on);

    /** In full screen the scene has exactly the screen, and no title bar, as in JavaFX. */
    @JSBody(params = {"box", "on"}, script = "var parts = [box.children[0], box.children[1], box.children[1].children[0]]; if (!!box.__before === on) return; "
        + "if (!on) { parts.forEach(function (part, index) { if (part) part.style.cssText = box.__before[index]; }); box.__before = null; return; } "
        + "box.__before = parts.map(function (part) { return part ? part.style.cssText : ''; }); parts[0].style.display = 'none'; "
        + "parts[1].style.cssText += ';flex:1;min-height:0;overflow:hidden;grid-template:minmax(0,1fr) / minmax(0,1fr)'; if (parts[2]) parts[2].style.cssText += ';width:100%;height:100%;grid-template:minmax(0,1fr) / minmax(0,1fr)';")
    static native void fill(JSObject box, boolean on);

    @JSBody(params = {"el", "fn"}, script = "document.addEventListener('fullscreenchange', function () { fn(); });")
    static native void onFullScreenChange(JSObject el, Action fn);

    @JSBody(params = {"el"}, script = "return document.fullscreenElement === el;")
    static native boolean isFull(JSObject el);

    @JSBody(params = {"url"}, script = "var link = document.querySelector('link[rel=icon]') || document.head.appendChild(document.createElement('link')); link.rel = 'icon'; link.href = url;")
    static native void icon(String url);
}
