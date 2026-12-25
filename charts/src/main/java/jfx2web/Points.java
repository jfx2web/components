package jfx2web;

import javafx.scene.Group;
import javafx.scene.chart.XYChart;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** What the charts with a node at each value share: line, area, scatter and bubble charts. */
public final class Points {
    private Points() {}

    /** Makes the item's node if it has none, classes it and shows it. */
    public static <X, Y> void add(XYChart<X, Y> chart, XYChart.Series<X, Y> series, int index, XYChart.Data<X, Y> item, boolean create) {
        var node = item.getNode();
        if (node == null && create) item.setNode(node = new ChartShape(true));
        if (node == null) return;
        XYChart.web_style(node, chart.web_dataClass(), chart.getData().indexOf(series), index, series.color);
        if (!chart.web_callGetPlotChildren().contains(node)) chart.web_callGetPlotChildren().add(node);
        if (chart.web_callShouldAnimate()) item.fade = Glide.fade(node, 0, 1);
    }

    /** A value added at the end of a line starts where the line ended. */
    public static <X, Y> void grow(XYChart<X, Y> chart, XYChart.Series<X, Y> series, int index, XYChart.Data<X, Y> item) {
        if (!chart.web_callShouldAnimate() || index <= 0 || index != series.getData().size() - 1) return;
        var before = series.getData().get(index - 1);
        item.enter(before.getXValue(), before.getYValue());
    }

    /** Takes the item's node away, fading it out first when the chart animates. */
    public static <X, Y> void remove(XYChart<X, Y> chart, XYChart.Data<X, Y> item) {
        var node = item.getNode();
        if (node == null) return;
        if (!chart.web_callShouldAnimate()) {
            chart.web_callGetPlotChildren().remove(node);
            return;
        }
        var fade = Glide.fade(node, node.getOpacity(), 0);
        fade.setOnFinished(e -> {
            chart.web_callGetPlotChildren().remove(node);
            node.setOpacity(1);
            item.fade = null;
        });
        item.fade = fade;
    }

    /** Puts an item's node on its place; null if the item has none on these axes. */
    public static <X, Y> double[] place(XYChart<X, Y> chart, XYChart.Data<X, Y> item, double x, double y) {
        var node = item.getNode();
        var there = !Double.isNaN(x) && !Double.isNaN(y);
        if (node != null) {
            node.setVisible(there);
            if (there) node.relocate(Math.round(x), Math.round(y));
        }
        return there ? new double[] { x, y } : null;
    }

    /** Places the series' nodes and returns its places in the order of x. */
    public static <X, Y> List<double[]> of(XYChart<X, Y> chart, XYChart.Series<X, Y> series) {
        var points = new ArrayList<double[]>();
        for (var d : series.getData()) {
            var x = d.currentX.get() == null ? Double.NaN : chart.web_xAxis.getDisplayPosition(d.currentX.get());
            var y = d.currentY.get() == null ? Double.NaN : chart.web_yAxis.getDisplayPosition(d.currentY.get());
            var point = place(chart, d, x, y);
            if (point != null) points.add(point);
        }
        points.sort(Comparator.comparingDouble(p -> p[0]));
        return points;
    }

    /** A move to the first place and lines through the others, or lines through all of them when it goes on from a move. */
    public static void lines(List<PathElement> into, List<double[]> points, boolean move) {
        for (var i = 0; i < points.size(); i++) {
            var p = points.get(i);
            into.add(i == 0 && move ? new MoveTo(p[0], p[1]) : new LineTo(p[0], p[1]));
        }
    }

    /** The node of a series drawn as a line with an area under it: fill and stroke. */
    public static <X, Y> void areaNode(XYChart<X, Y> chart, XYChart.Series<X, Y> series, int index) {
        var color = series.color;
        if (series.getNode() == null)
            series.setNode(new Group(new ChartPath(false, "chart-series-area-fill", "series" + index, "default-color" + color),
                new ChartPath(true, "chart-series-area-line", "series" + index, "default-color" + color)));
        chart.web_callGetPlotChildren().add(Math.min(index, chart.web_callGetPlotChildren().size()), series.getNode());
        if (chart.web_callShouldAnimate()) Glide.fade(series.getNode(), 0, 1);
    }

    public static <X, Y> void area(XYChart.Series<X, Y> series, List<double[]> points, List<double[]> below, double zero) {
        if (!(series.getNode() instanceof Group group) || group.getChildren().size() < 2) return;
        var fill = new ArrayList<PathElement>();
        var stroke = new ArrayList<PathElement>();
        if (!points.isEmpty()) {
            lines(stroke, points, true);
            if (below == null) {
                fill.add(new MoveTo(points.get(0)[0], zero));
                lines(fill, points, false);
                fill.add(new LineTo(points.get(points.size() - 1)[0], zero));
            } else {
                lines(fill, points, true);
                for (var i = below.size() - 1; i >= 0; i--) fill.add(new LineTo(below.get(i)[0], below.get(i)[1]));
            }
            fill.add(new ClosePath());
        }
        ((Path) group.getChildren().get(0)).getElements().setAll(fill);
        ((Path) group.getChildren().get(1)).getElements().setAll(stroke);
    }

    /** Numbers the classes of series' paths again, after series came or went. */
    public static <X, Y> void restyle(XYChart<X, Y> chart) {
        for (var i = 0; i < chart.web_series().size(); i++) {
            var series = chart.web_series().get(i);
            if (series.getNode() instanceof ChartPath line) XYChart.web_style(line, "chart-series-line", i, -1, series.color);
            if (series.getNode() instanceof Group group)
                for (var path : group.getChildren())
                    if (path instanceof ChartPath p) XYChart.web_style(p, p.getStyleClass().get(0), i, -1, series.color);
        }
    }

    public static <X, Y> void seriesRemoved(XYChart<X, Y> chart, XYChart.Series<X, Y> series) {
        for (var d : series.getData()) remove(chart, d);
        var node = series.getNode();
        if (node != null) {
            chart.web_callGetPlotChildren().remove(node);
            series.setNode(null);
        }
    }

    public static <X, Y> List<LegendItem> legend(XYChart<X, Y> chart, String kind, String extra) {
        var items = new ArrayList<LegendItem>();
        for (var i = 0; i < chart.web_series().size(); i++)
            items.add(new LegendItem(chart.web_classes(kind, i) + extra, chart.web_series().get(i).getName()));
        return items;
    }
}
