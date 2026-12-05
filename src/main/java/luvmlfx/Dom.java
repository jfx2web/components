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
}
