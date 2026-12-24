package luvmlfx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** One bar per category, the series stacked in it: positive values upwards from zero, negative ones downwards. */
public class StackedBarChart<X, Y> extends CategoryChart<X, Y> {
    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public StackedBarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("stacked-bar-chart");
    }

    @Override
    void updateAxisRange() {
        var names = new ArrayList<String>();
        for (var s : series())
            for (var d : s.getData()) names.add(category(d));
        if (categories.isAutoRanging()) categories.data(names);
        if (!values.isAutoRanging()) return;
        var up = new HashMap<String, Double>();
        var down = new HashMap<String, Double>();
        for (var s : series())
            for (var d : s.getData()) (value(d) < 0 ? down : up).merge(category(d), value(d), Double::sum);
        var totals = new ArrayList<Number>(up.values());
        totals.addAll(down.values());
        totals.add(0);
        values.data(totals);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        double space = categories.getCategorySpacing(), thick = space - categoryGap.get();
        Map<String, Double> up = new HashMap<>(), down = new HashMap<>();
        for (var i = 0; i < series().size(); i++) {
            var data = series().get(i).getData();
            for (var j = 0; j < data.size(); j++) {
                var name = category(data.get(j));
                var at = categories.getDisplayPosition(name);
                if (Double.isNaN(at)) continue;
                var v = value(data.get(j));
                var sums = v < 0 ? down : up;
                var from = sums.getOrDefault(name, 0.0);
                sums.put(name, from + v);
                bar(plot, i, j, v, values.getDisplayPosition(from), values.getDisplayPosition(from + v), at - thick / 2, thick);
            }
        }
    }
}
