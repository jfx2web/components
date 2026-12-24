package jfx2web;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.teavm.jso.JSObject;

/** A series' values as places in the plot, and what the line, area and scatter charts draw with them. */
final class SeriesPoints {
    private SeriesPoints() {}

    static <X, Y> List<double[]> of(XYChart<X, Y> chart, Series<X, Y> series) {
        var points = new ArrayList<double[]>();
        for (var d : series.getData()) {
            double x = chart.xAxis.getDisplayPosition(d.getXValue()), y = chart.yAxis.getDisplayPosition(d.getYValue());
            if (!Double.isNaN(x) && !Double.isNaN(y)) points.add(new double[] { x, y });
        }
        points.sort(Comparator.comparingDouble(p -> p[0]));
        return points;
    }

    static String line(List<double[]> points) {
        var d = new StringBuilder();
        for (var p : points) d.append(d.isEmpty() ? "M" : " L").append(p[0]).append(' ').append(p[1]);
        return d.toString();
    }

    /** One box per value, centred on it; the stylesheet gives it its size and shape. */
    static <X, Y> void symbols(JSObject plot, XYChart<X, Y> chart, int series, String kind) {
        var data = chart.series().get(series).getData();
        for (var i = 0; i < data.size(); i++) {
            double x = chart.xAxis.getDisplayPosition(data.get(i).getXValue()), y = chart.yAxis.getDisplayPosition(data.get(i).getYValue());
            if (Double.isNaN(x) || Double.isNaN(y)) continue;
            var symbol = Draw.box(plot, chart.classes(kind, series) + " data" + i, Math.round(x), Math.round(y));
            Dom.style(symbol, "box-sizing", "content-box");
            Dom.style(symbol, "transform", "translate(-50%, -50%)");
        }
    }

    static <X, Y> List<LegendItem> legend(XYChart<X, Y> chart, String kind, String extra) {
        var items = new ArrayList<LegendItem>();
        for (var i = 0; i < chart.series().size(); i++)
            items.add(new LegendItem(chart.classes(kind, i) + extra, chart.series().get(i).getName()));
        return items;
    }
}
