package jfx2web;

import java.util.ArrayList;
import java.util.List;

/** A shape's edge as runs of points, curves cut into lines no further than a twentieth of a pixel from them. */
final class Outline {
    static final double TOLERANCE = 0.05;

    final List<List<double[]>> loops = new ArrayList<>();
    final List<Boolean> closed = new ArrayList<>();
    private List<double[]> run;
    private double x, y, startX, startY;

    void move(double toX, double toY) {
        run = null;
        x = startX = toX;
        y = startY = toY;
    }

    void line(double toX, double toY) {
        if (run == null) {
            run = new ArrayList<>();
            run.add(new double[] { x, y });
            loops.add(run);
            closed.add(false);
        }
        if (toX != x || toY != y) run.add(new double[] { toX, toY });
        x = toX;
        y = toY;
    }

    void horizontal(double toX) { line(toX, y); }
    void vertical(double toY) { line(x, toY); }

    void close() {
        if (run != null) closed.set(closed.size() - 1, true);
        move(startX, startY);
    }

    void quad(double cx, double cy, double toX, double toY) {
        cubic(x + (cx - x) * 2 / 3, y + (cy - y) * 2 / 3, toX + (cx - toX) * 2 / 3, toY + (cy - toY) * 2 / 3, toX, toY);
    }

    void cubic(double x1, double y1, double x2, double y2, double toX, double toY) {
        double fromX = x, fromY = y;
        var bend = Math.max(Math.hypot(fromX - 2 * x1 + x2, fromY - 2 * y1 + y2), Math.hypot(x1 - 2 * x2 + toX, y1 - 2 * y2 + toY));
        var parts = Math.max(1, (int) Math.ceil(Math.sqrt(0.75 * bend / TOLERANCE)));
        for (var i = 1; i <= parts; i++) {
            double t = (double) i / parts, r = 1 - t;
            line(r * r * r * fromX + 3 * r * r * t * x1 + 3 * r * t * t * x2 + t * t * t * toX,
                r * r * r * fromY + 3 * r * r * t * y1 + 3 * r * t * t * y2 + t * t * t * toY);
        }
    }

    /** Part of an ellipse turned by {@code rotation}: from angle {@code start} over {@code sweep}, both in radians, y downwards. */
    void ellipse(double cx, double cy, double rx, double ry, double rotation, double start, double sweep) {
        var r = Math.max(Math.abs(rx), Math.abs(ry));
        var step = r <= TOLERANCE ? Math.PI / 2 : 2 * Math.acos(1 - TOLERANCE / r);
        var parts = Math.max(2, (int) Math.ceil(Math.abs(sweep) / step));
        double cos = Math.cos(rotation), sin = Math.sin(rotation);
        for (var i = 0; i <= parts; i++) {
            var a = start + sweep * i / parts;
            double u = rx * Math.cos(a), v = ry * Math.sin(a);
            line(cx + u * cos - v * sin, cy + u * sin + v * cos);
        }
    }

    /** An svg arc: radii, the turn of the ellipse in degrees, the two flags, the end. */
    void arc(double rx, double ry, double turn, boolean large, boolean sweep, double toX, double toY) {
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        if (rx == 0 || ry == 0 || toX == x && toY == y) {
            line(toX, toY);
            return;
        }
        double rotation = Math.toRadians(turn), cos = Math.cos(rotation), sin = Math.sin(rotation);
        double hx = (x - toX) / 2, hy = (y - toY) / 2, u = cos * hx + sin * hy, v = -sin * hx + cos * hy;
        var grow = u * u / (rx * rx) + v * v / (ry * ry);
        if (grow > 1) {
            rx *= Math.sqrt(grow);
            ry *= Math.sqrt(grow);
        }
        var top = rx * rx * ry * ry - rx * rx * v * v - ry * ry * u * u;
        var k = Math.sqrt(Math.max(0, top / (rx * rx * v * v + ry * ry * u * u))) * (large == sweep ? -1 : 1);
        double cu = k * rx * v / ry, cv = -k * ry * u / rx;
        double cx = cos * cu - sin * cv + (x + toX) / 2, cy = sin * cu + cos * cv + (y + toY) / 2;
        var from = Math.atan2((v - cv) / ry, (u - cu) / rx);
        var round = Math.atan2((-v - cv) / ry, (-u - cu) / rx) - from;
        if (sweep && round < 0) round += 2 * Math.PI;
        if (!sweep && round > 0) round -= 2 * Math.PI;
        ellipse(cx, cy, rx, ry, rotation, from, round);
    }

    Outline moved(Matrix m) {
        for (var loop : loops) for (var i = 0; i < loop.size(); i++) loop.set(i, m.apply(loop.get(i)[0], loop.get(i)[1]));
        return this;
    }

    double[] box() {
        double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var loop : loops) for (var p : loop) {
            left = Math.min(left, p[0]);
            top = Math.min(top, p[1]);
            right = Math.max(right, p[0]);
            bottom = Math.max(bottom, p[1]);
        }
        return right < left ? new double[4] : new double[] { left, top, right - left, bottom - top };
    }

    /** As svg path data; {@code all} closes every run, as a fill does. */
    String data(boolean all) {
        var d = new StringBuilder();
        for (var i = 0; i < loops.size(); i++) {
            var command = 'M';
            for (var p : loops.get(i)) {
                d.append(command).append(Math.round(p[0] * 1000) / 1000.0).append(' ').append(Math.round(p[1] * 1000) / 1000.0);
                command = 'L';
            }
            if (all || closed.get(i)) d.append('Z');
        }
        return d.toString();
    }

    /** The shape's outline where it is in its parent: its own transforms, scale and turn, translate and layout. */
    static Outline placed(Shape shape) {
        var o = new Outline();
        shape.outline(o);
        var local = Matrix.IDENTITY;
        var list = shape.transformsOrNone();
        if (list != null) for (var transform : list) local = local.times(transform.matrix());
        var box = o.box();
        double cx = box[0] + box[2] / 2, cy = box[1] + box[3] / 2;
        var turned = Matrix.translate(cx, cy).times(Matrix.rotate(shape.getRotate())).times(new Matrix(shape.getScaleX(), 0, 0, shape.getScaleY(), 0, 0))
            .times(Matrix.translate(-cx, -cy));
        return o.moved(Matrix.translate(shape.getLayoutX() + shape.getTranslateX(), shape.getLayoutY() + shape.getTranslateY()).times(turned).times(local));
    }
}
