package jfx2web;

import javafx.beans.property.DoubleProperty;

/** Starts a new part of the path. */
public class MoveTo extends PathElement {
    final DoubleProperty x = number("x", 0);
    final DoubleProperty y = number("y", 0);

    public MoveTo() {}

    public MoveTo(double x, double y) {
        this.x.set(x);
        this.y.set(y);
    }

    @Override void into(Outline o) { o.move(getX(), getY()); }

    @Override String data() { return "M" + " " + x.get() + " " + y.get(); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
