package jfx2web;

import javafx.scene.chart.NumberAxis;

/** JavaFX's NumberAxis auto ranging, and its default number texts. */
public record NumberRange(double low, double high, double unit, String pattern) {

    public static NumberRange of(NumberAxis axis, double min, double max, double length, boolean vertical) {
        if (axis.isForceZeroInRange()) {
            if (max < 0) max = 0;
            else if (min > 0) min = 0;
        }
        var marks = Math.max((int) Math.floor(length / (axis.web_fontSize() * 2)), 2);
        var minor = Math.max(axis.web_minorTickCount.get(), 1);
        var range = max - min;
        if (range != 0 && range / (marks * minor) <= Math.ulp(min)) range = 0;
        var padded = range == 0 ? min == 0 ? 2 : Math.abs(min) * 0.02 : Math.abs(range) * 1.02;
        var padding = (padded - range) / 2;
        double paddedMin = min - padding, paddedMax = max + padding;
        if (paddedMin < 0 && min >= 0 || paddedMin > 0 && min <= 0) paddedMin = 0;
        if (paddedMax < 0 && max >= 0 || paddedMax > 0 && max <= 0) paddedMax = 0;
        var unit = padded / marks;
        double rounded, low, high, needed;
        int count;
        String pattern;
        do {
            var exp = (int) Math.floor(Math.log10(unit));
            var mantissa = unit / Math.pow(10, exp);
            var ratio = mantissa;
            if (mantissa > 5) {
                exp++;
                ratio = 1;
            } else if (mantissa > 1) ratio = mantissa > 2.5 ? 5 : 2.5;
            pattern = exp > 1 ? "#,##0" : exp == 1 ? "0" : decimals((Math.rint(ratio) != ratio ? 1 : 0) + Math.abs(exp));
            rounded = ratio * Math.pow(10, exp);
            low = Math.floor(paddedMin / rounded) * rounded;
            high = Math.ceil(paddedMax / rounded) * rounded;
            double gap = 0, last = 0;
            count = (int) Math.ceil((high - low) / rounded);
            var major = low;
            for (var i = 0; major <= high && i < count; major += rounded, i++) {
                var size = vertical ? axis.web_lineHeight() : axis.web_textWidth(format(major, pattern));
                if (i == 0) last = size / 2;
                else gap = Math.max(gap, last + 6 + size / 2);
            }
            needed = (count - 1) * gap;
            unit = rounded;
            if (marks == 2 && needed > length) break;
            if (needed > length || count > 20) unit *= 2;
        } while (needed > length || count > 20);
        return new NumberRange(low, high, rounded, pattern);
    }

    private static String decimals(int n) { return n == 0 ? "0" : "0." + "0".repeat(n); }

    /** "#,##0" groups thousands; "0.00" fixes the decimals; "" shows up to three of them. */
    public static String format(double value, String pattern) {
        var dot = pattern.indexOf('.');
        var places = pattern.isEmpty() ? 3 : dot < 0 ? 0 : pattern.length() - dot - 1;
        var factor = Math.pow(10, places);
        var n = (long) Math.rint(Math.abs(value) * factor);
        var whole = Long.toString(n / (long) factor);
        if (pattern.startsWith("#,") || pattern.isEmpty())
            for (var i = whole.length() - 3; i > 0; i -= 3) whole = whole.substring(0, i) + "," + whole.substring(i);
        var tail = places == 0 ? "" : Long.toString((long) factor + n % (long) factor).substring(1);
        if (pattern.isEmpty()) while (tail.endsWith("0")) tail = tail.substring(0, tail.length() - 1);
        return (value < 0 && n != 0 ? "-" : "") + whole + (tail.isEmpty() ? "" : "." + tail);
    }
}
