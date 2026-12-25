package javafx.scene.chart;

import jfx2web.CategoryChart;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ObservableList;

/** Bars side by side in each category, one for each series. */
public class BarChart<X, Y> extends CategoryChart<X, Y> {
    final DoubleProperty barGap = web_observed(new SimpleDoubleProperty(this, "barGap", 4));

    public BarChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public BarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("bar-chart");
        web_start(data);
    }

    public BarChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data, double categoryGap) {
        this(xAxis, yAxis, data);
        setCategoryGap(categoryGap);
    }

    @Override
    protected void layoutPlotChildren() {
        double space = web_categories.getCategorySpacing(), gap = barGap.get(), group = web_categoryGap.get();
        var thick = (space - group + gap) / Math.max(1, web_series().size()) - gap;
        if (thick <= 0) thick = 1;
        var zero = web_values.low > 0 ? web_values.getDisplayPosition(web_values.low) : web_values.getZeroPosition();
        if (Double.isNaN(zero)) zero = web_values.getDisplayPosition(web_values.high);
        for (var i = 0; i < web_series().size(); i++)
            for (var d : web_series().get(i).getData()) {
                var at = web_categories.getDisplayPosition(web_category(d));
                if (!Double.isNaN(at)) web_bar(d, zero, web_values.getDisplayPosition(web_shown(d)), at - (space - group) / 2 + (thick + gap) * i, thick);
            }
    }

    public final DoubleProperty barGapProperty() { return barGap; }
    public final double getBarGap() { return barGap.get(); }
    public final void setBarGap(double value) { barGap.set(value); }
}
