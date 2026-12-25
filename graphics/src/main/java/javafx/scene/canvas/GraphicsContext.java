package javafx.scene.canvas;

import javafx.scene.image.Image;
import javafx.scene.paint.Paint;
import javafx.scene.shape.ArcType;
import jfx2web.CanvasCalls;
import jfx2web.CanvasPaths;
import jfx2web.Gfx;

/** JavaFX's drawing calls on the browser's canvas. The shape calls use a path of their own and so replace the current one. */
public final class GraphicsContext extends CanvasPaths {
    GraphicsContext(Canvas canvas) { super(canvas); }

    public void clearRect(double x, double y, double w, double h) { CanvasCalls.call(web_g, "clearRect", x, y, w, h); }

    public void fillRect(double x, double y, double w, double h) {
        web_paint(web_state.fill, "fillStyle", x, y, w, h);
        CanvasCalls.call(web_g, "fillRect", x, y, w, h);
    }

    public void strokeRect(double x, double y, double w, double h) {
        web_paint(web_state.stroke, "strokeStyle", x, y, w, h);
        CanvasCalls.call(web_g, "strokeRect", x, y, w, h);
    }

    public void fillRoundRect(double x, double y, double w, double h, double arcWidth, double arcHeight) {
        round(x, y, w, h, arcWidth, arcHeight);
        fill();
    }

    public void strokeRoundRect(double x, double y, double w, double h, double arcWidth, double arcHeight) {
        round(x, y, w, h, arcWidth, arcHeight);
        stroke();
    }

    private void round(double x, double y, double w, double h, double arcWidth, double arcHeight) {
        beginPath();
        moveTo(x, y);
        moveTo(x + w, y + h);
        CanvasCalls.call(web_g, "beginPath");
        CanvasCalls.roundRect(web_g, x, y, w, h, arcWidth / 2, arcHeight / 2);
    }

    public void fillOval(double x, double y, double w, double h) {
        fillArc(x, y, w, h, 0, 360, ArcType.OPEN);
    }

    public void strokeOval(double x, double y, double w, double h) {
        strokeArc(x, y, w, h, 0, 360, ArcType.OPEN);
    }

    public void fillArc(double x, double y, double w, double h, double startAngle, double arcExtent, ArcType closure) {
        arcPath(x, y, w, h, startAngle, arcExtent, closure);
        fill();
    }

    public void strokeArc(double x, double y, double w, double h, double startAngle, double arcExtent, ArcType closure) {
        arcPath(x, y, w, h, startAngle, arcExtent, closure);
        stroke();
    }

    private void arcPath(double x, double y, double w, double h, double start, double extent, ArcType closure) {
        beginPath();
        if (closure == ArcType.ROUND) moveTo(x + w / 2, y + h / 2);
        arc(x + w / 2, y + h / 2, w / 2, h / 2, start, extent);
        if (closure != ArcType.OPEN) closePath();
    }

    public void strokeLine(double x1, double y1, double x2, double y2) {
        beginPath();
        moveTo(x1, y1);
        lineTo(x2, y2);
        stroke();
    }

    public void fillPolygon(double[] xPoints, double[] yPoints, int count) {
        points(xPoints, yPoints, count);
        closePath();
        fill();
    }

    public void strokePolygon(double[] xPoints, double[] yPoints, int count) {
        points(xPoints, yPoints, count);
        closePath();
        stroke();
    }

    public void strokePolyline(double[] xPoints, double[] yPoints, int count) {
        points(xPoints, yPoints, count);
        stroke();
    }

    private void points(double[] x, double[] y, int count) {
        beginPath();
        for (var i = 0; i < count; i++)
            if (i == 0) moveTo(x[i], y[i]);
            else lineTo(x[i], y[i]);
    }

    public void fillText(String text, double x, double y) { write(text, x, y, web_state.fill, "fillStyle", true); }
    public void strokeText(String text, double x, double y) { write(text, x, y, web_state.stroke, "strokeStyle", false); }

    private void write(String text, double x, double y, Paint paint, String property, boolean filled) {
        web_paint(paint, property, x, y - web_state.font.getSize(), Gfx.textWidth(text, web_state.font.web_css()), web_state.font.getSize());
        CanvasCalls.text(web_g, text, x, y, filled);
    }

    /** A picture that has not arrived yet draws nothing. */
    public void drawImage(Image image, double x, double y) { drawImage(image, x, y, image.getWidth(), image.getHeight()); }

    public void drawImage(Image image, double x, double y, double w, double h) {
        drawImage(image, 0, 0, image.getWidth(), image.getHeight(), x, y, w, h);
    }

    /** The source rectangle is in the image's own size, which is the requested one when one was asked for. */
    public void drawImage(Image image, double sx, double sy, double sw, double sh, double dx, double dy, double dw, double dh) {
        if (image.getWidth() <= 0) return;
        var kx = CanvasCalls.size(image.web_drawable(), image.getUrl() == null ? "width" : "naturalWidth") / image.getWidth();
        var ky = CanvasCalls.size(image.web_drawable(), image.getUrl() == null ? "height" : "naturalHeight") / image.getHeight();
        CanvasCalls.image(web_g, image.web_drawable(), sx * kx, sy * ky, sw * kx, sh * ky, dx, dy, dw, dh);
    }
}
