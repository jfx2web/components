package javafx.scene.paint;

import jfx2web.Gfx;
import jfx2web.Gradients;

import java.util.List;
import org.teavm.jso.JSObject;

/** Colours from a focus out to a circle. A canvas does not cycle, and keeps a circle on bounds that are not square. */
public final class RadialGradient extends Paint {
    final double focusAngle, focusDistance, centerX, centerY, radius;
    final boolean proportional;
    final CycleMethod cycleMethod;
    public final List<Stop> web_stops;

    public RadialGradient(double focusAngle, double focusDistance, double centerX, double centerY, double radius, boolean proportional,
            CycleMethod cycleMethod, Stop... stops) {
        this.focusAngle = focusAngle;
        this.focusDistance = Math.max(-0.99, Math.min(0.99, focusDistance));
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.proportional = proportional;
        this.cycleMethod = cycleMethod;
        this.web_stops = Gradients.stops(stops);
    }

    public double getFocusAngle() { return focusAngle; }
    public double getFocusDistance() { return focusDistance; }
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getRadius() { return radius; }
    public boolean isProportional() { return proportional; }
    public CycleMethod getCycleMethod() { return cycleMethod; }
    public List<Stop> getStops() { return web_stops; }
    @Override public boolean isOpaque() { return Gradients.opaque(web_stops); }

    private double focusX() { return centerX + radius * focusDistance * Math.cos(Math.toRadians(focusAngle)); }
    private double focusY() { return centerY + radius * focusDistance * Math.sin(Math.toRadians(focusAngle)); }

    /** CSS has no focus: the gradient starts in its centre. */
    @Override public String web_css() {
        var unit = proportional ? 100 : 1;
        var in = proportional ? "%" : "px";
        var text = new StringBuilder(cycleMethod == CycleMethod.NO_CYCLE ? "radial-gradient(" : "repeating-radial-gradient(").append("ellipse ").append(radius * unit).append(in).append(' ').append(radius * unit).append(in)
            .append(" at ").append(centerX * unit).append(in).append(' ').append(centerY * unit).append(in);
        for (var s : web_stops) text.append(", ").append(s.color().web_css()).append(' ').append(s.offset() * 100).append('%');
        return text.append(')').toString();
    }

    @Override public String web_svg(JSObject svg) {
        var g = Gradients.define(svg, "radialGradient", proportional, cycleMethod, web_stops);
        Gfx.set(g, "cx", centerX);
        Gfx.set(g, "cy", centerY);
        Gfx.set(g, "r", radius);
        Gfx.set(g, "fx", focusX());
        Gfx.set(g, "fy", focusY());
        return Gradients.url(g);
    }

    @Override public Object web_canvas(JSObject context, double x, double y, double width, double height) {
        double w = proportional ? width : 1, h = proportional ? height : 1, left = proportional ? x : 0, top = proportional ? y : 0;
        var r = radius * (proportional ? Math.max(width, height) : 1);
        return Gradients.canvas(Gradients.radial(context, left + focusX() * w, top + focusY() * h, left + centerX * w, top + centerY * h, r), web_stops);
    }
}
