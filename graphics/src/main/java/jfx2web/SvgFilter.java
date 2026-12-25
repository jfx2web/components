package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The svg filter of one effect, in a hidden svg of the page; each change makes a new one under a new id. */
public final class SvgFilter {
    private static int ids;
    private JSObject element;
    private String id;

    /** A new filter in place of the old one; {@code wide} lets it reach outside the node's box. */
    public JSObject make(boolean wide) {
        if (element != null) Dom.remove(element);
        id = "jfx-fx" + ++ids;
        element = Gfx.svg(defs(), "filter");
        Gfx.set(element, "id", id);
        Gfx.set(element, "color-interpolation-filters", "sRGB");
        Gfx.set(element, "x", wide ? "-100%" : "0");
        Gfx.set(element, "y", wide ? "-100%" : "0");
        Gfx.set(element, "width", wide ? "300%" : "100%");
        Gfx.set(element, "height", wide ? "300%" : "100%");
        return element;
    }

    public String url() { return "url(#" + id + ")"; }

    /** A filter primitive with its attributes as name, value pairs. */
    public static JSObject primitive(JSObject parent, String tag, String... attributes) {
        var e = Gfx.svg(parent, tag);
        for (var i = 0; i < attributes.length; i += 2) Gfx.set(e, attributes[i], attributes[i + 1]);
        return e;
    }

    @JSBody(script = "var held = document.getElementById('jfx-effects'); if (!held) { held = document.createElementNS('http://www.w3.org/2000/svg', 'svg'); held.id = 'jfx-effects'; "
        + "held.setAttribute('width', '0'); held.setAttribute('height', '0'); held.style.position = 'absolute'; document.body.appendChild(held); } return held;")
    private static native JSObject defs();
}
