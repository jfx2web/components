package javafx.scene.chart;

import jfx2web.ChartShape;
import jfx2web.Dom;
import jfx2web.LegendItem;
import jfx2web.Points;
import jfx2web.Theme;

import java.util.ArrayList;
import java.util.List;
import javafx.collections.ObservableList;
import jfx2web.modena.BubbleChartCss;

/** An ellipse at each value, its radius the data's extra value in the units of the axes. */
public class BubbleChart<X, Y> extends XYChart<X, Y> {
    public BubbleChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public BubbleChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("bubble-chart");
        Theme.needs("bubble-chart", BubbleChartCss::rules);
        web_start(data);
    }

    private static double radius(Object extra) { return extra instanceof Number n ? n.doubleValue() : 1; }

    /** Each axis covers the bubbles, not only their centres. */
    @Override
    protected void updateAxisRange() {
        cover(web_xAxis, true);
        cover(web_yAxis, false);
    }

    @SuppressWarnings("unchecked")
    private <T> void cover(Axis<T> axis, boolean x) {
        if (!axis.isAutoRanging()) return;
        var values = new ArrayList<T>();
        for (var s : web_series())
            for (var d : s.getData()) {
                var value = (T) (x ? d.getXValue() : d.getYValue());
                if (axis instanceof ValueAxis) {
                    var v = axis.toNumericValue(value);
                    values.add(axis.toRealValue(v + radius(d.getExtraValue())));
                    values.add(axis.toRealValue(v - radius(d.getExtraValue())));
                } else values.add(value);
            }
        axis.invalidateRange(values);
    }

    @Override public String web_dataClass() { return "chart-bubble"; }

    private void add(Series<X, Y> series, int index, Data<X, Y> item) {
        if (item.getNode() == null) {
            var bubble = new ChartShape(false);
            bubble.web_whenShown(el -> Dom.style(el, "border-radius", "50%"));
            item.setNode(bubble);
        }
        Points.add(this, series, index, item, false);
    }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        for (var i = 0; i < series.getData().size(); i++) add(series, i, series.getData().get(i));
    }

    @Override protected void seriesRemoved(Series<X, Y> series) { Points.seriesRemoved(this, series); }
    @Override protected void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item) { add(series, itemIndex, item); }
    @Override protected void dataItemRemoved(Data<X, Y> item, Series<X, Y> series) { Points.remove(this, item); }
    @Override protected void dataItemChanged(Data<X, Y> item) {}

    @Override
    protected void layoutPlotChildren() {
        for (var series : web_series())
            for (var d : series.getData()) {
                if (!(d.getNode() instanceof ChartShape bubble)) continue;
                double x = web_xAxis.getDisplayPosition(d.currentX.get()), y = web_yAxis.getDisplayPosition(d.currentY.get());
                bubble.setVisible(!Double.isNaN(x) && !Double.isNaN(y));
                if (!bubble.isVisible()) continue;
                var rx = radius(d.currentExtra.get()) * (web_xAxis instanceof ValueAxis<?> n ? Math.abs(n.getScale()) : 1);
                var ry = radius(d.currentExtra.get()) * (web_yAxis instanceof ValueAxis<?> n ? Math.abs(n.getScale()) : 1);
                bubble.bounds(x - rx, y - ry, 2 * rx, 2 * ry);
            }
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-bubble", " bubble-legend-symbol"); }
}
