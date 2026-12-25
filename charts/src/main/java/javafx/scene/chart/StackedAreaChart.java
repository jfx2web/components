package javafx.scene.chart;

import jfx2web.LegendItem;
import jfx2web.Points;
import jfx2web.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javafx.collections.ObservableList;
import jfx2web.modena.AreaChartCss;

/** Areas on top of each other: each series is added to the ones before it. */
public class StackedAreaChart<X, Y> extends XYChart<X, Y> {
    public StackedAreaChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public StackedAreaChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("stacked-area-chart");
        Theme.needs("area-chart", AreaChartCss::rules);
        web_start(data);
    }

    @Override public String web_dataClass() { return "chart-area-symbol"; }

    @Override
    void web_restyle() {
        super.web_restyle();
        Points.restyle(this);
    }

    /** The sum after each series, by the x value's order: its number, or its place among the categories. */
    private List<TreeMap<Double, Double>> sums(boolean shown) {
        var all = new ArrayList<TreeMap<Double, Double>>();
        var below = new TreeMap<Double, Double>();
        for (var s : web_series()) {
            var own = new TreeMap<Double, Double>();
            for (var d : s.getData()) own.put(web_xAxis.toNumericValue(d.getXValue()), number(shown ? d.currentY.get() : d.getYValue()));
            var sum = new TreeMap<Double, Double>();
            for (var x : below.keySet()) sum.put(x, at(below, x) + at(own, x));
            for (var x : own.keySet()) sum.put(x, at(below, x) + at(own, x));
            all.add(sum);
            below = sum;
        }
        return all;
    }

    private static double number(Object value) { return value instanceof Number n ? n.doubleValue() : 0; }

    /** The value on the line through the points, 0 outside them. */
    private static double at(TreeMap<Double, Double> line, double x) {
        Map.Entry<Double, Double> before = line.floorEntry(x), after = line.ceilingEntry(x);
        if (before == null || after == null) return 0;
        if (before.getKey().equals(after.getKey())) return before.getValue();
        return before.getValue() + (after.getValue() - before.getValue()) * (x - before.getKey()) / (after.getKey() - before.getKey());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void updateAxisRange() {
        super.updateAxisRange();
        if (!web_yAxis.isAutoRanging()) return;
        var values = new ArrayList<Number>();
        for (var sum : sums(false)) values.addAll(sum.values());
        ((Axis<Number>) web_yAxis).invalidateRange(values);
    }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        Points.areaNode(this, series, seriesIndex);
        for (var i = 0; i < series.getData().size(); i++) Points.add(this, series, i, series.getData().get(i), true);
    }

    @Override protected void seriesRemoved(Series<X, Y> series) { Points.seriesRemoved(this, series); }
    @Override protected void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item) { Points.add(this, series, itemIndex, item, true); }
    @Override protected void dataItemRemoved(Data<X, Y> item, Series<X, Y> series) { Points.remove(this, item); }
    @Override protected void dataItemChanged(Data<X, Y> item) {}

    @SuppressWarnings("unchecked")
    @Override
    protected void layoutPlotChildren() {
        var sums = sums(true);
        var up = (Axis<Number>) web_yAxis;
        var zero = up.getDisplayPosition(0);
        List<double[]> below = null;
        for (var i = 0; i < sums.size(); i++) {
            var series = web_series().get(i);
            var sum = sums.get(i);
            var points = new ArrayList<double[]>();
            for (var e : sum.entrySet()) points.add(new double[] { place(e.getKey()), up.getDisplayPosition(e.getValue()) });
            Points.area(series, points, below, zero);
            for (var d : series.getData()) {
                var value = sum.get(web_xAxis.toNumericValue(d.getXValue()));
                Points.place(this, d, web_xAxis.getDisplayPosition(d.getXValue()), value == null ? Double.NaN : up.getDisplayPosition(value));
            }
            if (!points.isEmpty()) below = points;
        }
    }

    private double place(double x) {
        if (web_xAxis instanceof CategoryAxis c) return c.first + x * c.spacing;
        return ((NumberAxis) web_xAxis).getDisplayPosition(x);
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-area-symbol", " area-legend-symbol"); }
}
