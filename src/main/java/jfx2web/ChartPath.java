package jfx2web;

/**
 * A series' line or area. Unlike a Path it sets no colours of its own unless the program does, so that the stylesheet's
 * rules for its style classes apply, and it is not measured: it starts at the plot's corner.
 */
final class ChartPath extends Path {
    private final boolean line;

    ChartPath(boolean line, String... classes) {
        this.line = line;
        getStyleClass().setAll(classes);
    }

    @Override
    void draw() {
        Dom.clear(host);
        var svg = Gfx.svg(host, "svg");
        Gfx.set(svg, "width", 1);
        Gfx.set(svg, "height", 1);
        Gfx.set(svg, "style", "display:block;overflow:visible");
        var path = Gfx.svg(svg, "path");
        var d = new StringBuilder();
        for (var element : getElements()) d.append(element.data()).append(' ');
        Gfx.set(path, "d", d.toString());
        if (getFill() != null) Gfx.set(path, "fill", getFill().svg(svg));
        else if (line) Gfx.set(path, "fill", "none");
        if (getStroke() != Color.BLACK) Gfx.set(path, "stroke", getStroke() == null ? "none" : getStroke().svg(svg));
        if (getStrokeWidth() != 1) Gfx.set(path, "stroke-width", getStrokeWidth());
        Gfx.set(path, "stroke-linecap", "square");
    }
}
