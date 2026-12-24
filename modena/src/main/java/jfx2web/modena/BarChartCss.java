/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Box.box;
import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.*;

import jfx2web.css.Paint;
import jfx2web.css.Rule;

public final class BarChartCss {
    private BarChartCss() {}

    public static Rule[] rules() {
        var rules = new Rule[22];
        rules[0] = rule(".chart-bar", only_fx("-fx-bar-fill", "CHART_COLOR_1"), background_color(bar("to right", 0)), background_insets(0));
        rules[1] = rule(".chart-bar.negative", background_insets(box(1, 0, 0, 0)));
        rules[2] = rule(".bar-chart:horizontal .chart-bar", background_insets(box(0, 0, 0, 1)));
        rules[3] = rule(".bar-chart:horizontal .chart-bar, .stacked-bar-chart:horizontal .chart-bar",
            ".bar-chart[data-fx~=\"horizontal\"] .chart-bar, .stacked-bar-chart[data-fx~=\"horizontal\"] .chart-bar", background_color(bar("to bottom", 0)));
        for (var i = 0; i < 8; i++) {
            rules[4 + i] = rule(".default-color" + i + ".chart-bar", only_fx("-fx-bar-fill", "CHART_COLOR_" + (i + 1)), on_web(background_color(bar("to right", i))));
            rules[12 + i] = rule((CharSequence) null, "[data-fx~=\"horizontal\"] .default-color" + i + ".chart-bar", background_color(bar("to bottom", i)));
        }
        rules[20] = rule(".bar-legend-symbol", both("-fx-padding", "padding", "8px"));
        rules[21] = rule((CharSequence) null, ".chart-bar", only_web("background-repeat", "no-repeat"));
        return rules;
    }

    private static Paint bar(String to, int i) {
        var fill = rgba(i);
        var css = new StringBuilder("linear-gradient(").append(to);
        var fx = new StringBuilder("linear-gradient(").append(to);
        for (var by : new int[] {-4, -1, 0, -1, -6}) {
            css.append(", ").append(fill.derive(by / 100.0).css());
            fx.append(", derive(-fx-bar-fill, ").append(by).append("%)");
        }
        return named(fx.append(')').toString(), css_gradient(css.append(')').toString()));
    }
}
