package javafx.scene.shape;

import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;

/** Starts a new part of the path. */
public class MoveTo extends PathElement {
    final DoubleProperty x = web_number("x", 0);
    final DoubleProperty y = web_number("y", 0);

    public MoveTo() {}

    public MoveTo(double x, double y) {
        this.x.set(x);
        this.y.set(y);
    }

    @Override void web_into(Outline o) { o.move(getX(), getY()); }

    @Override public String web_data() { return "M" + " " + x.get() + " " + y.get(); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
