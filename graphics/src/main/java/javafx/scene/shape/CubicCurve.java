package javafx.scene.shape;

import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** A cubic Bezier curve from a start to an end with two control points; filled as if closed. */
public class CubicCurve extends Shape {
    final DoubleProperty startX = web_number("startX", 0), startY = web_number("startY", 0), controlX1 = web_number("controlX1", 0), controlY1 = web_number("controlY1", 0);
    final DoubleProperty controlX2 = web_number("controlX2", 0), controlY2 = web_number("controlY2", 0), endX = web_number("endX", 0), endY = web_number("endY", 0);

    public CubicCurve() { getStyleClass().add("cubic-curve"); }

    public CubicCurve(double startX, double startY, double controlX1, double controlY1, double controlX2, double controlY2, double endX, double endY) {
        this();
        setStartX(startX);
        setStartY(startY);
        setControlX1(controlX1);
        setControlY1(controlY1);
        setControlX2(controlX2);
        setControlY2(controlY2);
        setEndX(endX);
        setEndY(endY);
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        Gfx.set(e, "d", "M" + getStartX() + " " + getStartY() + "C" + getControlX1() + " " + getControlY1() + " " + getControlX2() + " " + getControlY2()
            + " " + getEndX() + " " + getEndY());
        return e;
    }

    @Override
    public void web_outline(Outline o) {
        o.move(getStartX(), getStartY());
        o.cubic(getControlX1(), getControlY1(), getControlX2(), getControlY2(), getEndX(), getEndY());
    }

    public final DoubleProperty startXProperty() { return startX; }
    public final double getStartX() { return startX.get(); }
    public final void setStartX(double v) { startX.set(v); }
    public final DoubleProperty startYProperty() { return startY; }
    public final double getStartY() { return startY.get(); }
    public final void setStartY(double v) { startY.set(v); }
    public final DoubleProperty controlX1Property() { return controlX1; }
    public final double getControlX1() { return controlX1.get(); }
    public final void setControlX1(double v) { controlX1.set(v); }
    public final DoubleProperty controlY1Property() { return controlY1; }
    public final double getControlY1() { return controlY1.get(); }
    public final void setControlY1(double v) { controlY1.set(v); }
    public final DoubleProperty controlX2Property() { return controlX2; }
    public final double getControlX2() { return controlX2.get(); }
    public final void setControlX2(double v) { controlX2.set(v); }
    public final DoubleProperty controlY2Property() { return controlY2; }
    public final double getControlY2() { return controlY2.get(); }
    public final void setControlY2(double v) { controlY2.set(v); }
    public final DoubleProperty endXProperty() { return endX; }
    public final double getEndX() { return endX.get(); }
    public final void setEndX(double v) { endX.set(v); }
    public final DoubleProperty endYProperty() { return endY; }
    public final double getEndY() { return endY.get(); }
    public final void setEndY(double v) { endY.set(v); }
}
