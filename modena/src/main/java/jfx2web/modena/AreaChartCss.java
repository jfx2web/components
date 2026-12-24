/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.*;

import jfx2web.css.Rgba;
import jfx2web.css.Rule;

public final class AreaChartCss {
    private AreaChartCss() {}

    public static Rule[] rules() {
        var white = named("white", Rgba.hex("#fff"));
        var rules = new Rule[36];
        rules[0] = rule(".chart-area-symbol", background_color(color(0), white), background_insets(0, 1), background_radius(4),
            both("-fx-padding", "padding", "3px"));
        rules[1] = rule(".chart-series-area-line", paint("-fx-stroke", "stroke", color(0)), both("-fx-stroke-width", "stroke-width", "1px"), only_web("fill", "none"));
        rules[2] = rule(".chart-series-area-fill", only_fx("-fx-stroke", "null"), only_web("stroke", "none"), paint("-fx-fill", "fill", trans(0, 20)));
        for (var i = 0; i < 8; i++) {
            rules[3 + i] = rule(".default-color" + i + ".chart-area-symbol", background_color(color(i), white), on_web(background_insets(0, 1)));
            rules[11 + i] = rule(".default-color" + i + ".chart-series-area-line", paint("-fx-stroke", "stroke", color(i)));
            rules[19 + i] = rule(".default-color" + i + ".chart-series-area-fill", paint("-fx-fill", "fill", trans(i, 20)));
        }
        rules[27] = rule(".area-legend-symbol", both("-fx-padding", "padding", "6px"), background_radius(6), background_insets(0, 3));
        // web only: the legend's wider ring, above the colour rules as JavaFX has it
        for (var i = 0; i < 8; i++)
            rules[28 + i] = rule((CharSequence) null, ".default-color" + i + ".chart-area-symbol.area-legend-symbol", background_color(color(i), white), background_insets(0, 3));
        return rules;
    }
}
