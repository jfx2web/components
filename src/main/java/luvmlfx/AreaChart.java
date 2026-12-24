package luvmlfx;

import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import luvsfx.modena.AreaChartCss;
import org.teavm.jso.JSObject;

/** Like a LineChart, with the area between each line and zero filled. */
public class AreaChart<X, Y> extends XYChart<X, Y> {
    final BooleanProperty createSymbols = observed(new SimpleBooleanProperty(this, "createSymbols", true));

    public AreaChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public AreaChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("area-chart");
        Theme.needs("area-chart", AreaChartCss::rules);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        var zero = yAxis instanceof NumberAxis n ? n.getDisplayPosition(0) : height;
        for (var i = 0; i < series().size(); i++) {
            var points = SeriesPoints.of(this, series().get(i));
            var area = Draw.canvas(plot, width, height);
            if (!points.isEmpty()) {
                var line = SeriesPoints.line(points);
                Draw.path(area, classes("chart-series-area-fill", i), line + " L" + points.get(points.size() - 1)[0] + " " + zero + " L" + points.get(0)[0] + " " + zero + " Z");
                Draw.path(area, classes("chart-series-area-line", i), line);
            }
            if (createSymbols.get()) SeriesPoints.symbols(plot, this, i, "chart-area-symbol");
        }
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-area-symbol", " area-legend-symbol"); }

    public final boolean getCreateSymbols() { return createSymbols.get(); }
    public final void setCreateSymbols(boolean value) { createSymbols.set(value); }
}
