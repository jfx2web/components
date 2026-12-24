package luvmlfx;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript. Expando field on elements: __luvb, the names already bound. */
final class Dom {
    private Dom() {}

    @JSBody(params = {"el", "v"}, script = "if (el.textContent !== v) el.textContent = v;")
    static native void text(JSObject el, String v);

    @JSBody(params = {"el", "p", "v"}, script = "el[p] = v;")
    static native void flag(JSObject el, String p, boolean v);

    @JSBody(params = {"el", "n", "v"}, script = "if (v === null) el.removeAttribute(n); else el.setAttribute(n, v);")
    static native void attr(JSObject el, String n, String v);

    @JSBody(params = {"el", "p", "v"}, script = "if (v === null) el.style.removeProperty(p); else el.style.setProperty(p, v);")
    static native void style(JSObject el, String p, String v);

    @JSBody(params = {"el", "v"}, script = "if (el.value !== v) el.value = v;")
    static native void value(JSObject el, String v);

    @JSBody(params = {"parent", "child", "i"}, script = "parent.insertBefore(child, parent.children[i] || null);")
    static native void insert(JSObject parent, JSObject child, int i);

    @JSBody(params = {"parent", "child"}, script = "if (child) parent.appendChild(child);")
    static native void append(JSObject parent, JSObject child);

    @JSBody(params = {"child"}, script = "if (child && child.parentNode) child.parentNode.removeChild(child);")
    static native void remove(JSObject child);

    @JSBody(params = {"el"}, script = "el.focus();")
    static native void focus(JSObject el);

    @JSBody(params = {"el"}, script = "if (el && el.scrollIntoView) el.scrollIntoView({block: 'nearest'});")
    static native void scrollIntoView(JSObject el);

    @JSBody(params = {"el"}, script = "while (el.firstChild) el.removeChild(el.firstChild);")
    static native void clear(JSObject el);

    @JSBody(params = {"el", "n"}, script = "return !!(el.__luvb && el.__luvb[n]);")
    static native boolean bound(JSObject el, String n);

    @JSBody(params = {"el", "n"}, script = "(el.__luvb || (el.__luvb = {}))[n] = true;")
    static native void markBound(JSObject el, String n);

    /** Follows the pointer from this pointerdown until it is released, as a fraction of the box of the divider's parent. */
    @JSBody(params = {"down", "across", "at"}, script = "var handle = down.currentTarget || down.target.closest('.split-pane-divider'); var owner = handle.parentNode;"
        + "function dragged(ev) { var area = owner.getBoundingClientRect(); at(across ? (ev.clientX - area.left) / area.width : (ev.clientY - area.top) / area.height); }"
        + "function released() { handle.removeEventListener('pointermove', dragged); handle.removeEventListener('pointerup', released); handle.removeEventListener('pointercancel', released); }"
        + "handle.setPointerCapture(down.pointerId); handle.addEventListener('pointermove', dragged); handle.addEventListener('pointerup', released); handle.addEventListener('pointercancel', released);"
        + "down.preventDefault(); handle.focus();")
    static native void drag(JSObject down, boolean across, Fraction at);
}
