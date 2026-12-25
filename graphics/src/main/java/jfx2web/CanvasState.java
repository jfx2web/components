package jfx2web;

import javafx.geometry.VPos;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** What JavaFX's GraphicsContext remembers between calls, kept for the getters and to put back after a resize. */
public final class CanvasState {
    public Paint fill = Color.BLACK, stroke = Color.BLACK;
    double lineWidth = 1, alpha = 1, miterLimit = 10, dashOffset;
    StrokeLineCap cap = StrokeLineCap.SQUARE;
    StrokeLineJoin join = StrokeLineJoin.MITER;
    public Font font = Font.getDefault();
    TextAlignment align = TextAlignment.LEFT;
    VPos baseline = VPos.BASELINE;
    double[] dashes = {};

    CanvasState copy() {
        var c = new CanvasState();
        c.fill = fill;
        c.stroke = stroke;
        c.lineWidth = lineWidth;
        c.alpha = alpha;
        c.miterLimit = miterLimit;
        c.dashOffset = dashOffset;
        c.cap = cap;
        c.join = join;
        c.font = font;
        c.align = align;
        c.baseline = baseline;
        c.dashes = dashes;
        return c;
    }
}
