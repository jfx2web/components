package javafx.scene.effect;

import jfx2web.SvgFilter;

import javafx.beans.property.*;

/** A blur along one direction: nine copies of the node laid along it with the weights of a Gaussian. */
public class MotionBlur extends Effect {
    final DoubleProperty angle = new SimpleDoubleProperty(this, "angle"), radius = new SimpleDoubleProperty(this, "radius", 10);
    private final SvgFilter svg = new SvgFilter();

    public MotionBlur() { web_follow(angle, radius); }

    public MotionBlur(double angle, double radius) {
        this();
        setAngle(angle);
        setRadius(radius);
    }

    @Override
    protected String web_own() {
        var f = svg.make(true);
        var turn = Math.toRadians(getAngle());
        var total = 0.0;
        for (var i = -4; i <= 4; i++) total += weight(i);
        var sum = "";
        for (var i = -4; i <= 4; i++) {
            var at = i * getRadius() / 4;
            var copy = "c" + (i + 4);
            var next = "s" + (i + 4);
            SvgFilter.primitive(f, "feOffset", "in", "SourceGraphic", "dx", "" + at * Math.cos(turn), "dy", "" + at * Math.sin(turn), "result", copy);
            SvgFilter.primitive(f, "feComposite", "in", copy, "in2", sum.isEmpty() ? copy : sum, "operator", "arithmetic",
                "k2", "" + weight(i) / total, "k3", sum.isEmpty() ? "0" : "1", "result", next);
            sum = next;
        }
        return web_filter(svg.url());
    }

    private static double weight(int i) { return Math.exp(-i * i * 9 / 32.0); }

    public final DoubleProperty angleProperty() { return angle; }
    public final double getAngle() { return angle.get(); }
    public final void setAngle(double v) { angle.set(v); }
    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
