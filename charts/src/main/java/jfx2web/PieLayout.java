package jfx2web;

import javafx.scene.chart.PieChart;

import java.util.ArrayList;
import org.teavm.jso.JSObject;

/** JavaFX's PieChart layout: the radius that leaves room for the labels, the slices, and the labels that do not collide. */
public final class PieLayout {
    private PieLayout() {}


    public static void draw(PieChart chart, double width, double height) {
        var slices = chart.web_slices();
        var total = slices.stream().mapToDouble(s -> Math.abs(s.current.get())).sum();
        var scale = total != 0 ? 360 / total : 0;
        var spots = new ArrayList<PieSpot>();
        var labels = chart.getLabelsVisible() && !slices.isEmpty();
        double start = chart.getStartAngle(), xPad = 0, yPad = 0;
        for (var slice : slices) {
            var s = new PieSpot();
            s.size = (chart.isClockwise() ? -scale : scale) * Math.abs(slice.current.get()) * slice.grown.get();
            s.angle = normal(start + s.size / 2);
            s.sproutX = x(s.angle, chart.getLabelLineLength());
            s.sproutY = y(s.angle, chart.getLabelLineLength());
            s.width = Draw.width(slice.getName(), 12);
            xPad = Math.max(xPad, 2 * (s.width + 6 + Math.abs(s.sproutX)));
            var reach = s.sproutY > 0 ? s.sproutY + 12 * (Draw.LINE - Draw.ASCENT) : s.sproutY - 12 * Draw.ASCENT;
            yPad = Math.max(yPad, 2 * Math.abs(reach));
            spots.add(s);
            start += s.size;
        }
        var radius = Math.min(width - xPad, height - yPad) / 2;
        var shrink = 1.0;
        if (labels && radius < 25) {
            shrink = Math.min((width - 50) / xPad, (height - 50) / yPad);
            if (12 * shrink < 9) {
                labels = false;
                shrink = 1;
            } else radius = 25;
        }
        if (!labels) radius = Math.min(width, height) / 2;
        double cx = width / 2 + 10, cy = height / 2 + 10;
        for (var s : spots) {
            s.startX = cx + x(s.angle, radius);
            s.startY = cy + y(s.angle, radius);
            s.endX = s.startX + s.sproutX * shrink;
            s.endY = s.startY + s.sproutY * shrink;
            var leftward = !(s.angle > -90 && s.angle < 90);
            s.textX = leftward ? s.endX - s.width - 6 : s.endX + 6;
            s.textY = s.endY + 12 * Draw.ASCENT / 2 - 2;
        }
        collide(spots);
        var outlines = new StringBuilder();
        start = chart.getStartAngle();
        chart.web_placeLayer(0, 0, width + 20, height + 20);
        for (var i = 0; i < spots.size(); i++) {
            var size = spots.get(i).size;
            if (slices.get(i).getNode() instanceof ChartShape slice) outlines.append(PieSlice.draw(slice, cx, cy, radius, start, size));
            start += size;
        }
        var svg = Draw.canvas(chart.web_over, width + 20, height + 20);
        Draw.path(svg, "chart-pie-outline", outlines.toString());
        if (labels) labels(svg, chart, spots, shrink);
    }

    private static void labels(JSObject svg, PieChart chart, ArrayList<PieSpot> spots, double shrink) {
        var lines = new StringBuilder();
        for (var i = 0; i < spots.size(); i++) {
            var s = spots.get(i);
            if (!s.shown) continue;
            lines.append('M').append(s.startX).append(' ').append(s.startY).append('L').append(s.endX).append(' ').append(s.endY)
                .append('M').append(s.endX - 2).append(' ').append(s.endY).append("a2 2 0 1 0 4 0a2 2 0 1 0 -4 0");
            Draw.text(svg, "chart-pie-label", s.textX, s.textY, "start", 12 * shrink, chart.web_slices().get(i).getName());
        }
        Draw.path(svg, "chart-pie-label-line", lines.toString());
    }

    /** Of two labels that overlap, the one of the smaller slice is hidden. */
    private static void collide(ArrayList<PieSpot> spots) {
        var tall = (int) (12 * Draw.LINE);
        for (var i = 0; i < spots.size(); i++)
            for (var j = i + 1; j < spots.size(); j++) {
                PieSpot a = spots.get(i), b = spots.get(j);
                var vertical = Math.abs(b.textY - a.textY) - tall < 2;
                var across = a.textX > b.textX ? a.textX - b.textX < b.width : b.textX - a.textX < a.width;
                if (a.shown && b.shown && vertical && across) (Math.abs(a.size) < Math.abs(b.size) ? a : b).shown = false;
            }
    }

    private static double x(double angle, double radius) { return radius * Math.cos(Math.toRadians(-angle)); }
    private static double y(double angle, double radius) { return radius * Math.sin(Math.toRadians(-angle)); }

    private static double normal(double angle) {
        var a = angle % 360;
        return a <= -180 ? a + 360 : a > 180 ? a - 360 : a;
    }
}
