package jfx2web;

/** GraphicsContext's paths; their bounds are followed for proportional gradients. */
public abstract class CanvasPaths extends CanvasSettings {
    private double minX, minY, maxX, maxY;

    CanvasPaths(Canvas canvas) {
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

    final void paint(Paint paint, String property, double x, double y, double width, double height) {
        CanvasCalls.put(g, property, paint.canvas(g, x, y, width, height));
    }

    public void beginPath() {
        CanvasCalls.call(g, "beginPath");
        empty();
    }

    public void closePath() { CanvasCalls.call(g, "closePath"); }

    public void moveTo(double x, double y) {
        cover(x, y);
        CanvasCalls.call(g, "moveTo", x, y);
    }

    public void lineTo(double x, double y) {
        cover(x, y);
        CanvasCalls.call(g, "lineTo", x, y);
    }

    public void quadraticCurveTo(double cx, double cy, double x, double y) {
        cover(cx, cy);
        cover(x, y);
        CanvasCalls.call(g, "quadraticCurveTo", cx, cy, x, y);
    }

    public void bezierCurveTo(double c1x, double c1y, double c2x, double c2y, double x, double y) {
        cover(c1x, c1y);
        cover(c2x, c2y);
        cover(x, y);
        CanvasCalls.bezier(g, c1x, c1y, c2x, c2y, x, y);
    }

    public void arcTo(double x1, double y1, double x2, double y2, double radius) {
        cover(x1, y1);
        cover(x2, y2);
        CanvasCalls.arcTo(g, x1, y1, x2, y2, radius);
    }

    /** JavaFX's angles: degrees, counterclockwise from three o'clock. */
    public void arc(double centerX, double centerY, double radiusX, double radiusY, double startAngle, double length) {
        cover(centerX - radiusX, centerY - radiusY);
        cover(centerX + radiusX, centerY + radiusY);
        var sweep = Math.max(-360, Math.min(360, length));
        CanvasCalls.ellipse(g, centerX, centerY, radiusX, radiusY, -Math.toRadians(startAngle), -Math.toRadians(startAngle + sweep), sweep > 0);
    }

    public void rect(double x, double y, double w, double h) {
        cover(x, y);
        cover(x + w, y + h);
        CanvasCalls.call(g, "rect", x, y, w, h);
    }

    public void fill() {
        if (maxX < minX) return;
        paint(state.fill, "fillStyle", minX, minY, maxX - minX, maxY - minY);
        CanvasCalls.call(g, "fill");
    }

    public void stroke() {
        if (maxX < minX) return;
        paint(state.stroke, "strokeStyle", minX, minY, maxX - minX, maxY - minY);
        CanvasCalls.call(g, "stroke");
    }

    public void clip() { CanvasCalls.call(g, "clip"); }
}
