package jfx2web;

import org.teavm.jso.JSObject;

/** The alternative fills, the grid lines at the ticks and the zero lines. */
final class PlotLines {
    private PlotLines() {}

    static void draw(JSObject svg, XYChart<?, ?> chart, double left, double top, double width, double height) {
        double xZero = chart.xAxis.getZeroPosition(), yZero = chart.yAxis.getZeroPosition();
        var zeroX = !Double.isNaN(xZero) && chart.verticalZeroLineVisible.get();
        var zeroY = !Double.isNaN(yZero) && chart.horizontalZeroLineVisible.get();
        // no outline, and no colour unless a stylesheet gives one
        if (chart.alternativeRowFillVisible.get()) Gfx.set(Draw.path(svg, "chart-alternative-row-fill", bands(chart.yAxis, left, top, width, height, false)), "stroke", "none");
        if (chart.alternativeColumnFillVisible.get()) Gfx.set(Draw.path(svg, "chart-alternative-column-fill", bands(chart.xAxis, left, top, width, height, true)), "stroke", "none");
        var vertical = new StringBuilder();
        if (chart.verticalGridLinesVisible.get()) vertical(vertical, chart.xAxis, left, top, width, height, chart.verticalZeroLineVisible.get());
        Draw.path(svg, "chart-vertical-grid-lines", vertical.toString());
        var horizontal = new StringBuilder();
        if (chart.horizontalGridLinesVisible.get()) horizontal(horizontal, chart.yAxis, left, top, width, height, chart.horizontalZeroLineVisible.get());
        Draw.path(svg, "chart-horizontal-grid-lines", horizontal.toString());
        if (zeroX) Draw.path(svg, "chart-vertical-zero-line", "M" + (left + xZero + 0.5) + " " + top + "v" + height);
        if (zeroY) Draw.path(svg, "chart-horizontal-zero-line", "M" + left + " " + (top + yZero + 0.5) + "h" + width);
    }

    /** Every other stretch between two ticks; modena gives it no colour. */
    private static <T> String bands(Axis<T> axis, double left, double top, double width, double height, boolean columns) {
        var d = new StringBuilder();
        for (var i = 0; i + 1 < axis.ticks.size(); i += 2) {
            double a = axis.getDisplayPosition(axis.ticks.get(i)), b = axis.getDisplayPosition(axis.ticks.get(i + 1));
            if (columns) d.append('M').append(left + Math.min(a, b)).append(' ').append(top).append('h').append(Math.abs(b - a)).append('v').append(height).append('h').append(-Math.abs(b - a)).append('Z');
            else d.append('M').append(left).append(' ').append(top + Math.min(a, b)).append('h').append(width).append('v').append(Math.abs(b - a)).append('h').append(-width).append('Z');
        }
        return d.toString();
    }

    private static <T> void vertical(StringBuilder d, Axis<T> axis, double left, double top, double width, double height, boolean zeroLine) {
        var zero = axis.getZeroPosition();
        for (var tick : axis.ticks) {
            var x = axis.getDisplayPosition(tick);
            if ((x != zero || !zeroLine) && x > 0 && x <= width) d.append('M').append(left + x + 0.5).append(' ').append(top).append('v').append(height);
        }
    }

    private static <T> void horizontal(StringBuilder d, Axis<T> axis, double left, double top, double width, double height, boolean zeroLine) {
        var zero = axis.getZeroPosition();
        for (var tick : axis.ticks) {
            var y = axis.getDisplayPosition(tick);
            if ((y != zero || !zeroLine) && y >= 0 && y < height) d.append('M').append(left).append(' ').append(top + y + 0.5).append('h').append(width);
        }
    }
}
