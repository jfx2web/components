package javafx.scene.shape;

import jfx2web.ArcPath;
import jfx2web.Gfx;
import jfx2web.Outline;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import org.teavm.jso.JSObject;

/** A part of an ellipse from startAngle over length degrees, counterclockwise. */
public class Arc extends Shape {
    final DoubleProperty centerX = web_number("centerX", 0), centerY = web_number("centerY", 0);
    final DoubleProperty radiusX = web_number("radiusX", 0), radiusY = web_number("radiusY", 0);
    final DoubleProperty startAngle = web_number("startAngle", 0), length = web_number("length", 0);
    final ObjectProperty<ArcType> type = web_value("type", ArcType.OPEN);

    public Arc() { getStyleClass().add("arc"); }

    public Arc(double centerX, double centerY, double radiusX, double radiusY, double startAngle, double length) {
        this();
        this.centerX.set(centerX);
        this.centerY.set(centerY);
        this.radiusX.set(radiusX);
        this.radiusY.set(radiusY);
        this.startAngle.set(startAngle);
        this.length.set(length);
    }

    @Override
    public void web_outline(Outline o) {
        var sweep = Math.toRadians(Math.max(-360, Math.min(360, length.get())));
        var first = -Math.toRadians(startAngle.get());
        o.move(centerX.get() + radiusX.get() * Math.cos(first), centerY.get() + radiusY.get() * Math.sin(first));
        o.ellipse(centerX.get(), centerY.get(), radiusX.get(), radiusY.get(), 0, -Math.toRadians(startAngle.get()), -sweep);
        if (type.get() == ArcType.ROUND) o.line(centerX.get(), centerY.get());
        if (type.get() != ArcType.OPEN) o.close();
    }

    @Override
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "path");
        Gfx.set(e, "d", ArcPath.of(centerX.get(), centerY.get(), radiusX.get(), radiusY.get(), startAngle.get(), length.get(), type.get()));
        return e;
    }

    public final void setCenterX(double value) { centerX.set(value); }
    public final void setCenterY(double value) { centerY.set(value); }
    public final void setRadiusX(double value) { radiusX.set(value); }
    public final void setRadiusY(double value) { radiusY.set(value); }
    public final DoubleProperty startAngleProperty() { return startAngle; }
    public final double getStartAngle() { return startAngle.get(); }
    public final void setStartAngle(double value) { startAngle.set(value); }
    public final DoubleProperty lengthProperty() { return length; }
    public final double getLength() { return length.get(); }
    public final void setLength(double value) { length.set(value); }
    public final ObjectProperty<ArcType> typeProperty() { return type; }
    public final ArcType getType() { return type.get(); }
    public final void setType(ArcType value) { type.set(value); }
}
