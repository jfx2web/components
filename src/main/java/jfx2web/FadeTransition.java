package jfx2web;

import javafx.util.Duration;

/** Opacity from one value to another. */
public final class FadeTransition extends Transition {
    private double fromValue = Double.NaN, toValue = Double.NaN, byValue;
    private double start, end;

    public FadeTransition() { }
    public FadeTransition(Duration duration) { setDuration(duration); }

    public FadeTransition(Duration duration, Node node) {
        this(duration);
        setNode(node);
    }

    @Override
    protected void prepare(Node inherited) {
        super.prepare(inherited);
        start = start(fromValue, target.getOpacity());
        end = end(start, toValue, byValue);
    }

    @Override protected void interpolate(double f) { target.setOpacity(Math.max(0, Math.min(1, start + (end - start) * f))); }

    public double getFromValue() { return fromValue; }
    public void setFromValue(double v) { fromValue = v; }
    public double getToValue() { return toValue; }
    public void setToValue(double v) { toValue = v; }
    public double getByValue() { return byValue; }
    public void setByValue(double v) { byValue = v; }
}
