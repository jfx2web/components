package jfx2web;

import javafx.geometry.Side;
import javafx.scene.chart.XYChart;

/** JavaFX's XYChart layout: the axes take the room their labels need, the plot has the rest. */
public final class XYLayout {
    private XYLayout() {}

    public static <X, Y> void draw(XYChart<X, Y> chart, double width, double height) {
        var xAxis = chart.web_xAxis;
        var yAxis = chart.web_yAxis;
        chart.web_callUpdateAxisRange();
        double top = 10, left = 10, xHeight = 30, yHeight = 0, yWidth = 0, xWidth = 0;
        for (var i = 0; i < 5; i++) {
            yHeight = Math.max(0, Math.ceil(height - xHeight));
            yWidth = yAxis.web_thickness(yHeight, true);
            xWidth = Math.max(0, Math.ceil(width - yWidth));
            var tall = xAxis.web_thickness(xWidth, false);
            if (tall == xHeight) break;
            xHeight = tall;
        }
        xWidth = Math.ceil(xWidth);
        xHeight = Math.ceil(xHeight);
        yWidth = Math.ceil(yWidth);
        yHeight = Math.ceil(yHeight);
        var below = xAxis.getSide() != Side.TOP;
        var leftward = yAxis.getSide() != Side.RIGHT;
        var xTop = below ? 0 : top + 1;
        if (!below) top += xHeight;
        if (below) xTop = top + yHeight;
        var yLeft = leftward ? left + 1 : 0;
        if (leftward) left += yWidth;
        else yLeft = left + xWidth;
        xAxis.web_lay(xWidth, false);
        yAxis.web_lay(yHeight, true);
        Draw.box(chart.web_under, "chart-plot-background", left, top, xWidth, yHeight);
        var lines = Draw.canvas(chart.web_under, width, height);
        PlotLines.draw(lines, chart, left, top, xWidth, yHeight);
        chart.web_placeLayer(left, top, xWidth + 1, yHeight + 1);
        Dom.style(chart.web_layer.web_element(), "overflow", "hidden");
        if (chart.getData() != null) chart.web_callLayoutPlotChildren();
        AxisView.draw(chart.web_over, xAxis, below ? Side.BOTTOM : Side.TOP, left, xTop, xWidth, xHeight);
        AxisView.draw(chart.web_over, yAxis, leftward ? Side.LEFT : Side.RIGHT, yLeft, top, yWidth, yHeight);
    }
}
