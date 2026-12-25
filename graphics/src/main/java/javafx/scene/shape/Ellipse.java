package javafx.scene.shape;

import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** An ellipse around its centre. */
public class Ellipse extends Shape {
    final DoubleProperty centerX = web_number("centerX", 0);
    final DoubleProperty centerY = web_number("centerY", 0);
    final DoubleProperty radiusX = web_number("radiusX", 0);
    final DoubleProperty radiusY = web_number("radiusY", 0);

    public Ellipse() { getStyleClass().add("ellipse"); }

    public Ellipse(double centerX, double centerY, double radiusX, double radiusY) {
        this();
        this.centerX.set(centerX);
        this.centerY.set(centerY);
        this.radiusX.set(radiusX);
        this.radiusY.set(radiusY);
    }

    @Override
    public void web_outline(Outline o) {
        o.move(getCenterX() + getRadiusX(), getCenterY());
        o.ellipse(getCenterX(), getCenterY(), getRadiusX(), getRadiusY(), 0, 0, 2 * Math.PI);
        o.close();
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "ellipse");
        Gfx.set(e, "cx", centerX.get());
        Gfx.set(e, "cy", centerY.get());
        Gfx.set(e, "rx", radiusX.get());
        Gfx.set(e, "ry", radiusY.get());
        return e;
    }

    public final DoubleProperty centerXProperty() { return centerX; }
    public final double getCenterX() { return centerX.get(); }
    public final void setCenterX(double value) { centerX.set(value); }
    public final DoubleProperty centerYProperty() { return centerY; }
    public final double getCenterY() { return centerY.get(); }
    public final void setCenterY(double value) { centerY.set(value); }
    public final DoubleProperty radiusXProperty() { return radiusX; }
    public final double getRadiusX() { return radiusX.get(); }
    public final void setRadiusX(double value) { radiusX.set(value); }
    public final DoubleProperty radiusYProperty() { return radiusY; }
    public final double getRadiusY() { return radiusY.get(); }
    public final void setRadiusY(double value) { radiusY.set(value); }
}
