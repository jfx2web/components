package jfx2web;

import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ObservableList;
import luvsfx.modena.BarChartCss;
import org.teavm.jso.JSObject;

/** What the two bar charts share: one category axis and one number axis, either way round. */
public abstract class CategoryChart<X, Y> extends XYChart<X, Y> {
    final DoubleProperty categoryGap = observed(new SimpleDoubleProperty(this, "categoryGap", 10));
    final CategoryAxis categories;
    final NumberAxis values;
    final boolean upright;

    CategoryChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        upright = xAxis instanceof CategoryAxis;
        if (!(upright ? yAxis instanceof NumberAxis : xAxis instanceof NumberAxis && yAxis instanceof CategoryAxis))
            throw new IllegalArgumentException("a bar chart needs a CategoryAxis and a NumberAxis");
        categories = (CategoryAxis) (Object) (upright ? xAxis : yAxis);
        values = (NumberAxis) (Object) (upright ? yAxis : xAxis);
        Theme.needs("bar-chart", BarChartCss::rules);
    }

    final String category(Data<X, Y> d) { return (String) (upright ? d.getXValue() : d.getYValue()); }
    final double value(Data<X, Y> d) { return ((Number) (upright ? d.getYValue() : d.getXValue())).doubleValue(); }

    /** A bar from one value-axis position to another, {@code thick} across, starting {@code across} along the categories. */
    final void bar(JSObject plot, int series, int index, double value, double from, double to, double across, double thick) {
        double start = Math.min(from, to), size = Math.abs(to - from);
        var classes = classes("chart-bar", series) + " data" + index + (value < 0 ? " negative" : "");
        if (upright) Draw.box(plot, classes, across, start, thick, size);
        else Draw.box(plot, classes, start, across, size, thick);
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-bar", " bar-legend-symbol"); }

    @Override
    void decorate(JSObject chart) {
        Dom.word(chart, "data-fx", "horizontal", !upright);
        Dom.word(chart, "data-fx", "vertical", upright);
    }

    public final double getCategoryGap() { return categoryGap.get(); }
    public final void setCategoryGap(double value) { categoryGap.set(value); }
}
