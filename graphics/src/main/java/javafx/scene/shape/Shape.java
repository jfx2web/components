package javafx.scene.shape;

import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import jfx2web.Areas;
import jfx2web.Clips;
import jfx2web.Dom;
import jfx2web.Gfx;
import jfx2web.Graphic;
import jfx2web.Outline;

import java.util.ArrayList;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** A shape, drawn as inline SVG with JavaFX's defaults: black fill, no stroke, square caps and miter joins. */
public abstract class Shape extends Graphic {
    public final ObjectProperty<Paint> web_fill = web_value("fill", Color.BLACK);
    final ObjectProperty<Paint> stroke = web_value("stroke", (Paint) null);
    final DoubleProperty strokeWidth = web_number("strokeWidth", 1);
    final DoubleProperty strokeMiterLimit = web_number("strokeMiterLimit", 10);
    final DoubleProperty strokeDashOffset = web_number("strokeDashOffset", 0);
    final ObjectProperty<StrokeLineCap> strokeLineCap = web_value("strokeLineCap", StrokeLineCap.SQUARE);
    final ObjectProperty<StrokeLineJoin> strokeLineJoin = web_value("strokeLineJoin", StrokeLineJoin.MITER);
    final ObjectProperty<StrokeType> strokeType = web_value("strokeType", StrokeType.CENTERED);
    /** False draws without anti-aliasing (shape-rendering: crispEdges). */
    final BooleanProperty smooth = web_flag("smooth", true);
    final ObservableList<Double> strokeDashArray = web_list(FXCollections.observableList(new ArrayList<Double>()));

    private static int ids;

    public Shape() {
        getStyleClass().add("shape");
    }

    /** The svg element of the geometry under this parent. */
    public abstract JSObject web_geometry(JSObject parent);

    /** The edge as lines, for clips, path transitions and union, subtract and intersect. */
    public void web_outline(Outline o) { throw new UnsupportedOperationException(getClass().getSimpleName() + " has no outline here"); }

    /** The bounds of the geometry, without the stroke. */
    public double[] web_measure(JSObject shape) { return Gfx.bounds(shape); }

    @Override protected String web_clipPath(double originX, double originY) { return Clips.css(this, originX, originY); }
    @Override protected void web_watchOutline(javafx.beans.InvalidationListener listener, boolean on) {
        web_watch(listener, on);
        Clips.watch(this, listener, on);
    }

    private boolean painted() { return stroke.get() != null && strokeWidth.get() > 0; }

    private double[] widened(JSObject shape) {
        var b = web_measure(shape);
        var out = !painted() || strokeType.get() == StrokeType.INSIDE ? 0 : strokeType.get() == StrokeType.OUTSIDE ? strokeWidth.get() : strokeWidth.get() / 2;
        return new double[] { b[0] - out, b[1] - out, b[2] + 2 * out, b[3] + 2 * out };
    }

    @Override protected double[] web_box() { return widened(web_geometry(Gfx.svg(null, "svg"))); }

    @Override
    protected void web_draw() {
        Dom.clear(web_host);
        var svg = Gfx.svg(web_host, "svg");
        var shape = web_geometry(svg);
        // a stylesheet's -fx-fill, -fx-stroke and -fx-stroke-width win over what Java set, as in JavaFX
        var css = "fill:var(--fx-fill," + (web_fill.get() == null ? "none" : web_fill.get().web_svg(svg)) + ")";
        if (!painted()) css += ";stroke:var(--fx-stroke,none);stroke-width:var(--fx-stroke-width," + strokeWidth.get() + "px)";
        Gfx.css(shape, css);
        if (!smooth.get()) Gfx.set(svg, "shape-rendering", "crispEdges");
        var b = widened(shape);
        web_originX = b[0];
        web_originY = b[1];
        web_spanX = web_originX + b[2];
        web_spanY = web_originY + b[3];
        if (painted()) {
            if (strokeType.get() == StrokeType.CENTERED) stroked(svg, shape, 1);
            else sided(svg);
        }
        Gfx.set(svg, "width", b[2]);
        Gfx.set(svg, "height", b[3]);
        Gfx.viewBox(svg, web_originX, web_originY, Math.max(b[2], 0.001), Math.max(b[3], 0.001));
        Gfx.set(svg, "style", "display:block;overflow:visible");
    }

