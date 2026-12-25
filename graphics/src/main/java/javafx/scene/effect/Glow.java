package javafx.scene.effect;

import jfx2web.SvgFilter;

import javafx.beans.property.*;

/** The node plus a blurred copy of itself, as strong as level (0 to 1), within the node's box: JavaFX's arithmetic in an SVG filter. */
public class Glow extends Effect {
    final DoubleProperty level = new SimpleDoubleProperty(this, "level", 0.3);
    private final SvgFilter svg = new SvgFilter();

    public Glow() { web_follow(level); }

    public Glow(double level) {
        this();
        setLevel(level);
    }

    @Override
    protected String web_own() {
        var f = svg.make(false);
        SvgFilter.primitive(f, "feGaussianBlur", "in", "SourceGraphic", "stdDeviation", "" + web_sigma(10), "result", "soft");
        SvgFilter.primitive(f, "feComposite", "in", "SourceGraphic", "in2", "soft", "operator", "arithmetic", "k2", "1", "k3", "" + Math.max(0, Math.min(1, getLevel())));
        return web_filter(svg.url());
    }

    public final DoubleProperty levelProperty() { return level; }
    public final double getLevel() { return level.get(); }
    public final void setLevel(double v) { level.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
