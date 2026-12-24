package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A stretch about a pivot. */
public class Scale extends Transform {
    final DoubleProperty x = number("x", 1), y = number("y", 1), pivotX = number("pivotX", 0), pivotY = number("pivotY", 0);

    public Scale() { }

    public Scale(double x, double y) {
        setX(x);
        setY(y);
    }

    public Scale(double x, double y, double pivotX, double pivotY) {
        this(x, y);
        setPivotX(pivotX);
        setPivotY(pivotY);
    }

    @Override Matrix matrix() { return new Matrix(getX(), 0, 0, getY(), getPivotX() * (1 - getX()), getPivotY() * (1 - getY())); }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double v) { x.set(v); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double v) { y.set(v); }
    public final DoubleProperty pivotXProperty() { return pivotX; }
    public final double getPivotX() { return pivotX.get(); }
    public final void setPivotX(double v) { pivotX.set(v); }
    public final DoubleProperty pivotYProperty() { return pivotY; }
    public final double getPivotY() { return pivotY.get(); }
    public final void setPivotY(double v) { pivotY.set(v); }
}
