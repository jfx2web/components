package javafx.scene.effect;

import jfx2web.SvgFilter;

import javafx.beans.property.*;

/** JavaFX's sepia: each pixel mixed with its grey times (1.6, 1.2, 0.9). */
public class SepiaTone extends Effect {
    final DoubleProperty level = new SimpleDoubleProperty(this, "level", 1);
    private final SvgFilter svg = new SvgFilter();

    public SepiaTone() { web_follow(level); }

    public SepiaTone(double level) {
        this();
        setLevel(level);
    }

    @Override
    protected String web_own() {
        var f = svg.make(false);
        var l = Math.max(0, Math.min(1, getLevel()));
        var rows = "";
        var tint = new double[] { 1.6, 1.2, 0.9 };
        var grey = new double[] { 0.30, 0.59, 0.11 };
        for (var row = 0; row < 3; row++) {
            for (var col = 0; col < 3; col++) rows += (l * tint[row] * grey[col] + (row == col ? 1 - l : 0)) + " ";
            rows += "0 0 ";
        }
        SvgFilter.primitive(f, "feColorMatrix", "type", "matrix", "values", rows + "0 0 0 1 0");
        return web_filter(svg.url());
    }

    public final DoubleProperty levelProperty() { return level; }
    public final double getLevel() { return level.get(); }
    public final void setLevel(double v) { level.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
