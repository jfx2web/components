package jfx2web;

import javafx.beans.property.DoubleProperty;

/** A slant about a pivot: x grows by {@code x} for each unit of height, y by {@code y} for each unit of width. */
public class Shear extends Transform {
    final DoubleProperty x = number("x", 0), y = number("y", 0), pivotX = number("pivotX", 0), pivotY = number("pivotY", 0);

    public Shear() { }

    public Shear(double x, double y) {
        setX(x);
        setY(y);
    }

    public Shear(double x, double y, double pivotX, double pivotY) {
        this(x, y);
        setPivotX(pivotX);
        setPivotY(pivotY);
    }

    @Override Matrix matrix() { return new Matrix(1, getY(), getX(), 1, -getX() * getPivotY(), -getY() * getPivotX()); }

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
