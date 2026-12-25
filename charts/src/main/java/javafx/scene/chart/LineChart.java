package javafx.scene.chart;

import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import jfx2web.ChartPath;
import jfx2web.ChartShape;
import jfx2web.Glide;
import jfx2web.LegendItem;
import jfx2web.Points;
import jfx2web.Theme;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import jfx2web.modena.LineChartCss;

/** A line through each series' values, sorted by x, with a symbol at each. */
public class LineChart<X, Y> extends XYChart<X, Y> {
    final BooleanProperty createSymbols = new SimpleBooleanProperty(this, "createSymbols", true);

    public LineChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public LineChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis);
        getStyleClass().add("line-chart");
        Theme.needs("line-chart", LineChartCss::rules);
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

    @Override public String web_dataClass() { return "chart-line-symbol"; }

    @Override
    void web_restyle() {
        super.web_restyle();
        Points.restyle(this);
    }

    @Override
    protected void seriesAdded(Series<X, Y> series, int seriesIndex) {
        if (series.getNode() == null) series.setNode(new ChartPath(true, "chart-series-line", "series" + seriesIndex, "default-color" + series.color));
        getPlotChildren().add(Math.min(seriesIndex, getPlotChildren().size()), series.getNode());
        if (shouldAnimate()) Glide.fade(series.getNode(), 0, 1);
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

    @Override
    protected void layoutPlotChildren() {
        for (var series : web_series()) {
            var points = Points.of(this, series);
            if (!(series.getNode() instanceof Path path)) continue;
            var elements = new ArrayList<PathElement>();
            Points.lines(elements, points, true);
            path.getElements().setAll(elements);
        }
    }

    @Override public List<LegendItem> web_legendItems() { return Points.legend(this, "chart-line-symbol", ""); }

    public final BooleanProperty createSymbolsProperty() { return createSymbols; }
    public final boolean getCreateSymbols() { return createSymbols.get(); }
    public final void setCreateSymbols(boolean value) { createSymbols.set(value); }
}
