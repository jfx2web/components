package jfx2web;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** A rectangle; arcWidth and arcHeight are the diameters of the corner arcs. */
public class Rectangle extends Shape {
    final DoubleProperty x = number("x", 0);
    final DoubleProperty y = number("y", 0);
    final DoubleProperty width = number("width", 0);
    final DoubleProperty height = number("height", 0);
    final DoubleProperty arcWidth = number("arcWidth", 0);
    final DoubleProperty arcHeight = number("arcHeight", 0);

    public Rectangle() { getStyleClass().add("rectangle"); }

    public Rectangle(double width, double height) { this(0, 0, width, height); }

    public Rectangle(double width, double height, Paint fill) {
        this(width, height);
        setFill(fill);
    }

    public Rectangle(double x, double y, double width, double height) {
        this();
        this.x.set(x);
        this.y.set(y);
        this.width.set(width);
        this.height.set(height);
    }

    @Override
    void outline(Outline o) {
        double x = getX(), y = getY(), w = getWidth(), h = getHeight(), rx = Math.min(getArcWidth(), w) / 2, ry = Math.min(getArcHeight(), h) / 2;
        if (rx <= 0 || ry <= 0) {
            o.move(x, y);
            o.line(x + w, y);
            o.line(x + w, y + h);
            o.line(x, y + h);
        } else {
            o.move(x + rx, y);
            o.line(x + w - rx, y);
            o.arc(rx, ry, 0, false, true, x + w, y + ry);
            o.line(x + w, y + h - ry);
            o.arc(rx, ry, 0, false, true, x + w - rx, y + h);
            o.line(x + rx, y + h);
            o.arc(rx, ry, 0, false, true, x, y + h - ry);
            o.line(x, y + ry);
            o.arc(rx, ry, 0, false, true, x + rx, y);
        }
        o.close();
    }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "rect");
        Gfx.set(e, "x", x.get());
        Gfx.set(e, "y", y.get());
        Gfx.set(e, "width", width.get());
        Gfx.set(e, "height", height.get());
        Gfx.set(e, "rx", arcWidth.get() / 2);
        Gfx.set(e, "ry", arcHeight.get() / 2);
        return e;
    }

    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
    public final DoubleProperty widthProperty() { return width; }
    public final double getWidth() { return width.get(); }
    public final void setWidth(double value) { width.set(value); }
    public final DoubleProperty heightProperty() { return height; }
    public final double getHeight() { return height.get(); }
    public final void setHeight(double value) { height.set(value); }
    public final DoubleProperty arcWidthProperty() { return arcWidth; }
    public final double getArcWidth() { return arcWidth.get(); }
    public final void setArcWidth(double value) { arcWidth.set(value); }
    public final DoubleProperty arcHeightProperty() { return arcHeight; }
    public final double getArcHeight() { return arcHeight.get(); }
    public final void setArcHeight(double value) { arcHeight.set(value); }
}
