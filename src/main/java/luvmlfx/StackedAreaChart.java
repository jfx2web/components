package luvmlfx;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javafx.collections.ObservableList;
import luvsfx.modena.AreaChartCss;
import org.teavm.jso.JSObject;

/** Areas on top of each other: each series is added to the ones before it. */
public class StackedAreaChart<X> extends XYChart<X, Number> {
    public StackedAreaChart(Axis<X> xAxis, Axis<Number> yAxis) { this(xAxis, yAxis, null); }

    public StackedAreaChart(Axis<X> xAxis, Axis<Number> yAxis, ObservableList<Series<X, Number>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("stacked-area-chart");
        Theme.needs("area-chart", AreaChartCss::rules);
    }

    /** The sum after each series, by the x value's order: its number, or its place among the categories. */
    private List<TreeMap<Double, Double>> sums() {
        var all = new ArrayList<TreeMap<Double, Double>>();
        var below = new TreeMap<Double, Double>();
        for (var s : series()) {
            var own = new TreeMap<Double, Double>();
            for (var d : s.getData()) own.put(xAxis.toNumericValue(d.getXValue()), d.getYValue().doubleValue());
            var sum = new TreeMap<Double, Double>();
            for (var x : below.keySet()) sum.put(x, at(below, x) + at(own, x));
            for (var x : own.keySet()) sum.put(x, at(below, x) + at(own, x));
            all.add(sum);
            below = sum;
        }
        return all;
    }

    /** The value on the line through the points, 0 outside them. */
    private static double at(TreeMap<Double, Double> line, double x) {
        Map.Entry<Double, Double> before = line.floorEntry(x), after = line.ceilingEntry(x);
        if (before == null || after == null) return 0;
        if (before.getKey().equals(after.getKey())) return before.getValue();
        return before.getValue() + (after.getValue() - before.getValue()) * (x - before.getKey()) / (after.getKey() - before.getKey());
    }

    @Override
    void updateAxisRange() {
        super.updateAxisRange();
        if (!yAxis.isAutoRanging()) return;
        var values = new ArrayList<Number>();
        for (var sum : sums()) values.addAll(sum.values());
        yAxis.data(values);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        var sums = sums();
        var below = new ArrayList<double[]>();
        for (var i = 0; i < sums.size(); i++) {
            var points = new ArrayList<double[]>();
            for (var e : sums.get(i).entrySet()) points.add(new double[] { place(e.getKey()), yAxis.getDisplayPosition(e.getValue()) });
            var area = Draw.canvas(plot, width, height);
            if (points.isEmpty()) continue;
            var line = SeriesPoints.line(points);
            var zero = yAxis.getDisplayPosition(0);
            var base = below.isEmpty() ? " L" + points.get(points.size() - 1)[0] + " " + zero + " L" + points.get(0)[0] + " " + zero
                : " L" + SeriesPoints.line(backwards(below)).substring(1);
            Draw.path(area, classes("chart-series-area-fill", i), line + base + " Z");
            Draw.path(area, classes("chart-series-area-line", i), line);
            symbols(plot, i, sums.get(i));
            below = points;
        }
    }

    private static List<double[]> backwards(List<double[]> points) {
        var back = new ArrayList<double[]>();
        for (var i = points.size() - 1; i >= 0; i--) back.add(points.get(i));
        return back;
    }

    private double place(double x) {
        if (xAxis instanceof CategoryAxis c) return c.first + x * c.spacing;
        return ((NumberAxis) xAxis).getDisplayPosition(x);
    }

    private void symbols(JSObject plot, int series, TreeMap<Double, Double> sum) {
        var data = series().get(series).getData();
        for (var i = 0; i < data.size(); i++) {
            var x = xAxis.getDisplayPosition(data.get(i).getXValue());
            var y = yAxis.getDisplayPosition(sum.get(xAxis.toNumericValue(data.get(i).getXValue())));
            var symbol = Draw.box(plot, classes("chart-area-symbol", series) + " data" + i, Math.round(x), Math.round(y));
            Dom.style(symbol, "box-sizing", "content-box");
            Dom.style(symbol, "transform", "translate(-50%, -50%)");
        }
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-area-symbol", " area-legend-symbol"); }
}
