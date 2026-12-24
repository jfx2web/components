package jfx2web;

import javafx.beans.property.*;

/** A box blur passed several times, drawn as the Gaussian blur of the same spread, each direction for itself. */
public class BoxBlur extends Effect {
    final DoubleProperty width = new SimpleDoubleProperty(this, "width", 5), height = new SimpleDoubleProperty(this, "height", 5);
    final IntegerProperty iterations = new SimpleIntegerProperty(this, "iterations", 1);
    private final SvgFilter svg = new SvgFilter();

    public BoxBlur() { follow(width, height, iterations); }

    public BoxBlur(double width, double height, int iterations) {
        this();
        setWidth(width);
        setHeight(height);
        setIterations(iterations);
    }

    private double spread(double box) { return box <= 1 ? 0 : Math.sqrt(getIterations() * (box * box - 1) / 12); }

    @Override
    protected String own() {
        var f = svg.make(true);
        SvgFilter.primitive(f, "feGaussianBlur", "stdDeviation", spread(getWidth()) + " " + spread(getHeight()));
        return filter(svg.url());
    }

    public final DoubleProperty widthProperty() { return width; }
    public final double getWidth() { return width.get(); }
    public final void setWidth(double v) { width.set(v); }
    public final DoubleProperty heightProperty() { return height; }
    public final double getHeight() { return height.get(); }
    public final void setHeight(double v) { height.set(v); }
    public final IntegerProperty iterationsProperty() { return iterations; }
    public final int getIterations() { return iterations.get(); }
    public final void setIterations(int v) { iterations.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return input; }
    public final Effect getInput() { return input.get(); }
    public final void setInput(Effect v) { input.set(v); }
}
