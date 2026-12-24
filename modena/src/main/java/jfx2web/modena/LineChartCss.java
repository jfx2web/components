/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.color;

import jfx2web.css.Rgba;
import jfx2web.css.Rule;

public final class LineChartCss {
    private LineChartCss() {}

    public static Rule[] rules() {
        var white = named("white", Rgba.hex("#fff"));
        var rules = new Rule[18];
        rules[0] = rule(".chart-line-symbol", background_color(color(0), white), background_insets(0, 2), background_radius(5),
            both("-fx-padding", "padding", "5px"));
        rules[1] = rule(".chart-series-line", paint("-fx-stroke", "stroke", color(0)), both("-fx-stroke-width", "stroke-width", "3px"), only_web("fill", "none"));
        for (var i = 0; i < 8; i++) {
            rules[2 + i] = rule(".default-color" + i + ".chart-line-symbol", background_color(color(i), white), on_web(background_insets(0, 2)));
            rules[10 + i] = rule(".default-color" + i + ".chart-series-line", paint("-fx-stroke", "stroke", color(i)));
        }
        return rules;
    }
}
