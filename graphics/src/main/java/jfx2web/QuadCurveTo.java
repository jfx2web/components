package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A quadratic curve with one control point. */
public class QuadCurveTo extends PathElement {
    final DoubleProperty controlX = number("controlX", 0);
    final DoubleProperty controlY = number("controlY", 0);
    final DoubleProperty x = number("x", 0);
    final DoubleProperty y = number("y", 0);

    public QuadCurveTo() {}

    public QuadCurveTo(double controlX, double controlY, double x, double y) {
        this.controlX.set(controlX);
        this.controlY.set(controlY);
        this.x.set(x);
        this.y.set(y);
    }

    @Override void into(Outline o) { o.quad(getControlX(), getControlY(), getX(), getY()); }

    @Override String data() { return "Q" + " " + controlX.get() + " " + controlY.get() + " " + x.get() + " " + y.get(); }

    public final DoubleProperty controlXProperty() { return controlX; }
    public final double getControlX() { return controlX.get(); }
    public final void setControlX(double value) { controlX.set(value); }
    public final DoubleProperty controlYProperty() { return controlY; }
    public final double getControlY() { return controlY.get(); }
    public final void setControlY(double value) { controlY.set(value); }
    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
