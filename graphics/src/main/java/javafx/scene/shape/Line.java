package javafx.scene.shape;

import javafx.scene.paint.Color;
import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** A line: stroked black, as in JavaFX; it has nothing to fill. */
public class Line extends Shape {
    final DoubleProperty startX = web_number("startX", 0);
    final DoubleProperty startY = web_number("startY", 0);
    final DoubleProperty endX = web_number("endX", 0);
    final DoubleProperty endY = web_number("endY", 0);

    public Line() {
        getStyleClass().add("line");
        web_fill.set(null);
        stroke.set(Color.BLACK);
    }

    public Line(double startX, double startY, double endX, double endY) {
        this();
        this.startX.set(startX);
        this.startY.set(startY);
        this.endX.set(endX);
        this.endY.set(endY);
    }

    @Override
    public void web_outline(Outline o) {
        o.move(getStartX(), getStartY());
        o.line(getEndX(), getEndY());
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "line");
        Gfx.set(e, "x1", startX.get());
        Gfx.set(e, "y1", startY.get());
        Gfx.set(e, "x2", endX.get());
        Gfx.set(e, "y2", endY.get());
        return e;
    }

    public final DoubleProperty startXProperty() { return startX; }
    public final double getStartX() { return startX.get(); }
    public final void setStartX(double value) { startX.set(value); }
    public final DoubleProperty startYProperty() { return startY; }
    public final double getStartY() { return startY.get(); }
    public final void setStartY(double value) { startY.set(value); }
    public final DoubleProperty endXProperty() { return endX; }
    public final double getEndX() { return endX.get(); }
    public final void setEndX(double value) { endX.set(value); }
    public final DoubleProperty endYProperty() { return endY; }
    public final double getEndY() { return endY.get(); }
    public final void setEndY(double value) { endY.set(value); }
}
