package jfx2web;

import java.util.List;
import org.teavm.jso.JSObject;

/** Colours from a focus out to a circle. A canvas does not cycle, and keeps a circle on bounds that are not square. */
public final class RadialGradient extends Paint {
    final double focusAngle, focusDistance, centerX, centerY, radius;
    final boolean proportional;
    final CycleMethod cycleMethod;
    final List<Stop> stops;

    public RadialGradient(double focusAngle, double focusDistance, double centerX, double centerY, double radius, boolean proportional,
            CycleMethod cycleMethod, Stop... stops) {
        this.focusAngle = focusAngle;
        this.focusDistance = Math.max(-0.99, Math.min(0.99, focusDistance));
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.proportional = proportional;
        this.cycleMethod = cycleMethod;
        this.stops = Gradients.stops(stops);
    }

    public double getFocusAngle() { return focusAngle; }
    public double getFocusDistance() { return focusDistance; }
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getRadius() { return radius; }
    public boolean isProportional() { return proportional; }
    public CycleMethod getCycleMethod() { return cycleMethod; }
    public List<Stop> getStops() { return stops; }
    @Override public boolean isOpaque() { return Gradients.opaque(stops); }

    private double focusX() { return centerX + radius * focusDistance * Math.cos(Math.toRadians(focusAngle)); }
    private double focusY() { return centerY + radius * focusDistance * Math.sin(Math.toRadians(focusAngle)); }

    @Override public String svg(JSObject svg) {
        var g = Gradients.define(svg, "radialGradient", proportional, cycleMethod, stops);
        Gfx.set(g, "cx", centerX);
        Gfx.set(g, "cy", centerY);
        Gfx.set(g, "r", radius);
        Gfx.set(g, "fx", focusX());
        Gfx.set(g, "fy", focusY());
        return Gradients.url(g);
    }

    @Override public Object canvas(JSObject context, double x, double y, double width, double height) {
        double w = proportional ? width : 1, h = proportional ? height : 1, left = proportional ? x : 0, top = proportional ? y : 0;
        var r = radius * (proportional ? Math.max(width, height) : 1);
        return Gradients.canvas(Gradients.radial(context, left + focusX() * w, top + focusY() * h, left + centerX * w, top + centerY * h, r), stops);
    }
}
