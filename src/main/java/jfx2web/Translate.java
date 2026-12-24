package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A move; z shows nothing without a camera, as in JavaFX. */
public class Translate extends Transform {
    final DoubleProperty x = number("x", 0), y = number("y", 0), z = number("z", 0);

    public Translate() { }

    public Translate(double x, double y) {
        setX(x);
        setY(y);
    }

    public Translate(double x, double y, double z) {
        this(x, y);
        setZ(z);
    }

    @Override Matrix matrix() { return Matrix.translate(getX(), getY()); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double v) { x.set(v); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double v) { y.set(v); }
    public final DoubleProperty zProperty() { return z; }
    public final double getZ() { return z.get(); }
    public final void setZ(double v) { z.set(v); }
}
