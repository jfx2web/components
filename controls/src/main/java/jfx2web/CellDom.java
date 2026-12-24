package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of controls placed in cells. */
final class CellDom {
    private CellDom() {}

    /** A text field in a cell keeps its clicks and keys from the row and view; Esc and the loss of focus are reported. */
    @JSBody(params = {"el", "escape", "lost"}, script = "el.addEventListener('click', function (e) { e.stopPropagation(); }); "
        + "el.addEventListener('dblclick', function (e) { e.stopPropagation(); }); "
        + "el.addEventListener('keydown', function (typed) { typed.stopPropagation(); if (typed.key === 'Enter') typed.preventDefault(); if (typed.key === 'Escape') { typed.preventDefault(); escape(); } }); "
        + "el.addEventListener('blur', function () { setTimeout(lost, 0); });")
    static native void editor(JSObject el, Tick escape, Tick lost);

    @JSBody(params = {"el"}, script = "el.focus(); el.select();")
    static native void focusAll(JSObject el);

    /** A click on a control in a cell is the control's alone, as in JavaFX. */
    @JSBody(params = {"el"}, script = "if (el.fxStops) return; el.fxStops = true; el.addEventListener('click', function (e) { e.stopPropagation(); }); "
        + "el.addEventListener('dblclick', function (e) { e.stopPropagation(); });")
    static native void stopClicks(JSObject el);
}