    /** An inside or outside stroke: a stroke of twice the width, cut to the shape or to all around it. */
    private void sided(JSObject svg) {
        var inside = strokeType.get() == StrokeType.INSIDE;
        var id = "jfx-side" + ++ids;
        var cut = Gfx.svg(svg, inside ? "clipPath" : "mask");
        Gfx.set(cut, "id", id);
        if (!inside) {
            var reach = 4 * strokeWidth.get() * Math.max(1, strokeMiterLimit.get());
            Gfx.set(cut, "maskUnits", "userSpaceOnUse");
            var all = Gfx.svg(cut, "rect");
            for (var e : new JSObject[] { cut, all }) {
                Gfx.set(e, "x", web_originX - reach);
                Gfx.set(e, "y", web_originY - reach);
                Gfx.set(e, "width", web_spanX - web_originX + 2 * reach);
                Gfx.set(e, "height", web_spanY - web_originY + 2 * reach);
            }
            Gfx.set(all, "fill", "white");
        }
        var hole = web_geometry(cut);
        if (!inside) Gfx.set(hole, "fill", "black");
        var edge = web_geometry(svg);
        Gfx.set(edge, "fill", "none");
        Gfx.set(edge, inside ? "clip-path" : "mask", "url(#" + id + ")");
        stroked(svg, edge, 2);
    }

    private void stroked(JSObject svg, JSObject shape, double times) {
        Gfx.css(shape, "stroke:var(--fx-stroke," + stroke.get().web_svg(svg) + ");stroke-width:"
            + (times == 1 ? "var(--fx-stroke-width," + strokeWidth.get() + "px)" : strokeWidth.get() * times + "px"));
        Gfx.set(shape, "stroke-linecap", strokeLineCap.get().web_css);
        Gfx.set(shape, "stroke-linejoin", strokeLineJoin.get().web_css);
        Gfx.set(shape, "stroke-miterlimit", strokeMiterLimit.get());
        if (strokeDashArray.isEmpty()) return;
        var dashes = new StringBuilder();
        for (var d : strokeDashArray) dashes.append(d.doubleValue()).append(' ');
        Gfx.set(shape, "stroke-dasharray", dashes.toString());
        Gfx.set(shape, "stroke-dashoffset", strokeDashOffset.get());
    }

    /** The area of both, of the fills only: strokes do not count. The result is a new, black shape made of straight lines. */
    public static Shape union(Shape a, Shape b) { return Areas.combine(a, b, Areas.UNION); }

    public static Shape subtract(Shape a, Shape b) { return Areas.combine(a, b, Areas.SUBTRACT); }

    public static Shape intersect(Shape a, Shape b) { return Areas.combine(a, b, Areas.INTERSECT); }

    public final ObjectProperty<Paint> fillProperty() { return web_fill; }
    public final Paint getFill() { return web_fill.get(); }
    public final void setFill(Paint value) { web_fill.set(value); }
    public final ObjectProperty<Paint> strokeProperty() { return stroke; }
    public final Paint getStroke() { return stroke.get(); }
    public final void setStroke(Paint value) { stroke.set(value); }
    public final DoubleProperty strokeWidthProperty() { return strokeWidth; }
    public final double getStrokeWidth() { return strokeWidth.get(); }
    public final void setStrokeWidth(double value) { strokeWidth.set(value); }
    public final DoubleProperty strokeMiterLimitProperty() { return strokeMiterLimit; }
    public final double getStrokeMiterLimit() { return strokeMiterLimit.get(); }
    public final void setStrokeMiterLimit(double value) { strokeMiterLimit.set(value); }
    public final DoubleProperty strokeDashOffsetProperty() { return strokeDashOffset; }
    public final double getStrokeDashOffset() { return strokeDashOffset.get(); }
    public final void setStrokeDashOffset(double value) { strokeDashOffset.set(value); }
    public final ObjectProperty<StrokeLineCap> strokeLineCapProperty() { return strokeLineCap; }
    public final void setStrokeLineCap(StrokeLineCap value) { strokeLineCap.set(value); }
    public final StrokeLineCap getStrokeLineCap() { return strokeLineCap.get(); }
    public final ObjectProperty<StrokeLineJoin> strokeLineJoinProperty() { return strokeLineJoin; }
    public final void setStrokeLineJoin(StrokeLineJoin value) { strokeLineJoin.set(value); }
    public final StrokeLineJoin getStrokeLineJoin() { return strokeLineJoin.get(); }
    public final ObjectProperty<StrokeType> strokeTypeProperty() { return strokeType; }
    public final void setStrokeType(StrokeType value) { strokeType.set(value); }
    public final StrokeType getStrokeType() { return strokeType.get(); }
    public final ObservableList<Double> getStrokeDashArray() { return strokeDashArray; }
    public final BooleanProperty smoothProperty() { return smooth; }
    public final boolean isSmooth() { return smooth.get(); }
    public final void setSmooth(boolean value) { smooth.set(value); }
}
