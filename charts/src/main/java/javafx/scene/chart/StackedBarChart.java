package javafx.scene.chart;

import jfx2web.CategoryChart;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javafx.collections.ObservableList;

/** One bar per category, the series stacked in it: positive values upwards from zero, negative ones downwards. */
public class StackedBarChart<X, Y> extends CategoryChart<X, Y> {
    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("stacked-bar-chart");
        web_start(data);
    }

    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data, double categoryGap) {
        this(xAxis, yAxis, data);
        setCategoryGap(categoryGap);
    }

    @Override
    protected void updateAxisRange() {
        var names = new ArrayList<String>();
        for (var s : web_series())
            for (var d : s.getData()) names.add(web_category(d));
        if (web_categories.isAutoRanging()) web_categories.invalidateRange(names);
        if (!web_values.isAutoRanging()) return;
        var up = new HashMap<String, Double>();
        var down = new HashMap<String, Double>();
        for (var s : web_series())
            for (var d : s.getData()) (web_value(d) < 0 ? down : up).merge(web_category(d), web_value(d), Double::sum);
        var totals = new ArrayList<Number>(up.values());
        totals.addAll(down.values());
        totals.add(0);
        web_values.invalidateRange(totals);
    }

    @Override
    protected void layoutPlotChildren() {
        double space = web_categories.getCategorySpacing(), thick = space - web_categoryGap.get();
        Map<String, Double> up = new HashMap<>(), down = new HashMap<>();
        for (var series : web_series())
            for (var d : series.getData()) {
                var name = web_category(d);
                var at = web_categories.getDisplayPosition(name);
                if (Double.isNaN(at)) continue;
                var v = web_shown(d);
                var sums = web_value(d) < 0 ? down : up;
                var from = sums.getOrDefault(name, 0.0);
                sums.put(name, from + v);
                web_bar(d, web_values.getDisplayPosition(from), web_values.getDisplayPosition(from + v), at - thick / 2, thick);
            }
    }
}
