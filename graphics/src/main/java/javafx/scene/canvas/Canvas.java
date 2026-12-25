package javafx.scene.canvas;

import jfx2web.CanvasCalls;
import jfx2web.Dom;
import jfx2web.Gfx;
import jfx2web.Graphic;

import javafx.beans.property.DoubleProperty;
import org.teavm.jso.JSObject;

/** The browser's canvas, drawn on through getGraphicsContext2D(), before or after it is shown. */
public class Canvas extends Graphic {
    final DoubleProperty width = sized("width"), height = sized("height");
    public final JSObject web_canvas = Gfx.html(null, "canvas");
    /** Pixels of the canvas per CSS pixel, so that it is sharp on a dense screen. */
    public final double web_scale = CanvasCalls.density();
    private GraphicsContext context;

    public Canvas() { this(0, 0); }

    public Canvas(double width, double height) {
        getStyleClass().add("canvas");
        this.width.set(width);
        this.height.set(height);
    }

    private DoubleProperty sized(String name) {
        var p = web_number(name, 0);
        p.addListener(o -> resize());
        return p;
    }

    /** A new size keeps what was drawn, as in JavaFX. */
    private void resize() {
        if (width == null || height == null || web_canvas == null) return;
        CanvasCalls.resize(web_canvas, width.get(), height.get(), web_scale);
        if (context != null) context.web_restate();
    }

    public GraphicsContext getGraphicsContext2D() {
        if (context == null) context = new GraphicsContext(this);
        return context;
    }

    @Override protected double[] web_box() { return new double[] { 0, 0, width.get(), height.get() }; }

    @Override
    protected void web_draw() {
        Dom.append(web_host, web_canvas);
        Dom.style(web_canvas, "display", "block");
        web_originX = 0;
        web_originY = 0;
        web_spanX = width.get();
        web_spanY = height.get();
    }

    public final DoubleProperty widthProperty() { return width; }
    public final double getWidth() { return width.get(); }
    public final void setWidth(double value) { width.set(value); }
    public final DoubleProperty heightProperty() { return height; }
    public final double getHeight() { return height.get(); }
    public final void setHeight(double value) { height.set(value); }
}
