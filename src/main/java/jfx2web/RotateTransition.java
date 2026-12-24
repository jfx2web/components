package jfx2web;

import javafx.util.Duration;

/** Rotation, in degrees. */
public final class RotateTransition extends Transition {
    private double fromAngle = Double.NaN, toAngle = Double.NaN, byAngle;
    private double start, end;

    public RotateTransition() { }
    public RotateTransition(Duration duration) { setDuration(duration); }

    public RotateTransition(Duration duration, Node node) {
        this(duration);
        setNode(node);
    }

    @Override
    protected void prepare(Node inherited) {
        super.prepare(inherited);
        start = start(fromAngle, target.getRotate());
        end = end(start, toAngle, byAngle);
    }

    @Override protected void interpolate(double f) { target.setRotate(start + (end - start) * f); }

    public double getFromAngle() { return fromAngle; }
    public void setFromAngle(double v) { fromAngle = v; }
    public double getToAngle() { return toAngle; }
    public void setToAngle(double v) { toAngle = v; }
    public double getByAngle() { return byAngle; }
    public void setByAngle(double v) { byAngle = v; }
}
