package javafx.scene.paint;

import jfx2web.Gfx;
import jfx2web.Gradients;

import java.util.List;
import org.teavm.jso.JSObject;

/** Colours along a line. Proportional coordinates are shares of the bounds of what is painted. A canvas does not cycle. */
public final class LinearGradient extends Paint {
    final double startX, startY, endX, endY;
    final boolean proportional;
    final CycleMethod cycleMethod;
    final List<Stop> stops;

    public LinearGradient(double startX, double startY, double endX, double endY, boolean proportional, CycleMethod cycleMethod, Stop... stops) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.proportional = proportional;
        this.cycleMethod = cycleMethod;
        this.stops = Gradients.stops(stops);
    }


    /** As CSS, for text painted through its background; CSS has no cycle method but clamping and repeating. */
    public String web_css() {
        var angle = Math.toDegrees(Math.atan2(endX - startX, startY - endY));
        var text = (cycleMethod == CycleMethod.NO_CYCLE ? "linear-gradient(" : "repeating-linear-gradient(") + angle + "deg";
        for (var s : stops) text += ", " + s.color().web_css() + " " + s.offset() * 100 + "%";
        return text + ")";
    }
    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX() { return endX; }
    public double getEndY() { return endY; }
    public boolean isProportional() { return proportional; }
    public CycleMethod getCycleMethod() { return cycleMethod; }
    public List<Stop> getStops() { return stops; }
    @Override public boolean isOpaque() { return Gradients.opaque(stops); }

    @Override public String web_svg(JSObject svg) {
        var g = Gradients.define(svg, "linearGradient", proportional, cycleMethod, stops);
        Gfx.set(g, "x1", startX);
        Gfx.set(g, "y1", startY);
        Gfx.set(g, "x2", endX);
        Gfx.set(g, "y2", endY);
        return Gradients.url(g);
    }

    @Override public Object web_canvas(JSObject context, double x, double y, double width, double height) {
        var g = proportional ? Gradients.linear(context, x + startX * width, y + startY * height, x + endX * width, y + endY * height)
            : Gradients.linear(context, startX, startY, endX, endY);
        return Gradients.canvas(g, stops);
    }
}
