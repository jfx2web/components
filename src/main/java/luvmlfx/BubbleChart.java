package luvmlfx;

import java.util.ArrayList;
import java.util.List;
import javafx.collections.ObservableList;
import luvsfx.modena.BubbleChartCss;
import org.teavm.jso.JSObject;

/** An ellipse at each value, its radius the data's extra value in the units of the axes. */
public class BubbleChart<X, Y> extends XYChart<X, Y> {
    public BubbleChart(Axis<X> xAxis, Axis<Y> yAxis) { this(xAxis, yAxis, null); }

    public BubbleChart(Axis<X> xAxis, Axis<Y> yAxis, ObservableList<Series<X, Y>> data) {
        super(xAxis, yAxis, data);
        getStyleClass().add("bubble-chart");
        Theme.needs("bubble-chart", BubbleChartCss::rules);
    }

    /** Each axis covers the bubbles, not only their centres. */
    @Override
    void updateAxisRange() {
        cover(xAxis, true);
        cover(yAxis, false);
    }

    @SuppressWarnings("unchecked")
    private <T> void cover(Axis<T> axis, boolean x) {
        if (!axis.isAutoRanging()) return;
        var values = new ArrayList<T>();
        for (var s : series())
            for (var d : s.getData()) {
                var value = (T) (x ? d.getXValue() : d.getYValue());
                if (axis instanceof NumberAxis) {
                    var v = axis.toNumericValue(value);
                    values.add((T) Double.valueOf(v + d.extra()));
                    values.add((T) Double.valueOf(v - d.extra()));
                } else values.add(value);
            }
        axis.data(values);
    }

    @Override
    void plot(JSObject plot, double width, double height) {
        for (var i = 0; i < series().size(); i++) {
            var data = series().get(i).getData();
            for (var j = 0; j < data.size(); j++) {
                var d = data.get(j);
                double x = xAxis.getDisplayPosition(d.getXValue()), y = yAxis.getDisplayPosition(d.getYValue());
                if (Double.isNaN(x) || Double.isNaN(y)) continue;
                var rx = d.extra() * (xAxis instanceof NumberAxis n ? Math.abs(n.getScale()) : 1);
                var ry = d.extra() * (yAxis instanceof NumberAxis n ? Math.abs(n.getScale()) : 1);
                var bubble = Draw.box(plot, classes("chart-bubble", i) + " data" + j, x - rx, y - ry, 2 * rx, 2 * ry);
                Dom.style(bubble, "border-radius", "50%");
            }
        }
    }

    @Override List<LegendItem> legendItems() { return SeriesPoints.legend(this, "chart-bubble", " bubble-legend-symbol"); }
}
