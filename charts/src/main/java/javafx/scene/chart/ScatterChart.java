package javafx.scene.chart;

import jfx2web.LegendItem;
import jfx2web.Points;
import jfx2web.Theme;

import java.util.List;
import javafx.collections.ObservableList;
import jfx2web.modena.ScatterChartCss;

/** A symbol at each value; each series has its own shape and colour. */
public class ScatterChart<X, Y> extends XYChart<X, Y> {
    public ScatterChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public ScatterChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("scatter-chart");
        Theme.needs("scatter-chart", ScatterChartCss::rules);
        web_start(data);
    }

    @Override public String web_dataClass() { return "chart-symbol"; }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        for (var i = 0; i < series.getData().size(); i++) Points.add(this, series, i, series.getData().get(i), true);
    }

    @Override protected void seriesRemoved(Series<X, Y> series) { Points.seriesRemoved(this, series); }
    @Override protected void dataItemAdded(Series<X, Y> series, int itemIndex, Data<X, Y> item) { Points.add(this, series, itemIndex, item, true); }
    @Override protected void dataItemRemoved(Data<X, Y> item, Series<X, Y> series) { Points.remove(this, item); }
    @Override protected void dataItemChanged(Data<X, Y> item) {}

    @Override
    protected void layoutPlotChildren() {
        for (var series : web_series()) Points.of(this, series);
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-symbol", ""); }
}
