package jfx2web;

import javafx.scene.paint.Color;
import javafx.scene.shape.Path;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * A series' line or area. Unlike a Path it sets no colours of its own unless the program does, so that the stylesheet's
 * rules for its style classes apply, and it is not measured: it starts at the plot's corner.
 */
public final class ChartPath extends Path {
    private final boolean line;

    public ChartPath(boolean line, String... classes) {
        this.line = line;
        getStyleClass().setAll(classes);
    }

    @Override
    protected void web_draw() {
        Dom.clear(web_host);
        var svg = Gfx.svg(web_host, "svg");
        Gfx.set(svg, "width", 1);
        Gfx.set(svg, "height", 1);
        Gfx.set(svg, "style", "display:block;overflow:visible");
        var path = Gfx.svg(svg, "path");
        var d = new StringBuilder();
        for (var element : getElements()) d.append(element.web_data()).append(' ');
        Gfx.set(path, "d", d.toString());
        if (getFill() != null) Gfx.set(path, "fill", getFill().web_svg(svg));
        else if (line) Gfx.set(path, "fill", "none");
        if (getStroke() != Color.BLACK) Gfx.set(path, "stroke", getStroke() == null ? "none" : getStroke().web_svg(svg));
        if (getStrokeWidth() != 1) Gfx.set(path, "stroke-width", getStrokeWidth());
        Gfx.set(path, "stroke-linecap", "square");
        if (!line && getFill() == null && d.length() > 0) gradient(web_host, path, d.toString());
    }

    /** The gradient a stylesheet fills an area with, over the area's bounds, cut to its shape; nothing where there is none. */
    @JSBody(params = {"host", "path", "outline"}, script = "var area = path.getBBox(), made = document.createElement('div'), right = area.x + area.width, bottom = area.y + area.height;"
        + "made.style.cssText = 'position:absolute;left:0;top:0;pointer-events:none;width:' + right + 'px;height:' + bottom + 'px;"
        + "background:var(--fx-fill-gradient, none) ' + area.x + 'px ' + area.y + 'px / ' + area.width + 'px ' + area.height + 'px no-repeat';"
        + "made.style.clipPath = 'path(\"' + outline + '\")'; host.appendChild(made);")
    private static native void gradient(JSObject host, JSObject path, String outline);
}
