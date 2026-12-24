package luvmlfx;

import java.util.List;
import javafx.collections.ObservableList;
import luvsfx.modena.ScatterChartCss;
import org.teavm.jso.JSObject;

/** A symbol at each value; each series has its own shape and colour. */
public class ScatterChart<X, Y> extends XYChart<X, Y> {
    public ScatterChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public ScatterChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("scatter-chart");
        Theme.needs("scatter-chart", ScatterChartCss::rules);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        for (var i = 0; i < series().size(); i++) SeriesPoints.symbols(plot, this, i, "chart-symbol");
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-symbol", ""); }
}
