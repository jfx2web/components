package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the {@link HTMLEditor}: document.execCommand and the selection it works on. */
public final class EditorDom {
    private EditorDom() {}

    /** The editor's selection is remembered while the focus is in the tool bars; {@code changed} runs when it moves inside the editor. */
    @JSBody(params = {"el", "changed"}, script = "el.addEventListener('input', function () { changed(null); }); "
        + "document.addEventListener('selectionchange', function () { var s = getSelection(); "
        + "if (!s.rangeCount || !el.contains(s.anchorNode)) return; el.__range = s.getRangeAt(0).cloneRange(); changed(null); });")
    static native void follow(JSObject el, JsListener changed);

    /** Focuses the editor with its last selection. */
    @JSBody(params = {"el"}, script = "var s = getSelection(); if (document.activeElement === el && s.rangeCount && el.contains(s.anchorNode)) return; "
        + "el.focus(); if (el.__range && el.contains(el.__range.startContainer)) { s.removeAllRanges(); s.addRange(el.__range); }")
    public static native void restore(JSObject el);

    @JSBody(params = {"command", "value"}, script = "var css = command === 'foreColor' || command === 'hiliteColor'; "
        + "document.execCommand('styleWithCSS', false, css); document.execCommand(command, false, value);")
    public static native void exec(String command, String value);

    /** A page may only read the clipboard when the browser lets it. */
    @JSBody(params = {"el"}, script = "if (navigator.clipboard && navigator.clipboard.readText) navigator.clipboard.readText().then(function (t) { "
        + "el.focus(); document.execCommand('insertText', false, t); }, function () {});")
    public static native void paste(JSObject el);

    @JSBody(params = {"command"}, script = "return document.queryCommandState(command);")
    public static native boolean state(String command);

    @JSBody(params = {"command"}, script = "return String(document.queryCommandValue(command) || '');")
    public static native String value(String command);

    @JSBody(params = {"el"}, script = "return el.innerHTML;")
    static native String html(JSObject el);

    /** The body of the given HTML, parsed where nothing runs, without scripts, frames, handlers and script links. */
    @JSBody(params = {"el", "html"}, script = "var d = new DOMParser().parseFromString(html, 'text/html'); "
        + "d.querySelectorAll('script, iframe, frame, object, embed, base, meta, link').forEach(function (x) { x.remove(); }); "
        + "d.body.querySelectorAll('*').forEach(function (x) { Array.from(x.attributes).forEach(function (a) { "
        + "var v = Array.from(a.value).filter(function (c) { return c > ' '; }).join('').toLowerCase(); "
        + "if (a.name.indexOf('on') === 0 || v.indexOf('javascript:') === 0) x.removeAttribute(a.name); }); }); "
        + "el.replaceChildren.apply(el, Array.from(d.body.childNodes).map(function (n) { return document.importNode(n, true); }));")
    static native void load(JSObject el, String html);
}
