package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the column headers. */
final class ColumnDom {
    private ColumnDom() {}

    @JSBody(params = {"el"}, script = "return el.clientWidth;")
    static native double width(JSObject el);

    /** The width the element would take for its content alone. */
    @JSBody(params = {"el"}, script = "var was = el.style.width; el.style.width = 'max-content'; var w = el.getBoundingClientRect().width; el.style.width = was; return w;")
    static native double natural(JSObject el);

    /**
     * Follows a header from its pointerdown. Past a few pixels it is a column drag: a ghost of the header follows the
     * pointer, a line marks where it would land, and on release the place among the other headers is reported.
     */
    @JSBody(params = {"down", "header", "done"}, script = "var track = header.parentNode, view = header.closest('[role$=grid]'), x = down.clientX, ghost = null, line = null, place = 0;"
        + "function make(c) { var e = document.createElement('div'); e.className = c; e.style.cssText = 'position:fixed;box-sizing:border-box;pointer-events:none;z-index:10'; return view.appendChild(e); }"
        + "function moved(ev) { var dx = ev.clientX - x; if (!ghost && Math.abs(dx) < 5) return; var r = header.getBoundingClientRect();"
        + "if (!ghost) { ghost = make('column-drag-header'); line = make('column-resize-line'); header.fxDragged = true; }"
        + "ghost.style.left = (r.left + dx) + 'px'; ghost.style.top = r.top + 'px'; ghost.style.width = r.width + 'px'; ghost.style.height = r.height + 'px';"
        + "var others = Array.from(track.querySelectorAll(':scope > .column-header')).filter(function (h) { return h !== header; }), at = null; place = 0;"
        + "others.forEach(function (h) { var b = h.getBoundingClientRect(); if (ev.clientX > b.left + b.width / 2) { place++; at = b.right; } else if (at === null) at = b.left; });"
        + "line.style.left = (at === null ? r.left : at) + 'px'; line.style.top = r.top + 'px'; line.style.height = view.getBoundingClientRect().height + 'px'; line.style.width = '2px'; }"
        + "function released(ev) { header.removeEventListener('pointermove', moved); header.removeEventListener('pointerup', released); header.removeEventListener('pointercancel', released);"
        + "if (ghost) { ghost.remove(); line.remove(); if (ev.type === 'pointerup') done(place); } }"
        + "header.fxDragged = false; header.setPointerCapture(down.pointerId); header.addEventListener('pointermove', moved); header.addEventListener('pointerup', released); header.addEventListener('pointercancel', released);")
    static native void dragColumn(JSObject down, JSObject header, Fraction done);

    /** Whether the click that follows a press was the end of a drag. */
    @JSBody(params = {"el"}, script = "var d = !!el.fxDragged; el.fxDragged = false; return d;")
    static native boolean dragged(JSObject el);
}
