package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of layout done in Java: when to lay out, and what the browser measured. */
final class Layouts {
    private Layouts() {}

    @JSFunctor
    interface Run extends JSObject { void run(); }

    @JSBody(params = {"r"}, script = "queueMicrotask(function () { r(); });")
    static native void soon(Run r);

    /**
     * Calls back after the element's size changes, on the next frame (changing sizes inside the observer is an error).
     * One observer serves the page; an element keeps one callback per slot, so asking again replaces it.
     */
    @JSBody(params = {"el", "slot", "fn"}, script = "if (!window.__fxSizes) window.__fxSizes = new ResizeObserver(function (entries) { entries.forEach(function (entry) { "
        + "var waiting = entry.target.__fxSized; if (waiting) requestAnimationFrame(function () { Object.keys(waiting).forEach(function (key) { waiting[key](); }); }); }); }); "
        + "if (!el.__fxSized) el.__fxSized = {}; var known = !!el.__fxSized[slot]; el.__fxSized[slot] = fn; if (!known) window.__fxSizes.observe(el, {box: 'border-box'});")
    static native void onSize(JSObject el, String slot, Run fn);

    @JSBody(params = {"el"}, script = "return el.offsetWidth || 0;")
    static native double width(JSObject el);

    @JSBody(params = {"el"}, script = "return el.offsetHeight || 0;")
    static native double height(JSObject el);

    /** The width or height the element's content asks for, whatever size it has now. */
    @JSBody(params = {"el", "p"}, script = "var was = el.style[p]; el.style[p] = 'max-content'; var found = p === 'width' ? el.offsetWidth : el.offsetHeight; el.style[p] = was; return found || 0;")
    static native double natural(JSObject el, String p);
}
