package javafx.scene.shape;

import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;

/** A vertical line. */
public class VLineTo extends PathElement {
    final DoubleProperty y = web_number("y", 0);

    public VLineTo() {}

    public VLineTo(double y) {
        this.y.set(y);
    }

    @Override void web_into(Outline o) { o.vertical(getY()); }

    @Override public String web_data() { return "V" + " " + y.get(); }

    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
