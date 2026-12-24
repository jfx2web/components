package luvmlfx;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** As in JavaFX, a drag stays with the node it was pressed on. A release outside what was pressed is no click. */
final class MouseCapture {
    private MouseCapture() {}

    @JSBody(params = {"el"}, script = "if (el.__luvCap) return; el.__luvCap = true; el.addEventListener('pointerdown', function (down) { "
        + "var on = down.target; if (on.setPointerCapture) on.setPointerCapture(down.pointerId); "
        + "window.addEventListener('pointerup', function (up) { if (on.contains(document.elementFromPoint(up.clientX, up.clientY))) return; "
        + "function swallow(c) { c.stopPropagation(); } window.addEventListener('click', swallow, true); "
        + "setTimeout(function () { window.removeEventListener('click', swallow, true); }, 0); }, {capture: true, once: true}); });")
    static native void on(JSObject el);
}
