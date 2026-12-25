package javafx.scene.shape;

import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;

/** A cubic curve with two control points. */
public class CubicCurveTo extends PathElement {
    final DoubleProperty controlX1 = web_number("controlX1", 0);
    final DoubleProperty controlY1 = web_number("controlY1", 0);
    final DoubleProperty controlX2 = web_number("controlX2", 0);
    final DoubleProperty controlY2 = web_number("controlY2", 0);
    final DoubleProperty x = web_number("x", 0);
    final DoubleProperty y = web_number("y", 0);

    public CubicCurveTo() {}

    public CubicCurveTo(double controlX1, double controlY1, double controlX2, double controlY2, double x, double y) {
        this.controlX1.set(controlX1);
        this.controlY1.set(controlY1);
        this.controlX2.set(controlX2);
        this.controlY2.set(controlY2);
        this.x.set(x);
        this.y.set(y);
    }

    @Override void web_into(Outline o) { o.cubic(getControlX1(), getControlY1(), getControlX2(), getControlY2(), getX(), getY()); }

    @Override public String web_data() { return "C" + " " + controlX1.get() + " " + controlY1.get() + " " + controlX2.get() + " " + controlY2.get() + " " + x.get() + " " + y.get(); }

    public final DoubleProperty controlX1Property() { return controlX1; }
    public final double getControlX1() { return controlX1.get(); }
    public final void setControlX1(double value) { controlX1.set(value); }
    public final DoubleProperty controlY1Property() { return controlY1; }
    public final double getControlY1() { return controlY1.get(); }
    public final void setControlY1(double value) { controlY1.set(value); }
    public final DoubleProperty controlX2Property() { return controlX2; }
    public final double getControlX2() { return controlX2.get(); }
    public final void setControlX2(double value) { controlX2.set(value); }
    public final DoubleProperty controlY2Property() { return controlY2; }
    public final double getControlY2() { return controlY2.get(); }
    public final void setControlY2(double value) { controlY2.set(value); }
    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
