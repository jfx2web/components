package jfx2web;

import javafx.scene.shape.ArcType;

/** One slice: a box over the slice's bounds, clipped to it, so that the stylesheet's background paints it. */
final class PieSlice {
    private PieSlice() {}

    /** Returns the slice's outline, for the border drawn over all of them. */
    static String draw(ChartShape slice, double cx, double cy, double radius, double start, double length) {
        double low = Math.min(start, start + length), high = Math.max(start, start + length);
        var whole = high - low >= 359.999;
        double minX = cx, minY = cy, maxX = cx, maxY = cy;
        var angle = low;
        while (true) {
            var a = Math.toRadians(angle);
            double x = cx + radius * Math.cos(a), y = cy - radius * Math.sin(a);
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            if (angle >= high) break;
            // the next place where the circle reaches furthest, or the end
            angle = Math.min(high, (Math.floor(angle / 90) + 1) * 90);
        }
        var type = whole ? ArcType.CHORD : ArcType.ROUND;
        slice.bounds(minX, minY, maxX - minX, maxY - minY);
        var clip = "path('" + ArcPath.of(cx - minX, cy - minY, radius, radius, start, length, type) + "')";
        slice.web_whenShown(el -> Dom.style(el, "clip-path", clip));
        return ArcPath.of(cx, cy, radius, radius, start, length, type);
    }
}
