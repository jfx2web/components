package javafx.scene.shape;

import javafx.scene.paint.Paint;
import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** A circle around its centre. */
public class Circle extends Shape {
    final DoubleProperty centerX = web_number("centerX", 0);
    final DoubleProperty centerY = web_number("centerY", 0);
    final DoubleProperty radius = web_number("radius", 0);

    public Circle() { getStyleClass().add("circle"); }

    public Circle(double radius) { this(0, 0, radius); }

    public Circle(double radius, Paint fill) {
        this(radius);
        setFill(fill);
    }

    public Circle(double centerX, double centerY, double radius, Paint fill) {
        this(centerX, centerY, radius);
        setFill(fill);
    }

    public Circle(double centerX, double centerY, double radius) {
        this();
        this.centerX.set(centerX);
        this.centerY.set(centerY);
        this.radius.set(radius);
    }

    @Override
    public void web_outline(Outline o) {
        o.move(getCenterX() + getRadius(), getCenterY());
        o.ellipse(getCenterX(), getCenterY(), getRadius(), getRadius(), 0, 0, 2 * Math.PI);
        o.close();
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "circle");
        Gfx.set(e, "cx", centerX.get());
        Gfx.set(e, "cy", centerY.get());
        Gfx.set(e, "r", radius.get());
        return e;
    }

    public final DoubleProperty centerXProperty() { return centerX; }
    public final double getCenterX() { return centerX.get(); }
    public final void setCenterX(double value) { centerX.set(value); }
    public final DoubleProperty centerYProperty() { return centerY; }
    public final double getCenterY() { return centerY.get(); }
    public final void setCenterY(double value) { centerY.set(value); }
    public final DoubleProperty radiusProperty() { return radius; }
    public final double getRadius() { return radius.get(); }
    public final void setRadius(double value) { radius.set(value); }
}
