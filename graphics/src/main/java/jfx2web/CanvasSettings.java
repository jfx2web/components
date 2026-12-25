package jfx2web;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Paint;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayDeque;
import org.teavm.jso.JSObject;

/** GraphicsContext's state and transforms. */
public abstract class CanvasSettings {
    final Canvas canvas;
    public final JSObject web_g;
    public CanvasState web_state = new CanvasState();
    private final ArrayDeque<CanvasState> saved = new ArrayDeque<>();

    CanvasSettings(Canvas canvas) {
        this.canvas = canvas;
        web_g = CanvasCalls.context(canvas.web_canvas);
        CanvasCalls.transform(web_g, canvas.web_scale, 0, 0, canvas.web_scale, 0, 0, true);
        web_restate();
    }

    /** Writes the whole state into the context. */
    public final void web_restate() {
        setLineWidth(web_state.lineWidth);
        setGlobalAlpha(web_state.alpha);
        setMiterLimit(web_state.miterLimit);
        setLineCap(web_state.cap);
        setLineJoin(web_state.join);
        setFont(web_state.font);
        setTextAlign(web_state.align);
        setTextBaseline(web_state.baseline);
        setLineDashes(web_state.dashes);
        setLineDashOffset(web_state.dashOffset);
    }

    public Canvas getCanvas() { return canvas; }

    public void save() {
        saved.push(web_state.copy());
        CanvasCalls.call(web_g, "save");
    }

    public void restore() {
        if (saved.isEmpty()) return;
        web_state = saved.pop();
        CanvasCalls.call(web_g, "restore");
    }

    public void setFill(Paint value) { web_state.fill = value; }
    public Paint getFill() { return web_state.fill; }
    public void setStroke(Paint value) { web_state.stroke = value; }
    public Paint getStroke() { return web_state.stroke; }
    public void setLineWidth(double value) { CanvasCalls.put(web_g, "lineWidth", web_state.lineWidth = value); }
    public double getLineWidth() { return web_state.lineWidth; }
    public void setGlobalAlpha(double value) { CanvasCalls.put(web_g, "globalAlpha", web_state.alpha = value); }
    public double getGlobalAlpha() { return web_state.alpha; }
    public void setMiterLimit(double value) { CanvasCalls.put(web_g, "miterLimit", web_state.miterLimit = value); }
    public void setLineCap(StrokeLineCap value) { CanvasCalls.put(web_g, "lineCap", (web_state.cap = value).web_css); }
    public void setLineJoin(StrokeLineJoin value) { CanvasCalls.put(web_g, "lineJoin", (web_state.join = value).web_css); }
    public void setFont(Font value) { CanvasCalls.put(web_g, "font", (web_state.font = value).web_css()); }
    public Font getFont() { return web_state.font; }
    public void setTextAlign(TextAlignment value) { CanvasCalls.put(web_g, "textAlign", (web_state.align = value).web_anchor.equals("middle") ? "center" : value.web_anchor); }

    public void setTextBaseline(VPos value) {
        web_state.baseline = value;
        CanvasCalls.put(web_g, "textBaseline", switch (value) { case TOP -> "top"; case CENTER -> "middle"; case BOTTOM -> "bottom"; case BASELINE -> "alphabetic"; });
    }

    public void setLineDashes(double... dashes) { CanvasCalls.dashes(web_g, web_state.dashes = dashes == null ? new double[0] : dashes.clone()); }
    public void setLineDashOffset(double value) { CanvasCalls.put(web_g, "lineDashOffset", web_state.dashOffset = value); }

    public void translate(double x, double y) { CanvasCalls.call(web_g, "translate", x, y); }
    public void scale(double x, double y) { CanvasCalls.call(web_g, "scale", x, y); }
    public void rotate(double degrees) { transform(Math.cos(Math.toRadians(degrees)), Math.sin(Math.toRadians(degrees)), -Math.sin(Math.toRadians(degrees)), Math.cos(Math.toRadians(degrees)), 0, 0); }
    public void transform(double mxx, double myx, double mxy, double myy, double mxt, double myt) { CanvasCalls.transform(web_g, mxx, myx, mxy, myy, mxt, myt, false); }

    public void setTransform(double mxx, double myx, double mxy, double myy, double mxt, double myt) {
        var s = canvas.web_scale;
        CanvasCalls.transform(web_g, mxx * s, myx * s, mxy * s, myy * s, mxt * s, myt * s, true);
    }
}
