package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/** A turn about a pivot. About X or Y it is a CSS 3D turn, seen without perspective, as JavaFX shows it without a camera. */
public class Rotate extends Transform {
    public static final Point3D X_AXIS = new Point3D(1, 0, 0), Y_AXIS = new Point3D(0, 1, 0), Z_AXIS = new Point3D(0, 0, 1);

    final DoubleProperty angle = number("angle", 0), pivotX = number("pivotX", 0), pivotY = number("pivotY", 0), pivotZ = number("pivotZ", 0);
    final ObjectProperty<Point3D> axis = new SimpleObjectProperty<>(this, "axis", Z_AXIS);

    public Rotate() { axis.addListener(o -> changed()); }

    public Rotate(double angle) {
        this();
        setAngle(angle);
    }

    public Rotate(double angle, Point3D axis) {
        this(angle);
        setAxis(axis);
    }

    public Rotate(double angle, double pivotX, double pivotY) {
        this(angle);
        setPivotX(pivotX);
        setPivotY(pivotY);
    }

    public Rotate(double angle, double pivotX, double pivotY, double pivotZ) {
        this(angle, pivotX, pivotY);
        setPivotZ(pivotZ);
    }

    public Rotate(double angle, double pivotX, double pivotY, double pivotZ, Point3D axis) {
        this(angle, pivotX, pivotY, pivotZ);
        setAxis(axis);
    }

    @Override
    Matrix matrix() {
        var n = Math.sqrt(getAxis().x() * getAxis().x() + getAxis().y() * getAxis().y() + getAxis().z() * getAxis().z());
        double x = getAxis().x() / n, y = getAxis().y() / n, z = getAxis().z() / n;
        double cos = Math.cos(Math.toRadians(getAngle())), sin = Math.sin(Math.toRadians(getAngle())), rest = 1 - cos;
        var turn = new Matrix(cos + x * x * rest, y * x * rest + z * sin, x * y * rest - z * sin, cos + y * y * rest, 0, 0);
        return Matrix.translate(getPivotX(), getPivotY()).times(turn).times(Matrix.translate(-getPivotX(), -getPivotY()));
    }

    @Override
    String css() {
        var a = getAxis();
        if (a.x() == 0 && a.y() == 0) return matrix().css();
        return "translate3d(" + getPivotX() + "px," + getPivotY() + "px," + getPivotZ() + "px) rotate3d(" + a.x() + "," + a.y() + "," + a.z() + "," + getAngle()
            + "deg) translate3d(" + -getPivotX() + "px," + -getPivotY() + "px," + -getPivotZ() + "px)";
    }

    public final DoubleProperty angleProperty() { return angle; }
    public final double getAngle() { return angle.get(); }
    public final void setAngle(double v) { angle.set(v); }
    public final DoubleProperty pivotXProperty() { return pivotX; }
    public final double getPivotX() { return pivotX.get(); }
    public final void setPivotX(double v) { pivotX.set(v); }
    public final DoubleProperty pivotYProperty() { return pivotY; }
    public final double getPivotY() { return pivotY.get(); }
    public final void setPivotY(double v) { pivotY.set(v); }
    public final DoubleProperty pivotZProperty() { return pivotZ; }
    public final double getPivotZ() { return pivotZ.get(); }
    public final void setPivotZ(double v) { pivotZ.set(v); }
    public final ObjectProperty<Point3D> axisProperty() { return axis; }
    public final Point3D getAxis() { return axis.get(); }
    public final void setAxis(Point3D v) { axis.set(v); }
}
