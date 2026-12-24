package jfx2web;

import javafx.beans.property.*;

/** Only what is brighter than the threshold glows: it is blurred and added, within the node's box. */
public class Bloom extends Effect {
    final DoubleProperty threshold = new SimpleDoubleProperty(this, "threshold", 0.3);
    private final SvgFilter svg = new SvgFilter();

    public Bloom() { follow(threshold); }

    public Bloom(double threshold) {
        this();
        setThreshold(threshold);
    }

    @Override
    protected String own() {
        var f = svg.make(false);
        SvgFilter.primitive(f, "feColorMatrix", "in", "SourceGraphic", "type", "matrix",
            "values", "0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0.2125 0.7154 0.0721 0 " + -Math.max(0, Math.min(1, getThreshold())), "result", "over");
        var step = SvgFilter.primitive(f, "feComponentTransfer", "in", "over", "result", "mask");
        SvgFilter.primitive(step, "feFuncA", "type", "linear", "slope", "255");
        SvgFilter.primitive(f, "feComposite", "in", "SourceGraphic", "in2", "mask", "operator", "in", "result", "bright");
        SvgFilter.primitive(f, "feGaussianBlur", "in", "bright", "stdDeviation", "" + sigma(10), "result", "soft");
        SvgFilter.primitive(f, "feComposite", "in", "SourceGraphic", "in2", "soft", "operator", "arithmetic", "k2", "1", "k3", "1");
        return filter(svg.url());
    }

    public final DoubleProperty thresholdProperty() { return threshold; }
    public final double getThreshold() { return threshold.get(); }
    public final void setThreshold(double v) { threshold.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return input; }
    public final Effect getInput() { return input.get(); }
    public final void setInput(Effect v) { input.set(v); }
}
