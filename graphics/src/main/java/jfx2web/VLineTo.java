package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A vertical line. */
public class VLineTo extends PathElement {
    final DoubleProperty y = number("y", 0);

    public VLineTo() {}

    public VLineTo(double y) {
        this.y.set(y);
    }

    @Override void into(Outline o) { o.vertical(getY()); }

    @Override String data() { return "V" + " " + y.get(); }

    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
