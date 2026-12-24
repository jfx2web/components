package jfx2web;

import javafx.beans.property.*;

/** An elliptical arc to a point. */
public class ArcTo extends PathElement {
    final DoubleProperty radiusX = number("radiusX", 0), radiusY = number("radiusY", 0), xAxisRotation = number("XAxisRotation", 0);
    final DoubleProperty x = number("x", 0), y = number("y", 0);
    final BooleanProperty largeArcFlag = new SimpleBooleanProperty(this, "largeArcFlag"), sweepFlag = new SimpleBooleanProperty(this, "sweepFlag");

    public ArcTo() {}

    public ArcTo(double radiusX, double radiusY, double xAxisRotation, double x, double y, boolean largeArcFlag, boolean sweepFlag) {
        this.radiusX.set(radiusX);
        this.radiusY.set(radiusY);
        this.xAxisRotation.set(xAxisRotation);
        this.x.set(x);
        this.y.set(y);
        this.largeArcFlag.set(largeArcFlag);
        this.sweepFlag.set(sweepFlag);
    }

    @Override
    void into(Outline o) { o.arc(radiusX.get(), radiusY.get(), xAxisRotation.get(), largeArcFlag.get(), sweepFlag.get(), x.get(), y.get()); }

    @Override
    String data() {
        return "A " + radiusX.get() + " " + radiusY.get() + " " + xAxisRotation.get() + " " + (largeArcFlag.get() ? 1 : 0) + " " + (sweepFlag.get() ? 1 : 0)
            + " " + x.get() + " " + y.get();
    }

    public final void setX(double value) { x.set(value); }
    public final void setY(double value) { y.set(value); }
    public final void setRadiusX(double value) { radiusX.set(value); }
    public final void setRadiusY(double value) { radiusY.set(value); }
}
