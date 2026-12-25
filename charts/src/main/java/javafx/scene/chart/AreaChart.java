package javafx.scene.chart;

import jfx2web.ChartShape;
import jfx2web.LegendItem;
import jfx2web.Points;
import jfx2web.Theme;

import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import jfx2web.modena.AreaChartCss;

/** Like a LineChart, with the area between each line and zero filled. */
public class AreaChart<X, Y> extends XYChart<X, Y> {
    final BooleanProperty createSymbols = new SimpleBooleanProperty(this, "createSymbols", true);

    public AreaChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public AreaChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("area-chart");
        Theme.needs("area-chart", AreaChartCss::rules);
        createSymbols.addListener((o, was, now) -> symbols());
        web_start(data);
    }

    private void symbols() {
        for (var s : web_series())
            for (var i = 0; i < s.getData().size(); i++) {
                var d = s.getData().get(i);
                if (createSymbols.get()) Points.add(this, s, i, d, true);
                else if (d.getNode() instanceof ChartShape) {
                    getPlotChildren().remove(d.getNode());
                    d.setNode(null);
                }
            }
        web_changed();
    }

    @Override public String web_dataClass() { return "chart-area-symbol"; }

    @Override
    void web_restyle() {
        super.web_restyle();
        Points.restyle(this);
    }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        Points.areaNode(this, series, seriesIndex);
        for (var i = 0; i < series.getData().size(); i++) Points.add(this, series, i, series.getData().get(i), createSymbols.get());
    }

    @Override protected void seriesRemoved(Series<X, Y> series) { Points.seriesRemoved(this, series); }

    @Override
    protected void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item) {
        Points.add(this, series, itemIndex, item, createSymbols.get());
        Points.grow(this, series, itemIndex, item);
    }

    @Override protected void dataItemRemoved(Data<X, Y> item, Series<X, Y> series) { Points.remove(this, item); }
    @Override protected void dataItemChanged(Data<X, Y> item) {}

    @SuppressWarnings("unchecked")
    @Override
    protected void layoutPlotChildren() {
        var zero = web_yAxis instanceof ValueAxis<?> n ? ((ValueAxis<Number>) n).getDisplayPosition(0) : web_yAxis.web_length;
        for (var series : web_series()) Points.area(series, Points.of(this, series), null, zero);
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-area-symbol", " area-legend-symbol"); }

    public final BooleanProperty createSymbolsProperty() { return createSymbols; }
    public final boolean getCreateSymbols() { return createSymbols.get(); }
    public final void setCreateSymbols(boolean value) { createSymbols.set(value); }
}
