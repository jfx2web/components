package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * What a component does to its live element when no {@link Bind} fits: text, attributes, styles, children, focus. Drawing and
 * measuring are in {@link Gfx}.
 */
public final class Dom {
    private Dom() {}

    @JSBody(params = {"el", "v"}, script = "if (el.textContent !== v) el.textContent = v;")
    public static native void text(JSObject el, String v);

    @JSBody(params = {"el", "p", "v"}, script = "el[p] = v;")
    public static native void flag(JSObject el, String p, boolean v);

    @JSBody(params = {"el", "n", "v"}, script = "if (v === null) el.removeAttribute(n); else el.setAttribute(n, v);")
    public static native void attr(JSObject el, String n, String v);

    @JSBody(params = {"el", "p", "v"}, script = "if (v === null) el.style.removeProperty(p); else el.style.setProperty(p, v);")
    public static native void style(JSObject el, String p, String v);

    /** A length. The browser writes the number: Java's own way is slow where there are no 64 bit integers. */
    @JSBody(params = "length", script = "return length + 'px';")
    public static native String px(double length);

    @JSBody(params = {"el", "v"}, script = "if (el.value !== v) el.value = v;")
    public static native void value(JSObject el, String v);

    @JSBody(params = {"parent", "child", "i"}, script = "parent.insertBefore(child, parent.children[i] || null);")
    public static native void insert(JSObject parent, JSObject child, int i);

    @JSBody(params = {"parent", "child"}, script = "if (child) parent.appendChild(child);")
    public static native void append(JSObject parent, JSObject child);

    @JSBody(params = {"child"}, script = "if (child && child.parentNode) child.parentNode.removeChild(child);")
    public static native void remove(JSObject child);

    @JSBody(params = {"el"}, script = "el.focus();")
    public static native void focus(JSObject el);

    @JSBody(params = {"el"}, script = "if (el && el.scrollIntoView) el.scrollIntoView({block: 'nearest'});")
    public static native void scrollIntoView(JSObject el);

    @JSBody(params = {"el"}, script = "while (el.firstChild) el.removeChild(el.firstChild);")
    public static native void clear(JSObject el);

    /** True the first time it is asked with this name about this element: for what must be done once. */
    public static boolean first(JSObject el, String name) {
        if (bound(el, name)) return false;
        markBound(el, name);
        return true;
    }

    /** Expando field on elements: __luvb, the names already bound. */
    @JSBody(params = {"el", "n"}, script = "return !!(el.__luvb && el.__luvb[n]);")
    static native boolean bound(JSObject el, String n);

    @JSBody(params = {"el", "n"}, script = "(el.__luvb || (el.__luvb = {}))[n] = true;")
    static native void markBound(JSObject el, String n);

    /** The theme's style element, first in the head so that the page's own sheets come after it. */
    @JSBody(params = {"css", "fresh"}, script = "var s = document.getElementById('luvsfx'); if (!s) { s = document.createElement('style'); s.id = 'luvsfx'; "
        + "document.head.insertBefore(s, document.head.firstChild); } if (fresh) s.textContent = css; else s.textContent += css;")
    static native void sheet(String css, boolean fresh);

    /** Adds or removes one word of a space-separated attribute; the attribute goes when no word is left. */
    @JSBody(params = {"el", "n", "w", "on"}, script = "var s = new Set((el.getAttribute(n) || '').split(' ').filter(Boolean)); "
        + "if (on) s.add(w); else s.delete(w); if (s.size) el.setAttribute(n, Array.from(s).join(' ')); else el.removeAttribute(n);")
    public static native void word(JSObject el, String n, String w, boolean on);
}
