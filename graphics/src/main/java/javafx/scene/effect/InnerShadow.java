package javafx.scene.effect;

import javafx.scene.paint.Color;
import jfx2web.SvgFilter;

import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/** A shadow inside the edges of what the node draws: an SVG filter (the outside of the shape, moved, blurred, laid on the shape). */
public class InnerShadow extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);
    final DoubleProperty offsetX = new SimpleDoubleProperty(this, "offsetX", 0);
    final DoubleProperty offsetY = new SimpleDoubleProperty(this, "offsetY", 0);
    final ObjectProperty<Color> color = new SimpleObjectProperty<>(this, "color", Color.BLACK);
    private final SvgFilter svg = new SvgFilter();

    public InnerShadow() { web_follow(radius, offsetX, offsetY, color); }

    public InnerShadow(double radius, Color color) {
        this();
        setRadius(radius);
        setColor(color);
    }

    public InnerShadow(double radius, double offsetX, double offsetY, Color color) {
        this(radius, color);
        setOffsetX(offsetX);
        setOffsetY(offsetY);
    }

    @Override
    protected String web_own() {
        var f = svg.make(true);
        SvgFilter.primitive(f, "feFlood", "flood-color", getColor().web_css(), "result", "color");
        SvgFilter.primitive(f, "feComposite", "in", "color", "in2", "SourceAlpha", "operator", "out", "result", "outside");
        SvgFilter.primitive(f, "feOffset", "dx", "" + getOffsetX(), "dy", "" + getOffsetY(), "result", "moved");
        SvgFilter.primitive(f, "feGaussianBlur", "stdDeviation", "" + web_sigma(getRadius()), "result", "soft");
        SvgFilter.primitive(f, "feComposite", "in", "soft", "in2", "SourceGraphic", "operator", "atop");
        return web_filter(svg.url());
    }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final DoubleProperty offsetXProperty() { return offsetX; }
    public final double getOffsetX() { return offsetX.get(); }
    public final void setOffsetX(double v) { offsetX.set(v); }
    public final DoubleProperty offsetYProperty() { return offsetY; }
    public final double getOffsetY() { return offsetY.get(); }
    public final void setOffsetY(double v) { offsetY.set(v); }
    public final ObjectProperty<Color> colorProperty() { return color; }
    public final Color getColor() { return color.get(); }
    public final void setColor(Color v) { color.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
