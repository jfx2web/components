package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript that popups and dialogs need: the top layer, placing, events. */
public final class PopupDom {
    private PopupDom() {}

    @JSBody(params = {"el", "type", "f"}, script = "el.addEventListener(type, f);")
    public static native void listen(JSObject el, String type, PopupListener f);

    /** Once: every press anywhere (before the pressed thing sees it), and with null a resize of the window. */
    @JSBody(params = {"f"}, script = "document.addEventListener('pointerdown', function (press) { f(press.target); }, true); window.addEventListener('resize', function () { f(null); });")
    public static native void watch(PopupListener f);

    @JSBody(params = {"e"}, script = "return e.key;")
    public static native String key(JSObject e);

    @JSBody(params = {"e"}, script = "return e.clientX;")
    public static native double x(JSObject e);

    @JSBody(params = {"e"}, script = "return e.clientY;")
    public static native double y(JSObject e);

    @JSBody(params = {"e"}, script = "e.preventDefault(); e.stopPropagation();")
    public static native void prevent(JSObject e);

    @JSBody(params = {"e"}, script = "return e.target;")
    public static native JSObject target(JSObject e);

    /** Into the scene (or the open dialog) of the owner, so that it inherits the look and is not inert, then into the top layer. */
    @JSBody(params = {"el", "owner"}, script = "var host = (owner && owner.closest('dialog, .root')) || document.querySelector('.root') || document.body;"
        + "el.setAttribute('popover', 'manual'); host.appendChild(el); el.style.position = 'fixed'; el.style.inset = 'auto'; el.style.margin = '0'; el.showPopover();")
    public static native void open(JSObject el, JSObject owner);

    @JSBody(params = {"el"}, script = "if (el.matches(':popover-open')) el.hidePopover(); el.remove();")
    public static native void close(JSObject el);

    /** At a point of the window; what would leave the window opens to the other side of the point. */
    @JSBody(params = {"el", "x", "y"}, script = "var w = el.offsetWidth, h = el.offsetHeight; if (x + w > innerWidth) x -= w; if (y + h > innerHeight) y -= h;"
        + "el.style.left = Math.max(0, x) + 'px'; el.style.top = Math.max(0, y) + 'px';")
    public static native void placeAt(JSObject el, double x, double y);

    /** Beside the anchor (TOP, BOTTOM, LEFT, RIGHT), on the opposite side if that has no room; one reading of each box. */
    @JSBody(params = {"el", "anchor", "side", "dx", "dy", "wide"}, script = "var a = anchor.getBoundingClientRect(); if (wide) el.style.minWidth = a.width + 'px';"
        + "var w = el.offsetWidth, h = el.offsetHeight, x = a.left, y = a.top;"
        + "if (side === 'BOTTOM') { y = a.bottom; if (y + h > innerHeight && a.top - h >= 0) y = a.top - h; }"
        + "if (side === 'TOP') { y = a.top - h; if (y < 0) y = a.bottom; }"
        + "if (side === 'RIGHT') { x = a.right; if (x + w > innerWidth) x = a.left - w; }"
        + "if (side === 'LEFT') { x = a.left - w; if (x < 0) x = a.right; }"
        + "x += dx; y += dy; el.style.left = Math.max(0, Math.min(x, innerWidth - w)) + 'px'; el.style.top = Math.max(0, Math.min(y, innerHeight - h)) + 'px';")
    public static native void placeBy(JSObject el, JSObject anchor, String side, double dx, double dy, boolean wide);

    @JSBody(params = {"el"}, script = "return el.offsetHeight;")
    public static native double height(JSObject el);

    /** Whether the target is inside an element the selector matches. */
    @JSBody(params = {"t", "selector"}, script = "return !!(t && t.closest && t.closest(selector));")
    public static native boolean within(JSObject t, String selector);

    /** A modal dialog element, in the scene that had the focus. */
    @JSBody(params = {"el", "from"}, script = "var host = (from && from.closest('dialog, .root')) || document.querySelector('.root') || document.body; host.appendChild(el); el.showModal();")
    public static native void modal(JSObject el, JSObject from);

    /** A dialog element that leaves the page usable. */
    @JSBody(params = {"el"}, script = "(document.querySelector('.root') || document.body).appendChild(el); el.show();")
    public static native void modeless(JSObject el);

    @JSBody(params = {"el"}, script = "el.close(); el.remove();")
    public static native void unmodal(JSObject el);

    @JSBody(params = {"el", "t"}, script = "return !!el && !!t && el.contains(t);")
    public static native boolean contains(JSObject el, JSObject t);

    /** Whether the focus is in this element, or nowhere. */
    @JSBody(params = {"el"}, script = "return el.contains(document.activeElement) || document.activeElement === document.body;")
    public static native boolean holdsFocus(JSObject el);

    @JSBody(script = "return document.activeElement === document.body ? null : document.activeElement;")
    public static native JSObject focused();

    @JSBody(params = {"el"}, script = "if (el && el.isConnected) el.focus();")
    public static native void focus(JSObject el);
}
