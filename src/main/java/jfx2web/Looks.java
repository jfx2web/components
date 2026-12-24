package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * Writes on an element what an effect and a node's transforms are in CSS. Expando fields: __jfxFx, __jfxReflect (top
 * offset, fraction), __jfxCorners, __jfxList, __jfxOrigin (where the node's own coordinates begin, from the element's corner).
 */
final class Looks {
    private Looks() {}

    /** An effect's four lines (see {@link Effect}); null takes the effect away. */
    static void effect(JSObject el, String v) {
        if (write(el, v)) Gfx.observe(el, () -> compose(el));
        compose(el);
    }

    /** The CSS transform list in the node's own coordinates, which begin at (-originX, -originY) of its element. */
    static void transforms(JSObject el, String list, double originX, double originY) {
        remember(el, list, originX, originY);
        compose(el);
    }

    /** True when the element's size now matters and is not yet watched. */
    @JSBody(params = {"el", "v"}, script = "var parts = v ? v.split('\\n') : ['', '', '', '']; var had = el.__jfxFx; "
        + "if (parts[0]) el.style.filter = parts[0]; else if (had) el.style.removeProperty('filter'); "
        + "if (parts[1]) el.style.setProperty('-webkit-box-reflect', parts[1]); else if (had) el.style.removeProperty('-webkit-box-reflect'); "
        + "el.__jfxReflect = parts[2] ? parts[2].split(',').map(Number) : null; el.__jfxFx = !!v; el.__jfxCorners = parts[3] ? parts[3].split(',').map(Number) : null; "
        + "if (!el.__jfxCorners || el.__jfxWatched) return false; el.__jfxWatched = true; return true;")
    private static native boolean write(JSObject el, String v);

    @JSBody(params = {"el", "list", "x", "y"}, script = "el.__jfxList = list; el.__jfxOrigin = [x, y];")
    private static native void remember(JSObject el, String list, double x, double y);

    /**
     * The transform property: the list moved to the node's own origin (CSS turns about the centre), and the matrix3d that
     * lays the box, with the reflections inside it, onto the four corners.
     */
    @JSBody(params = {"el"}, script = "var list = el.__jfxList || '', q = el.__jfxCorners, o = el.__jfxOrigin || [0, 0], quad = ''; "
        + "if (q && el.offsetWidth && el.offsetHeight) { var w = el.offsetWidth, h = el.offsetHeight, inside = [el]; "
        + "for (var i = 0; i < inside.length; i++) { var e = inside[i]; if (e.offsetHeight === undefined) continue; "
        + "if (e.__jfxReflect) { var top = e.getBoundingClientRect().top - el.getBoundingClientRect().top; h = Math.max(h, (e === el ? 0 : top) + e.offsetHeight * (1 + e.__jfxReflect[1]) + e.__jfxReflect[0]); } "
        + "for (var c = 0; c < e.children.length; c++) inside.push(e.children[c]); } "
        + "var x0 = q[0] - o[0], y0 = q[1] - o[1], x1 = q[2] - o[0], y1 = q[3] - o[1], x2 = q[4] - o[0], y2 = q[5] - o[1], x3 = q[6] - o[0], y3 = q[7] - o[1]; "
        + "var dx1 = x1 - x2, dx2 = x3 - x2, dy1 = y1 - y2, dy2 = y3 - y2, sx = x0 - x1 + x2 - x3, sy = y0 - y1 + y2 - y3, den = dx1 * dy2 - dx2 * dy1; "
        + "var g = den ? (sx * dy2 - dx2 * sy) / den : 0, k = den ? (dx1 * sy - sx * dy1) / den : 0; "
        + "quad = 'matrix3d(' + [(x1 - x0 + g * x1) / w, (y1 - y0 + g * y1) / w, 0, g / w, (x3 - x0 + k * x3) / h, (y3 - y0 + k * y3) / h, 0, k / h, 0, 0, 1, 0, x0, y0, 0, 1].join(',') + ')'; } "
        + "if (!list && !quad) { if (el.__jfxComposed) el.style.removeProperty('transform'); el.__jfxComposed = false; return; } el.__jfxComposed = true; "
        + "el.style.transform = 'translate(-50%,-50%) translate(' + -o[0] + 'px,' + -o[1] + 'px) ' + list + ' translate(' + o[0] + 'px,' + o[1] + 'px) ' + quad + ' translate(50%,50%)';")
    private static native void compose(JSObject el);
}
