package jfx2web;

import java.util.ArrayList;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** A shape, drawn as inline SVG with JavaFX's defaults: black fill, no stroke, square caps and miter joins. */
public abstract class Shape extends Graphic {
    final ObjectProperty<Paint> fill = value("fill", Color.BLACK);
    final ObjectProperty<Paint> stroke = value("stroke", (Paint) null);
    final DoubleProperty strokeWidth = number("strokeWidth", 1);
    final DoubleProperty strokeMiterLimit = number("strokeMiterLimit", 10);
    final DoubleProperty strokeDashOffset = number("strokeDashOffset", 0);
    final ObjectProperty<StrokeLineCap> strokeLineCap = value("strokeLineCap", StrokeLineCap.SQUARE);
    final ObjectProperty<StrokeLineJoin> strokeLineJoin = value("strokeLineJoin", StrokeLineJoin.MITER);
    /** Accepted and without effect: the browser always smooths. */
    final BooleanProperty smooth = new SimpleBooleanProperty(this, "smooth", true);
    final ObservableList<Double> strokeDashArray = list(FXCollections.observableList(new ArrayList<Double>()));

    Shape() {
        getStyleClass().add("shape");
    }

    /** The svg element of the geometry under this parent. */
    abstract JSObject geometry(JSObject parent);

    @Override
    void draw() {
        Dom.clear(host);
        var svg = Gfx.svg(host, "svg");
        var shape = geometry(svg);
        var painted = stroke.get() != null && strokeWidth.get() > 0;
        Gfx.set(shape, "fill", fill.get() == null ? "none" : fill.get().svg(svg));
        if (painted) stroked(svg, shape);
        var b = Gfx.bounds(shape);
        var out = painted ? strokeWidth.get() / 2 : 0;
        originX = b[0] - out;
        originY = b[1] - out;
        double width = b[2] + 2 * out, height = b[3] + 2 * out;
        spanX = originX + width;
        spanY = originY + height;
        Gfx.set(svg, "width", width);
        Gfx.set(svg, "height", height);
        Gfx.set(svg, "viewBox", originX + " " + originY + " " + Math.max(width, 0.001) + " " + Math.max(height, 0.001));
        Gfx.set(svg, "style", "display:block;overflow:visible");
    }

    private void stroked(JSObject svg, JSObject shape) {
        Gfx.set(shape, "stroke", stroke.get().svg(svg));
        Gfx.set(shape, "stroke-width", strokeWidth.get());
        Gfx.set(shape, "stroke-linecap", strokeLineCap.get().css);
        Gfx.set(shape, "stroke-linejoin", strokeLineJoin.get().css);
        Gfx.set(shape, "stroke-miterlimit", strokeMiterLimit.get());
        if (strokeDashArray.isEmpty()) return;
        var dashes = new StringBuilder();
        for (var d : strokeDashArray) dashes.append(d.doubleValue()).append(' ');
        Gfx.set(shape, "stroke-dasharray", dashes.toString());
        Gfx.set(shape, "stroke-dashoffset", strokeDashOffset.get());
    }

    public final ObjectProperty<Paint> fillProperty() { return fill; }
    public final Paint getFill() { return fill.get(); }
    public final void setFill(Paint value) { fill.set(value); }
    public final ObjectProperty<Paint> strokeProperty() { return stroke; }
    public final Paint getStroke() { return stroke.get(); }
    public final void setStroke(Paint value) { stroke.set(value); }
    public final DoubleProperty strokeWidthProperty() { return strokeWidth; }
    public final double getStrokeWidth() { return strokeWidth.get(); }
    public final void setStrokeWidth(double value) { strokeWidth.set(value); }
    public final void setStrokeMiterLimit(double value) { strokeMiterLimit.set(value); }
    public final void setStrokeDashOffset(double value) { strokeDashOffset.set(value); }
    public final void setStrokeLineCap(StrokeLineCap value) { strokeLineCap.set(value); }
    public final StrokeLineCap getStrokeLineCap() { return strokeLineCap.get(); }
    public final void setStrokeLineJoin(StrokeLineJoin value) { strokeLineJoin.set(value); }
    public final StrokeLineJoin getStrokeLineJoin() { return strokeLineJoin.get(); }
    public final ObservableList<Double> getStrokeDashArray() { return strokeDashArray; }
    public final BooleanProperty smoothProperty() { return smooth; }
    public final boolean isSmooth() { return smooth.get(); }
    public final void setSmooth(boolean value) { smooth.set(value); }
}
