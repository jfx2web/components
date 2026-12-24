package jfx2web;

/** JavaFX's XYChart layout: the axes take the room their labels need, the plot has the rest. */
final class XYLayout {
    private XYLayout() {}

    static <X, Y> void draw(XYChart<X, Y> chart, double width, double height) {
        var xAxis = chart.xAxis;
        var yAxis = chart.yAxis;
        chart.updateAxisRange();
        double top = 10, left = 10, xHeight = 30, yHeight = 0, yWidth = 0, xWidth = 0;
        for (var i = 0; i < 5; i++) {
            yHeight = Math.max(0, Math.ceil(height - xHeight));
            yWidth = yAxis.thickness(yHeight, true);
            xWidth = Math.max(0, Math.ceil(width - yWidth));
            var tall = xAxis.thickness(xWidth, false);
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
        xAxis.lay(xWidth, false);
        yAxis.lay(yHeight, true);
        Draw.box(chart.under, "chart-plot-background", left, top, xWidth, yHeight);
        var lines = Draw.canvas(chart.under, width, height);
        PlotLines.draw(lines, chart, left, top, xWidth, yHeight);
        chart.placeLayer(left, top, xWidth + 1, yHeight + 1);
        Dom.style(chart.layer.element(), "overflow", "hidden");
        if (chart.getData() != null) chart.layoutPlotChildren();
        AxisView.draw(chart.over, xAxis, below ? Side.BOTTOM : Side.TOP, left, xTop, xWidth, xHeight);
        AxisView.draw(chart.over, yAxis, leftward ? Side.LEFT : Side.RIGHT, yLeft, top, yWidth, yHeight);
    }
}
