package jfx2web;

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
        start(data);
    }

    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data, double categoryGap) {
        this(xAxis, yAxis, data);
        setCategoryGap(categoryGap);
    }

    @Override
    protected void updateAxisRange() {
        var names = new ArrayList<String>();
        for (var s : series())
            for (var d : s.getData()) names.add(category(d));
        if (categories.isAutoRanging()) categories.invalidateRange(names);
        if (!values.isAutoRanging()) return;
        var up = new HashMap<String, Double>();
        var down = new HashMap<String, Double>();
        for (var s : series())
            for (var d : s.getData()) (value(d) < 0 ? down : up).merge(category(d), value(d), Double::sum);
        var totals = new ArrayList<Number>(up.values());
        totals.addAll(down.values());
        totals.add(0);
        values.invalidateRange(totals);
    }

    @Override
    protected void layoutPlotChildren() {
        double space = categories.getCategorySpacing(), thick = space - categoryGap.get();
        Map<String, Double> up = new HashMap<>(), down = new HashMap<>();
        for (var series : series())
            for (var d : series.getData()) {
                var name = category(d);
                var at = categories.getDisplayPosition(name);
                if (Double.isNaN(at)) continue;
                var v = shown(d);
                var sums = value(d) < 0 ? down : up;
                var from = sums.getOrDefault(name, 0.0);
                sums.put(name, from + v);
                bar(d, values.getDisplayPosition(from), values.getDisplayPosition(from + v), at - thick / 2, thick);
            }
    }
}
