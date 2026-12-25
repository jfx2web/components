package jfx2web;

import org.teavm.jso.JSObject;

/** What a chart is made of: absolutely placed boxes, and svg lines, paths and texts, each with JavaFX's style classes. */
public final class Draw {
    private Draw() {}

    /** JavaFX's height of one line of the default font, per pixel of its size, and the baseline below its top. */
    public static final double LINE = 1.330078, ASCENT = 1.079102;
    /** The heights JavaFX gives its title (16.8 px) and a label of 12 px. */
    public static final double TITLE = 20, TEXT = 15;

    public static JSObject box(JSObject parent, String classes, double x, double y, double width, double height) {
        var box = box(parent, classes, x, y);
        Dom.style(box, "width", width + "px");
        Dom.style(box, "height", height + "px");
        return box;
    }

    /** A box placed at a point, sized by the stylesheet. */
    static JSObject box(JSObject parent, String classes, double x, double y) {
        var box = Gfx.html(parent, "div");
        Gfx.set(box, "class", classes);
        Gfx.set(box, "style", "position:absolute;box-sizing:border-box;left:" + x + "px;top:" + y + "px");
        return box;
    }

    static JSObject canvas(JSObject parent, double width, double height) {
        var svg = Gfx.svg(parent, "svg");
        Gfx.set(svg, "width", width);
        Gfx.set(svg, "height", height);
        Gfx.set(svg, "style", "position:absolute;left:0;top:0;display:block;overflow:visible;pointer-events:none");
        return svg;
    }

    /** A path with JavaFX's defaults as presentation attributes, so that any stylesheet rule wins over them. */
    static JSObject path(JSObject svg, String classes, String d) {
        var path = Gfx.svg(svg, "path");
        Gfx.set(path, "class", classes);
        Gfx.set(path, "d", d);
        Gfx.set(path, "fill", "none");
        Gfx.set(path, "stroke", "currentColor");
        Gfx.set(path, "stroke-linecap", "square");
        return path;
    }

    static JSObject text(JSObject svg, String classes, double x, double y, String anchor, double size, String content) {
        var text = Gfx.svg(svg, "text");
        Gfx.set(text, "class", classes);
        Gfx.set(text, "x", x);
        Gfx.set(text, "y", y);
        Gfx.set(text, "text-anchor", anchor);
        Gfx.set(text, "style", "font-size:" + size + "px");
        Gfx.content(text, content);
        return text;
    }

    public static double width(String text, double size) { return Gfx.textWidth(text, size + "px \"Segoe UI\", system-ui, sans-serif"); }
}
