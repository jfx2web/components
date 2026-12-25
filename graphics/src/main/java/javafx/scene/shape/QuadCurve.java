package javafx.scene.shape;

import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** A quadratic Bezier curve from a start to an end with one control point; filled as if closed. */
public class QuadCurve extends Shape {
    final DoubleProperty startX = web_number("startX", 0), startY = web_number("startY", 0), controlX = web_number("controlX", 0), controlY = web_number("controlY", 0);
    final DoubleProperty endX = web_number("endX", 0), endY = web_number("endY", 0);

    public QuadCurve() { getStyleClass().add("quad-curve"); }

    public QuadCurve(double startX, double startY, double controlX, double controlY, double endX, double endY) {
        this();
        setStartX(startX);
        setStartY(startY);
        setControlX(controlX);
        setControlY(controlY);
        setEndX(endX);
        setEndY(endY);
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        Gfx.set(e, "d", "M" + getStartX() + " " + getStartY() + "Q" + getControlX() + " " + getControlY() + " " + getEndX() + " " + getEndY());
        return e;
    }

    @Override
    public void web_outline(Outline o) {
        o.move(getStartX(), getStartY());
        o.quad(getControlX(), getControlY(), getEndX(), getEndY());
    }

    public final DoubleProperty startXProperty() { return startX; }
    public final double getStartX() { return startX.get(); }
    public final void setStartX(double v) { startX.set(v); }
    public final DoubleProperty startYProperty() { return startY; }
    public final double getStartY() { return startY.get(); }
    public final void setStartY(double v) { startY.set(v); }
    public final DoubleProperty controlXProperty() { return controlX; }
    public final double getControlX() { return controlX.get(); }
    public final void setControlX(double v) { controlX.set(v); }
    public final DoubleProperty controlYProperty() { return controlY; }
    public final double getControlY() { return controlY.get(); }
    public final void setControlY(double v) { controlY.set(v); }
    public final DoubleProperty endXProperty() { return endX; }
    public final double getEndX() { return endX.get(); }
    public final void setEndX(double v) { endX.set(v); }
    public final DoubleProperty endYProperty() { return endY; }
    public final double getEndY() { return endY.get(); }
    public final void setEndY(double v) { endY.set(v); }
}
