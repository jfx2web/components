package jfx2web;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** The browser's canvas, drawn on through getGraphicsContext2D(), before or after it is shown. */
public class Canvas extends Graphic {
    final DoubleProperty width = sized("width"), height = sized("height");
    final JSObject canvas = Gfx.html(null, "canvas");
    /** Pixels of the canvas per CSS pixel, so that it is sharp on a dense screen. */
    final double scale = CanvasCalls.density();
    private GraphicsContext context;

    public Canvas() { this(0, 0); }

    public Canvas(double width, double height) {
        getStyleClass().add("canvas");
        this.width.set(width);
        this.height.set(height);
    }

    private DoubleProperty sized(String name) {
        var p = number(name, 0);
        p.addListener(o -> resize());
        return p;
    }

    /** A new size keeps what was drawn, as in JavaFX. */
    private void resize() {
        if (width == null || height == null || canvas == null) return;
        CanvasCalls.resize(canvas, width.get(), height.get(), scale);
        if (context != null) context.restate();
    }

    public GraphicsContext getGraphicsContext2D() {
        if (context == null) context = new GraphicsContext(this);
        return context;
    }

    @Override protected double[] box() { return new double[] { 0, 0, width.get(), height.get() }; }

    @Override
    protected void draw() {
        Dom.append(host, canvas);
        Dom.style(canvas, "display", "block");
        originX = 0;
        originY = 0;
        spanX = width.get();
        spanY = height.get();
    }

    public final DoubleProperty widthProperty() { return width; }
    public final double getWidth() { return width.get(); }
    public final void setWidth(double value) { width.set(value); }
    public final DoubleProperty heightProperty() { return height; }
    public final double getHeight() { return height.get(); }
    public final void setHeight(double value) { height.set(value); }
}
