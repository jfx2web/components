package jfx2web;

import java.util.ArrayDeque;
import org.teavm.jso.JSObject;

/** GraphicsContext's state and transforms. */
public abstract class CanvasSettings {
    final Canvas canvas;
    final JSObject g;
    CanvasState state = new CanvasState();
    private final ArrayDeque<CanvasState> saved = new ArrayDeque<>();

    CanvasSettings(Canvas canvas) {
        this.canvas = canvas;
        g = CanvasCalls.context(canvas.canvas);
        CanvasCalls.transform(g, canvas.scale, 0, 0, canvas.scale, 0, 0, true);
        restate();
    }

    /** Writes the whole state into the context. */
    final void restate() {
        setLineWidth(state.lineWidth);
        setGlobalAlpha(state.alpha);
        setMiterLimit(state.miterLimit);
        setLineCap(state.cap);
        setLineJoin(state.join);
        setFont(state.font);
        setTextAlign(state.align);
        setTextBaseline(state.baseline);
        setLineDashes(state.dashes);
        setLineDashOffset(state.dashOffset);
    }

    public Canvas getCanvas() { return canvas; }

    public void save() {
        saved.push(state.copy());
        CanvasCalls.call(g, "save");
    }

    public void restore() {
        if (saved.isEmpty()) return;
        state = saved.pop();
        CanvasCalls.call(g, "restore");
    }

    public void setFill(Paint value) { state.fill = value; }
    public Paint getFill() { return state.fill; }
    public void setStroke(Paint value) { state.stroke = value; }
    public Paint getStroke() { return state.stroke; }
    public void setLineWidth(double value) { CanvasCalls.put(g, "lineWidth", state.lineWidth = value); }
    public double getLineWidth() { return state.lineWidth; }
    public void setGlobalAlpha(double value) { CanvasCalls.put(g, "globalAlpha", state.alpha = value); }
    public double getGlobalAlpha() { return state.alpha; }
    public void setMiterLimit(double value) { CanvasCalls.put(g, "miterLimit", state.miterLimit = value); }
    public void setLineCap(StrokeLineCap value) { CanvasCalls.put(g, "lineCap", (state.cap = value).css); }
    public void setLineJoin(StrokeLineJoin value) { CanvasCalls.put(g, "lineJoin", (state.join = value).css); }
    public void setFont(Font value) { CanvasCalls.put(g, "font", (state.font = value).css()); }
    public Font getFont() { return state.font; }
    public void setTextAlign(TextAlignment value) { CanvasCalls.put(g, "textAlign", (state.align = value).anchor.equals("middle") ? "center" : value.anchor); }

    public void setTextBaseline(VPos value) {
        state.baseline = value;
        CanvasCalls.put(g, "textBaseline", switch (value) { case TOP -> "top"; case CENTER -> "middle"; case BOTTOM -> "bottom"; case BASELINE -> "alphabetic"; });
    }

    public void setLineDashes(double... dashes) { CanvasCalls.dashes(g, state.dashes = dashes == null ? new double[0] : dashes.clone()); }
    public void setLineDashOffset(double value) { CanvasCalls.put(g, "lineDashOffset", state.dashOffset = value); }

    public void translate(double x, double y) { CanvasCalls.call(g, "translate", x, y); }
    public void scale(double x, double y) { CanvasCalls.call(g, "scale", x, y); }
    public void rotate(double degrees) { transform(Math.cos(Math.toRadians(degrees)), Math.sin(Math.toRadians(degrees)), -Math.sin(Math.toRadians(degrees)), Math.cos(Math.toRadians(degrees)), 0, 0); }
    public void transform(double mxx, double myx, double mxy, double myy, double mxt, double myt) { CanvasCalls.transform(g, mxx, myx, mxy, myy, mxt, myt, false); }

    public void setTransform(double mxx, double myx, double mxy, double myy, double mxt, double myt) {
        var s = canvas.scale;
        CanvasCalls.transform(g, mxx * s, myx * s, mxy * s, myy * s, mxt * s, myt * s, true);
    }
}
