package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The canvas's 2D context. */
public final class CanvasCalls {
    private CanvasCalls() {}

    @JSBody(script = "return window.devicePixelRatio || 1;")
    public static native double density();

    @JSBody(params = {"c", "w", "h", "s"}, script = "var kept = null; if (c.width && c.height) { kept = document.createElement('canvas'); kept.width = c.width; kept.height = c.height; "
        + "kept.getContext('2d').drawImage(c, 0, 0); } c.width = Math.ceil(w * s); c.height = Math.ceil(h * s); c.style.width = w + 'px'; c.style.height = h + 'px'; "
        + "var pen = c.getContext('2d'); if (kept) pen.drawImage(kept, 0, 0); pen.setTransform(s, 0, 0, s, 0, 0);")
    public static native void resize(JSObject c, double w, double h, double s);

    @JSBody(params = {"c"}, script = "return c.getContext('2d');")
    static native JSObject context(JSObject c);

    @JSBody(params = {"g", "p", "v"}, script = "g[p] = v;")
    static native void put(JSObject g, String p, Object v);

    @JSBody(params = {"g", "p", "v"}, script = "g[p] = v;")
    static native void put(JSObject g, String p, String v);

    @JSBody(params = {"g", "p", "v"}, script = "g[p] = v;")
    static native void put(JSObject g, String p, double v);

    @JSBody(params = {"g", "v"}, script = "g[v]();")
    public static native void call(JSObject g, String v);

    @JSBody(params = {"g", "v", "a", "b"}, script = "g[v](a, b);")
    static native void call(JSObject g, String v, double a, double b);

    @JSBody(params = {"g", "v", "a", "b", "c", "d"}, script = "g[v](a, b, c, d);")
    public static native void call(JSObject g, String v, double a, double b, double c, double d);

    @JSBody(params = {"g", "a", "b", "c", "d", "e", "f"}, script = "g.bezierCurveTo(a, b, c, d, e, f);")
    static native void bezier(JSObject g, double a, double b, double c, double d, double e, double f);

    @JSBody(params = {"g", "a", "b", "c", "d", "r"}, script = "g.arcTo(a, b, c, d, r);")
    static native void arcTo(JSObject g, double a, double b, double c, double d, double r);

    @JSBody(params = {"g", "x", "y", "rx", "ry", "from", "to", "counter"}, script = "g.ellipse(x, y, Math.abs(rx), Math.abs(ry), 0, from, to, counter);")
    static native void ellipse(JSObject g, double x, double y, double rx, double ry, double from, double to, boolean counter);

    @JSBody(params = {"g", "x", "y", "w", "h", "rx", "ry"}, script = "g.roundRect(x, y, w, h, {x: rx, y: ry});")
    public static native void roundRect(JSObject g, double x, double y, double w, double h, double rx, double ry);

    @JSBody(params = {"g", "text", "x", "y", "fill"}, script = "if (fill) g.fillText(text, x, y); else g.strokeText(text, x, y);")
    public static native void text(JSObject g, String text, double x, double y, boolean fill);

    @JSBody(params = {"g", "i", "sx", "sy", "sw", "sh", "x", "y", "w", "h"}, script = "if (i.getContext || i.complete && i.naturalWidth) g.drawImage(i, sx, sy, sw, sh, x, y, w, h);")
    public static native void image(JSObject g, JSObject i, double sx, double sy, double sw, double sh, double x, double y, double w, double h);

    @JSBody(params = {"i", "p"}, script = "return i[p];")
    public static native double size(JSObject i, String p);

    @JSBody(params = {"g", "dashes"}, script = "g.setLineDash(dashes);")
    static native void dashes(JSObject g, double[] dashes);

    @JSBody(params = {"g", "a", "b", "c", "d", "e", "f", "set"}, script = "if (set) g.setTransform(a, b, c, d, e, f); else g.transform(a, b, c, d, e, f);")
    static native void transform(JSObject g, double a, double b, double c, double d, double e, double f, boolean set);
}
