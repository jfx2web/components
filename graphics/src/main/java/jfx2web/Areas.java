package jfx2web;

import javafx.scene.shape.Shape;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/**
 * Union, difference and intersection of two outlines (non-zero fill). Every edge is cut where it meets another, each
 * piece is kept if the result is on one side of it only, and the pieces are joined into loops. Exact for straight
 * edges; curves are within {@link Outline#TOLERANCE} of the true ones.
 */
public final class Areas {
    private Areas() {}

    public static final int UNION = 0, SUBTRACT = 1, INTERSECT = 2;

    private static final double NEAR = 1e-6;

    public static Shape combine(Shape a, Shape b, int op) {
        var first = Outline.placed(a).loops;
        var second = Outline.placed(b).loops;
        return new AreaShape(join(pieces(first, second, op)));
    }

    private static List<double[][]> edges(List<List<double[]>> loops) {
        var edges = new ArrayList<double[][]>();
        for (var loop : loops) for (var i = 0; i < loop.size(); i++) {
            double[] from = loop.get(i), to = loop.get((i + 1) % loop.size());
            if (Math.hypot(to[0] - from[0], to[1] - from[1]) > NEAR) edges.add(new double[][] { from, to });
        }
        return edges;
    }

    /** The boundary of the result as directed edges, with the inside on the same side of each. */
    private static List<double[][]> pieces(List<List<double[]>> first, List<List<double[]>> second, int op) {
        List<double[][]> a = edges(first), b = edges(second), all = new ArrayList<>(a);
        all.addAll(b);
        var cuts = new ArrayList<List<double[]>>();
        for (var i = 0; i < all.size(); i++) cuts.add(new ArrayList<>());
        for (var i = 0; i < all.size(); i++) for (var j = i + 1; j < all.size(); j++) meet(all.get(i), all.get(j), cuts.get(i), cuts.get(j));
        var seen = new HashSet<String>();
        var kept = new ArrayList<double[][]>();
        for (var i = 0; i < all.size(); i++) {
            var edge = all.get(i);
            var points = cuts.get(i);
            points.add(new double[] { edge[0][0], edge[0][1], 0 });
            points.add(new double[] { edge[1][0], edge[1][1], 1 });
            points.sort((p, q) -> Double.compare(p[2], q[2]));
            for (var k = 1; k < points.size(); k++) {
                double[] from = points.get(k - 1), to = points.get(k);
                double dx = to[0] - from[0], dy = to[1] - from[1], length = Math.hypot(dx, dy);
                if (length < 1e-4) continue;
                String p = key(from), q = key(to);
                if (!seen.add(p.compareTo(q) < 0 ? p + q : q + p)) continue;
                double mx = (from[0] + to[0]) / 2, my = (from[1] + to[1]) / 2, nx = -dy / length * 1e-3, ny = dx / length * 1e-3;
                var left = inside(mx + nx, my + ny, a, b, op);
                if (left == inside(mx - nx, my - ny, a, b, op)) continue;
                kept.add(left ? new double[][] { from, to } : new double[][] { to, from });
            }
        }
        return kept;
    }

    private static boolean inside(double x, double y, List<double[][]> a, List<double[][]> b, int op) {
        boolean first = winding(x, y, a) != 0, second = winding(x, y, b) != 0;
        return op == UNION ? first || second : op == INTERSECT ? first && second : first && !second;
    }

    private static int winding(double x, double y, List<double[][]> edges) {
        var turns = 0;
        for (var e : edges) {
            double[] p = e[0], q = e[1];
            var side = (q[0] - p[0]) * (y - p[1]) - (x - p[0]) * (q[1] - p[1]);
            if (p[1] <= y && q[1] > y && side > 0) turns++;
            else if (p[1] > y && q[1] <= y && side < 0) turns--;
        }
        return turns;
    }

    /** Where two edges cross, touch or run along each other: the cut points with how far along each edge they are. */
    private static void meet(double[][] a, double[][] b, List<double[]> onA, List<double[]> onB) {
        double rx = a[1][0] - a[0][0], ry = a[1][1] - a[0][1], sx = b[1][0] - b[0][0], sy = b[1][1] - b[0][1];
        var cross = rx * sy - ry * sx;
        for (var end : b) on(a, end, onA);
        for (var end : a) on(b, end, onB);
        if (Math.abs(cross) < NEAR) return;
        double qx = b[0][0] - a[0][0], qy = b[0][1] - a[0][1], t = (qx * sy - qy * sx) / cross, u = (qx * ry - qy * rx) / cross;
        if (t <= 0 || t >= 1 || u <= 0 || u >= 1) return;
        double x = a[0][0] + t * rx, y = a[0][1] + t * ry;
        onA.add(new double[] { x, y, t });
        onB.add(new double[] { x, y, u });
    }

    private static void on(double[][] edge, double[] point, List<double[]> cuts) {
        double dx = edge[1][0] - edge[0][0], dy = edge[1][1] - edge[0][1], px = point[0] - edge[0][0], py = point[1] - edge[0][1];
        double square = dx * dx + dy * dy, t = (px * dx + py * dy) / square;
        if (t > 0 && t < 1 && Math.abs(px * dy - py * dx) / Math.sqrt(square) < 1e-4) cuts.add(new double[] { point[0], point[1], t });
    }

    private static String key(double[] p) { return Gfx.thousandths(p[0]) + "," + Gfx.thousandths(p[1]) + ";"; }

    private static List<List<double[]>> join(List<double[][]> pieces) {
        var from = new HashMap<String, List<double[][]>>();
        for (var piece : pieces) from.computeIfAbsent(key(piece[0]), k -> new ArrayList<>()).add(piece);
        var loops = new ArrayList<List<double[]>>();
        for (var piece : pieces) {
            var waiting = from.get(key(piece[0]));
            if (!waiting.remove(piece)) continue;
            var loop = new ArrayList<double[]>();
            for (var at = piece; at != null;) {
                loop.add(new double[] { at[0][0], at[0][1] });
                var next = from.get(key(at[1]));
                at = next == null || next.isEmpty() ? null : next.remove(next.size() - 1);
            }
            loops.add(loop);
        }
        return loops;
    }
}
