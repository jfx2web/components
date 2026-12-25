package jfx2web;

import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Paint;

/** GraphicsContext's paths; their bounds are followed for proportional gradients. */
public abstract class CanvasPaths extends CanvasSettings {
    private double minX, minY, maxX, maxY;

    public CanvasPaths(Canvas canvas) {
        super(canvas);
        empty();
    }

    private void empty() {
        minX = minY = Double.MAX_VALUE;
        maxX = maxY = -Double.MAX_VALUE;
    }

    private void cover(double x, double y) {
        minX = Math.min(minX, x);
        minY = Math.min(minY, y);
        maxX = Math.max(maxX, x);
        maxY = Math.max(maxY, y);
    }

    public final void web_paint(Paint paint, String property, double x, double y, double width, double height) {
        CanvasCalls.put(web_g, property, paint.web_canvas(web_g, x, y, width, height));
    }

    public void beginPath() {
        CanvasCalls.call(web_g, "beginPath");
        empty();
    }

    public void closePath() { CanvasCalls.call(web_g, "closePath"); }

    public void moveTo(double x, double y) {
        cover(x, y);
        CanvasCalls.call(web_g, "moveTo", x, y);
    }

    public void lineTo(double x, double y) {
        cover(x, y);
        CanvasCalls.call(web_g, "lineTo", x, y);
    }

    public void quadraticCurveTo(double cx, double cy, double x, double y) {
        cover(cx, cy);
        cover(x, y);
        CanvasCalls.call(web_g, "quadraticCurveTo", cx, cy, x, y);
    }

    public void bezierCurveTo(double c1x, double c1y, double c2x, double c2y, double x, double y) {
        cover(c1x, c1y);
        cover(c2x, c2y);
        cover(x, y);
        CanvasCalls.bezier(web_g, c1x, c1y, c2x, c2y, x, y);
    }

    public void arcTo(double x1, double y1, double x2, double y2, double radius) {
        cover(x1, y1);
        cover(x2, y2);
        CanvasCalls.arcTo(web_g, x1, y1, x2, y2, radius);
    }

    /** JavaFX's angles: degrees, counterclockwise from three o'clock. */
    public void arc(double centerX, double centerY, double radiusX, double radiusY, double startAngle, double length) {
        cover(centerX - radiusX, centerY - radiusY);
        cover(centerX + radiusX, centerY + radiusY);
        var sweep = Math.max(-360, Math.min(360, length));
        CanvasCalls.ellipse(web_g, centerX, centerY, radiusX, radiusY, -Math.toRadians(startAngle), -Math.toRadians(startAngle + sweep), sweep > 0);
    }

    public void rect(double x, double y, double w, double h) {
        cover(x, y);
        cover(x + w, y + h);
        CanvasCalls.call(web_g, "rect", x, y, w, h);
    }

    public void fill() {
        if (maxX < minX) return;
        web_paint(web_state.fill, "fillStyle", minX, minY, maxX - minX, maxY - minY);
        CanvasCalls.call(web_g, "fill");
    }

    public void stroke() {
        if (maxX < minX) return;
        web_paint(web_state.stroke, "strokeStyle", minX, minY, maxX - minX, maxY - minY);
        CanvasCalls.call(web_g, "stroke");
    }

    public void clip() { CanvasCalls.call(web_g, "clip"); }
}
