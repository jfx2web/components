package jfx2web;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/** Bars side by side in each category, one for each series. */
public class BarChart<X, Y> extends CategoryChart<X, Y> {
    final DoubleProperty barGap = observed(new SimpleDoubleProperty(this, "barGap", 4));

    public BarChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public BarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("bar-chart");
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        double space = categories.getCategorySpacing(), gap = barGap.get(), group = categoryGap.get();
        var thick = (space - group + gap) / Math.max(1, series().size()) - gap;
        if (thick <= 0) thick = 1;
        var zero = values.low > 0 ? values.getDisplayPosition(values.low) : values.getZeroPosition();
        if (Double.isNaN(zero)) zero = values.getDisplayPosition(values.high);
        for (var i = 0; i < series().size(); i++) {
            var data = series().get(i).getData();
            for (var j = 0; j < data.size(); j++) {
                var at = categories.getDisplayPosition(category(data.get(j)));
                if (Double.isNaN(at)) continue;
                var v = value(data.get(j));
                bar(plot, i, j, v, zero, values.getDisplayPosition(v), at - (space - group) / 2 + (thick + gap) * i, thick);
            }
        }
    }

    public final double getBarGap() { return barGap.get(); }
    public final void setBarGap(double value) { barGap.set(value); }
}
