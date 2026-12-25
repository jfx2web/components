package javafx.scene.shape;

import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;

/** A horizontal line. */
public class HLineTo extends PathElement {
    final DoubleProperty x = web_number("x", 0);

    public HLineTo() {}

    public HLineTo(double x) {
        this.x.set(x);
    }

    @Override void web_into(Outline o) { o.horizontal(getX()); }

    @Override public String web_data() { return "H" + " " + x.get(); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
}
