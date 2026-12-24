package jfx2web;

import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import luvsfx.modena.LineChartCss;
import org.teavm.jso.JSObject;

/** A line through each series' values, sorted by x, with a symbol at each. */
public class LineChart<X, Y> extends XYChart<X, Y> {
    final BooleanProperty createSymbols = observed(new SimpleBooleanProperty(this, "createSymbols", true));

    public LineChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public LineChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("line-chart");
        Theme.needs("line-chart", LineChartCss::rules);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        for (var i = 0; i < series().size(); i++) {
            var line = Draw.canvas(plot, width, height);
            Draw.path(line, classes("chart-series-line", i), SeriesPoints.line(SeriesPoints.of(this, series().get(i))));
            if (createSymbols.get()) SeriesPoints.symbols(plot, this, i, "chart-line-symbol");
        }
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-line-symbol", ""); }

    public final boolean getCreateSymbols() { return createSymbols.get(); }
    public final void setCreateSymbols(boolean value) { createSymbols.set(value); }
}
