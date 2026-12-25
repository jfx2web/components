package jfx2web;

import javafx.scene.Node;
import javafx.scene.chart.Axis;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.ValueAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.Region;

import java.util.List;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import jfx2web.modena.BarChartCss;
import org.teavm.jso.JSObject;

/** What the two bar charts share: one category axis and one number axis, either way round, and a node for each bar. */
public abstract class CategoryChart<X, Y> extends XYChart<X, Y> {
    public final DoubleProperty web_categoryGap = web_observed(new SimpleDoubleProperty(this, "categoryGap", 10));
    public final CategoryAxis web_categories;
    public final ValueAxis<Number> web_values;
    final boolean upright;

    @SuppressWarnings("unchecked")
    public CategoryChart(Axis<X> xAxis, Axis<Y> yAxis) {
        super(xAxis, yAxis);
        upright = xAxis instanceof CategoryAxis;
        if (!(upright ? yAxis instanceof ValueAxis : xAxis instanceof ValueAxis && yAxis instanceof CategoryAxis))
            throw new IllegalArgumentException("a bar chart needs a CategoryAxis and a NumberAxis");
        web_categories = (CategoryAxis) (Object) (upright ? xAxis : yAxis);
        web_values = (ValueAxis<Number>) (Object) (upright ? yAxis : xAxis);
        Theme.needs("bar-chart", BarChartCss::rules);
    }

    public final String web_category(Data<X, Y> d) { return (String) (Object) (upright ? d.getXValue() : d.getYValue()); }
    public final double web_value(Data<X, Y> d) { return number(upright ? d.getYValue() : d.getXValue()); }
    /** The value as it is shown now. */
    public final double web_shown(Data<X, Y> d) { return number(upright ? d.currentY.get() : d.currentX.get()); }

    private static double number(Object value) { return value instanceof Number n ? n.doubleValue() : 0; }

    @Override public String web_dataClass() { return "chart-bar"; }

    private void add(Series<X, Y> series, int index, Data<X, Y> item) {
        Points.add(this, series, index, item, false);
    }

    private void make(Series<X, Y> series, int index, Data<X, Y> item) {
        if (item.getNode() == null) item.setNode(new ChartShape(false));
        add(series, index, item);
        if (shouldAnimate()) grow(item);
    }

    /** A new bar rises from zero. */
    @SuppressWarnings("unchecked")
    private void grow(Data<X, Y> item) {
        var zero = (Object) Double.valueOf(0);
        item.enter(upright ? item.getXValue() : (X) zero, upright ? (Y) zero : item.getYValue());
    }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        for (var i = 0; i < series.getData().size(); i++) make(series, i, series.getData().get(i));
    }

    @Override protected void seriesRemoved(Series<X, Y> series) { Points.seriesRemoved(this, series); }
    @Override protected void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item) { make(series, itemIndex, item); }
    @Override protected void dataItemRemoved(Data<X, Y> item, Series<X, Y> series) { Points.remove(this, item); }
    @Override protected void dataItemChanged(Data<X, Y> item) {}

    /** A bar from one value-axis position to another, {@code thick} across, starting {@code across} along the categories. */
    public final void web_bar(Data<X, Y> item, double from, double to, double across, double thick) {
        if (!(item.getNode() instanceof Node node)) return;
        double start = Math.min(from, to), size = Math.abs(to - from);
        var negative = web_value(item) < 0;
        if (negative != node.getStyleClass().contains("negative")) {
            if (negative) node.getStyleClass().add("negative");
            else node.getStyleClass().remove("negative");
        }
        var x = upright ? across : start;
        var y = upright ? start : across;
        double width = upright ? thick : size, height = upright ? size : thick;
        if (node instanceof ChartShape shape) shape.bounds(x, y, width, height);
        else if (node instanceof Region region) region.resizeRelocate(x, y, width, height);
        else node.relocate(x, y);
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-bar", " bar-legend-symbol"); }

    @Override
    public void web_decorate(JSObject chart) {
        Dom.word(chart, "data-fx", "horizontal", !upright);
        Dom.word(chart, "data-fx", "vertical", upright);
    }

    public final DoubleProperty categoryGapProperty() { return web_categoryGap; }
    public final double getCategoryGap() { return web_categoryGap.get(); }
    public final void setCategoryGap(double value) { web_categoryGap.set(value); }
}
