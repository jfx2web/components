package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A horizontal line. */
public class HLineTo extends PathElement {
    final DoubleProperty x = number("x", 0);

    public HLineTo() {}

    public HLineTo(double x) {
        this.x.set(x);
    }

    @Override void into(Outline o) { o.horizontal(getX()); }

    @Override String data() { return "H" + " " + x.get(); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
}
