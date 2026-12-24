package luvmlfx;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of events, geometry and styles ({@link Dom} has those of the bindings). */
final class Js {
    private Js() {}

    @JSBody(params = {"el", "n", "capture", "fn"}, script = "el.addEventListener(n, fn, {capture: capture, passive: false});")
    static native void listen(JSObject el, String n, boolean capture, JsListener fn);

    @JSBody(params = {"el", "n", "fn"}, script = "el.addEventListener(n, fn, {once: true});")
    static native void once(JSObject el, String n, JsListener fn);

    @JSBody(params = {"fn"}, script = "window.addEventListener('mouseup', fn, {capture: true, once: true});")
    static native void onRelease(JsListener fn);

    @JSBody(params = {"el", "other"}, script = "return el === other || (!!other && el.contains(other));")
    static native boolean contains(JSObject el, JSObject other);

    @JSBody(params = {"el", "s"}, script = "return el.matches(s);")
    static native boolean matches(JSObject el, String s);

    @JSBody(script = "return document.activeElement === document.body ? null : document.activeElement;")
    static native JSObject activeElement();

    @JSBody(params = {"el"}, script = "if (el && el.isConnected && document.activeElement !== el) el.focus();")
    static native void refocus(JSObject el);

    @JSBody(params = {"el"}, script = "return el.getBoundingClientRect();")
    static native JsRect rect(JSObject el);

    /** The element itself if it takes the focus, else the first part of it that does, else itself. */
    @JSBody(params = {"el", "on"}, script = "var f = 'input, select, textarea, button, a[href]'; var t = el.matches(f) ? el : el.querySelector(f) || el; t.tabIndex = on ? 0 : -1;")
    static native void traversable(JSObject el, boolean on);

    @JSBody(params = {"el"}, script = "if (/^(SPAN|LABEL|A)$/.test(el.tagName) && !el.style.display) el.style.display = 'inline-block';")
    static native void blockIfInline(JSObject el);

    /** Sets the declarations one by one, taking back those of the call before, so that what bindings wrote stays. */
    @JSBody(params = {"el", "css"}, script = "var t = document.createElement('i').style; t.cssText = css; (el.__luvStyle || []).forEach(function (n) { el.style.removeProperty(n); }); "
        + "el.__luvStyle = Array.from(t); el.__luvStyle.forEach(function (n) { el.style.setProperty(n, t.getPropertyValue(n), t.getPropertyPriority(n)); });")
    static native void inlineStyle(JSObject el, String css);

    @JSBody(params = {"el", "v"}, script = "var inset = !!v && v.startsWith('inset '); if (v && !inset) el.style.filter = v; else if (el.__luvFx === 'filter') el.style.removeProperty('filter'); "
        + "if (inset) el.style.boxShadow = v; else if (el.__luvFx === 'box-shadow') el.style.removeProperty('box-shadow'); el.__luvFx = !v ? null : inset ? 'box-shadow' : 'filter';")
    static native void effect(JSObject el, String v);

    /** A style sheet of a component's own, added once, first in the head so that the page's rules win over it. */
    @JSBody(params = {"id", "css"}, script = "if (document.getElementById(id)) return; var s = document.createElement('style'); s.id = id; s.textContent = css; "
        + "document.head.insertBefore(s, document.head.firstChild);")
    static native void sheetOnce(String id, String css);

    @JSBody(params = {"el", "fn"}, script = "new ResizeObserver(function () { fn(el.offsetWidth, el.offsetHeight); }).observe(el);")
    static native void observeSize(JSObject el, JsSize fn);

    @JSBody(script = "return document.body;")
    static native JSObject body();

    @JSBody(script = "return document.documentElement;")
    static native JSObject documentElement();

    @JSBody(params = {"el"}, script = "while (el.firstChild) el.removeChild(el.firstChild);")
    static native void clearChildren(JSObject el);

    @JSBody(params = {"sheet", "text"}, script = "var s = document.createElement(text ? 'style' : 'link'); if (text) s.textContent = sheet; else { s.rel = 'stylesheet'; s.href = sheet; } "
        + "s.setAttribute('data-fx-sheet', sheet); document.head.appendChild(s);")
    static native void addSheet(String sheet, boolean text);

    @JSBody(params = {"sheet"}, script = "document.querySelectorAll('[data-fx-sheet]').forEach(function (s) { if (s.getAttribute('data-fx-sheet') === sheet) s.remove(); });")
    static native void removeSheet(String sheet);
}
