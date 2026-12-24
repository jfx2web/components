package jfx2web;

/** What JavaFX's GraphicsContext remembers between calls, kept for the getters and to put back after a resize. */
final class CanvasState {
    Paint fill = Color.BLACK, stroke = Color.BLACK;
    double lineWidth = 1, alpha = 1, miterLimit = 10, dashOffset;
    StrokeLineCap cap = StrokeLineCap.SQUARE;
    StrokeLineJoin join = StrokeLineJoin.MITER;
    Font font = Font.getDefault();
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
