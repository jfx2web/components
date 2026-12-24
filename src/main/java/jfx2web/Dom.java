package jfx2web;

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

    /** A length. The browser writes the number: Java's own way is slow where there are no 64 bit integers. */
    @JSBody(params = "length", script = "return length + 'px';")
    static native String px(double length);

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

    /** The theme's style element, first in the head so that the page's own sheets come after it. */
    @JSBody(params = {"css", "fresh"}, script = "var s = document.getElementById('luvsfx'); if (!s) { s = document.createElement('style'); s.id = 'luvsfx'; "
        + "document.head.insertBefore(s, document.head.firstChild); } if (fresh) s.textContent = css; else s.textContent += css;")
    static native void sheet(String css, boolean fresh);

    /** Adds or removes one word of a space-separated attribute; the attribute goes when no word is left. */
    @JSBody(params = {"el", "n", "w", "on"}, script = "var s = new Set((el.getAttribute(n) || '').split(' ').filter(Boolean)); "
        + "if (on) s.add(w); else s.delete(w); if (s.size) el.setAttribute(n, Array.from(s).join(' ')); else el.removeAttribute(n);")
    static native void word(JSObject el, String n, String w, boolean on);

    /** Once per page: Enter clicks the default button, Esc the cancel button, unless the key was already used. A focused button or text area keeps its Enter. */
    @JSBody(script = "if (document.__luvKeys) return; document.__luvKeys = true; document.addEventListener('keydown', function (e) { "
        + "var state = e.key === 'Enter' ? 'default' : e.key === 'Escape' ? 'cancel' : null; "
        + "if (!state || e.defaultPrevented || e.repeat || e.isComposing || e.ctrlKey || e.altKey || e.metaKey || e.shiftKey) return; "
        + "if (state === 'default' && e.target.closest && e.target.closest('button, a[href], textarea, [contenteditable]')) return; "
        + "var b = Array.from(document.querySelectorAll('button[data-fx~=' + state + ']')).find(function (x) { "
        + "return !x.disabled && x.checkVisibility({checkVisibilityCSS: true, visibilityProperty: true}); }); "
        + "if (b) { e.preventDefault(); b.click(); } });")
    static native void sceneKeys();

    /** Follows the pointer from this pointerdown until it is released, as a fraction of the box of the divider's parent. */
    @JSBody(params = {"down", "across", "at"}, script = "var handle = down.currentTarget || down.target.closest('.split-pane-divider'); var owner = handle.parentNode;"
        + "function dragged(ev) { var area = owner.getBoundingClientRect(); at(across ? (ev.clientX - area.left) / area.width : (ev.clientY - area.top) / area.height); }"
        + "function released() { handle.removeEventListener('pointermove', dragged); handle.removeEventListener('pointerup', released); handle.removeEventListener('pointercancel', released); }"
        + "handle.setPointerCapture(down.pointerId); handle.addEventListener('pointermove', dragged); handle.addEventListener('pointerup', released); handle.addEventListener('pointercancel', released);"
        + "down.preventDefault(); handle.focus();")
    static native void drag(JSObject down, boolean across, Fraction at);
}
