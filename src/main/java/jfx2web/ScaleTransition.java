package jfx2web;

import javafx.util.Duration;

/** scaleX and scaleY. */
public final class ScaleTransition extends Transition {
    private double fromX = Double.NaN, toX = Double.NaN, byX, fromY = Double.NaN, toY = Double.NaN, byY;
    private double startX, endX, startY, endY;

    public ScaleTransition() { }
    public ScaleTransition(Duration duration) { setDuration(duration); }

    public ScaleTransition(Duration duration, Node node) {
        this(duration);
        setNode(node);
    }

    @Override
    protected void prepare(Node inherited) {
        super.prepare(inherited);
        startX = start(fromX, target.getScaleX());
        startY = start(fromY, target.getScaleY());
        endX = end(startX, toX, byX);
        endY = end(startY, toY, byY);
    }

    @Override
    protected void interpolate(double f) {
        target.setScaleX(startX + (endX - startX) * f);
        target.setScaleY(startY + (endY - startY) * f);
    }

    public double getFromX() { return fromX; }
    public void setFromX(double v) { fromX = v; }
    public double getToX() { return toX; }
    public void setToX(double v) { toX = v; }
    public double getByX() { return byX; }
    public void setByX(double v) { byX = v; }
    public double getFromY() { return fromY; }
    public void setFromY(double v) { fromY = v; }
    public double getToY() { return toY; }
    public void setToY(double v) { toY = v; }
    public double getByY() { return byY; }
    public void setByY(double v) { byY = v; }
}
