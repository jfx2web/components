package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the views that show rows. */
final class RowDom {
    private RowDom() {}

    /** An empty box that stands for the rows above or below the ones in the page. */
    @JSBody(params = {"tag"}, script = "var e = document.createElement(tag); e.className = 'fx-spacer'; e.setAttribute('aria-hidden', 'true'); "
        + "e.style.cssText = 'display:block;margin:0;padding:0;border:0;list-style:none'; return e;")
    static native JSObject spacer(String tag);

    /** The room below the last row, behind nothing and in nobody's way. */
    @JSBody(params = {"box"}, script = "var made = document.createElement('div'); made.className = 'fx-empty-rows'; made.setAttribute('aria-hidden', 'true'); "
        + "made.style.cssText = 'position:absolute;left:0;right:0;bottom:0;display:flex;pointer-events:none'; if (getComputedStyle(box).position === 'static') box.style.position = 'relative'; box.__fxPad = parseFloat(getComputedStyle(box).paddingTop) || 0; return made;")
    static native JSObject emptyRows(JSObject box);

    /** From the box's top, below its padding. */
    @JSBody(params = {"box", "room", "below"}, script = "room.style.top = (below + box.__fxPad) + 'px';")
    static native void emptyFrom(JSObject box, JSObject room, double below);

    /** A column's edge in the room below the rows. */
    @JSBody(params = {"into", "number", "line"}, script = "var made = document.createElement('div'); made.style.cssText = 'box-sizing:border-box;flex:0 0 auto;width:var(--fx-column-' + number + ')' "
        + "+ (line ? ';border-right:1px solid var(--fx-table-cell-border-color)' : ''); into.appendChild(made);")
    static native void columnLine(JSObject into, int number, boolean line);

    /** Puts the child at this place, touching nothing when it is there already (a move would drop the focus inside it). */
    @JSBody(params = {"parent", "child", "i"}, script = "var at = parent.children[i] || null; if (at !== child) parent.insertBefore(child, at);")
    static native void place(JSObject parent, JSObject child, int i);

    @JSBody(params = {"el"}, script = "return el.getBoundingClientRect().height;")
    static native double height(JSObject el);

    @JSBody(params = {"el"}, script = "return el.clientHeight;")
    static native double viewport(JSObject el);

    @JSBody(params = {"el"}, script = "return el.scrollTop;")
    static native double scrollTop(JSObject el);

    @JSBody(params = {"el"}, script = "return el.scrollLeft;")
    static native double scrollLeft(JSObject el);

    @JSBody(params = {"el", "v"}, script = "el.scrollTop = v;")
    static native void scrollTop(JSObject el, double v);

    /** Calls back when the element gets another size, outside the observer's own cycle. */
    @JSBody(params = {"el", "tick"}, script = "new ResizeObserver(function () { setTimeout(tick, 0); }).observe(el);")
    static native void onResize(JSObject el, Tick tick);

    /** 1 for Shift, 2 for Ctrl or Command. */
    @JSBody(params = {"e"}, script = "return (e.shiftKey ? 1 : 0) | (e.ctrlKey || e.metaKey ? 2 : 0);")
    static native int modifiers(JSObject e);

    /** Follows the pointer from this pointerdown until it is released, as the distance across in pixels. */
    @JSBody(params = {"down", "moved"}, script = "var handle = down.target, x = down.clientX;"
        + "function dragged(ev) { moved(ev.clientX - x); }"
        + "function released() { handle.removeEventListener('pointermove', dragged); handle.removeEventListener('pointerup', released); handle.removeEventListener('pointercancel', released); }"
        + "handle.setPointerCapture(down.pointerId); handle.addEventListener('pointermove', dragged); handle.addEventListener('pointerup', released); handle.addEventListener('pointercancel', released);"
        + "down.preventDefault();")
    static native void dragAcross(JSObject down, Fraction moved);
}
