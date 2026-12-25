package jfx2web;

import javafx.scene.shape.ArcType;

/** An elliptical arc as svg path data; angles in degrees, counterclockwise from three o'clock, as in JavaFX. */
public final class ArcPath {
    private ArcPath() {}

    public static String of(double cx, double cy, double rx, double ry, double start, double length, ArcType type) {
        var sweep = Math.max(-360, Math.min(360, length));
        var d = new StringBuilder("M").append(point(cx, cy, rx, ry, start));
        var half = " A" + rx + " " + ry + " 0 0 " + (sweep > 0 ? 0 : 1) + " ";
        d.append(half).append(point(cx, cy, rx, ry, start + sweep / 2)).append(half).append(point(cx, cy, rx, ry, start + sweep));
        if (type == ArcType.ROUND) d.append(" L").append(cx).append(' ').append(cy).append(" Z");
        else if (type == ArcType.CHORD) d.append(" Z");
        return d.toString();
    }

    static String point(double cx, double cy, double rx, double ry, double degrees) {
        var a = Math.toRadians(degrees);
        return (cx + rx * Math.cos(a)) + " " + (cy - ry * Math.sin(a));
    }
}
