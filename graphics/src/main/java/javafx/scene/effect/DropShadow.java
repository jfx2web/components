package javafx.scene.effect;

import javafx.scene.paint.Color;
import jfx2web.SvgFilter;

import javafx.beans.property.*;

/** A shadow behind the node's shape: CSS drop-shadow, and with a spread an SVG filter. */
public class DropShadow extends Effect {
    final DoubleProperty radius = new SimpleDoubleProperty(this, "radius", 10);
    final DoubleProperty offsetX = new SimpleDoubleProperty(this, "offsetX", 0);
    final DoubleProperty offsetY = new SimpleDoubleProperty(this, "offsetY", 0);
    final DoubleProperty spread = new SimpleDoubleProperty(this, "spread", 0);
    final ObjectProperty<BlurType> blurType = new SimpleObjectProperty<>(this, "blurType", BlurType.THREE_PASS_BOX);
    private final SvgFilter svg = new SvgFilter();
    final ObjectProperty<Color> color = new SimpleObjectProperty<>(this, "color", Color.BLACK);

    public DropShadow() { web_follow(radius, offsetX, offsetY, spread, color); }

    public DropShadow(double radius, Color color) {
        this();
        setRadius(radius);
        setColor(color);
    }

    public DropShadow(double radius, double offsetX, double offsetY, Color color) {
        this(radius, color);
        setOffsetX(offsetX);
        setOffsetY(offsetY);
    }

    public DropShadow(BlurType blurType, Color color, double radius, double spread, double offsetX, double offsetY) {
        this(radius, offsetX, offsetY, color);
        setBlurType(blurType);
        setSpread(spread);
    }

    @Override
    protected String web_own() { return getSpread() <= 0 ? shadow() : spreading(); }

    /** The part of the radius that is full shadow: the soft edge is made steeper by as much. */
    private String spreading() {
        var f = svg.make(true);
        var steep = 1 / Math.max(0.01, 1 - Math.min(1, getSpread()));
        SvgFilter.primitive(f, "feGaussianBlur", "in", "SourceAlpha", "stdDeviation", "" + web_sigma(getRadius()), "result", "soft");
        SvgFilter.primitive(f, "feColorMatrix", "in", "soft", "type", "matrix", "values", "1 0 0 0 0 0 1 0 0 0 0 0 1 0 0 0 0 0 " + steep + " 0", "result", "steep");
        SvgFilter.primitive(f, "feFlood", "flood-color", getColor().web_css(), "result", "color");
        SvgFilter.primitive(f, "feComposite", "in", "color", "in2", "steep", "operator", "in", "result", "shade");
        SvgFilter.primitive(f, "feOffset", "in", "shade", "dx", "" + getOffsetX(), "dy", "" + getOffsetY(), "result", "moved");
        SvgFilter.primitive(f, "feComposite", "in", "SourceGraphic", "in2", "moved", "operator", "over");
        return web_filter(svg.url());
    }

    private String shadow() { return web_filter("drop-shadow(" + getOffsetX() + "px " + getOffsetY() + "px " + web_sigma(getRadius()) + "px " + getColor().web_css() + ")"); }

    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double v) { radius.set(v); }
    public final DoubleProperty spreadProperty() { return spread; }
    public final double getSpread() { return spread.get(); }
    public final void setSpread(double v) { spread.set(v); }
    /** Without effect on the web, see {@link BlurType}. */
    public final ObjectProperty<BlurType> blurTypeProperty() { return blurType; }
    public final BlurType getBlurType() { return blurType.get(); }
    public final void setBlurType(BlurType v) { blurType.set(v); }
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
