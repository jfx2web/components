/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Look.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.*;

import jfx2web.css.Paint;
import jfx2web.css.Rgba;
import jfx2web.css.Rule;

/**
 * JavaFX draws each slice's border as part of the slice; on the web the slice is a clipped box, so the borders are one
 * path (chart-pie-outline) drawn over all of them.
 */
public final class PieChartCss {
    private PieChartCss() {}

    public static Rule[] rules() {
        var rules = new Rule[16];
        rules[0] = rule(".chart-pie", only_fx("-fx-pie-color", "CHART_COLOR_1"), background_color(slice(0)), only_fx("-fx-background-insets", "1"),
            only_fx("-fx-border-color", "-fx-background"));
        rules[1] = rule(".chart-pie-label", both("-fx-padding", "padding", "3px"), paint("-fx-fill", "fill", TEXT_BASE_COLOR));
        rules[2] = rule(".chart-pie-label-line", paint("-fx-stroke", "stroke", derive(BACKGROUND, -0.2)), only_web("fill", "none"));
        for (var i = 0; i < 8; i++)
            rules[3 + i] = rule(".default-color" + i + ".chart-pie", only_fx("-fx-pie-color", "CHART_COLOR_" + (i + 1)), on_web(background_color(slice(i))));
        var white = named("white", Rgba.hex("#fff"));
        rules[11] = rule(".negative.chart-pie", only_fx("-fx-pie-color", "transparent"), background_color(white));
        rules[12] = rule(".pie-legend-symbol.chart-pie", background_radius(8), both("-fx-padding", "padding", "8px"), only_fx("-fx-border-color", "null"));
        rules[13] = rule((CharSequence) null, ".chart-pie-outline", paint("-fx-stroke", "stroke", BACKGROUND), only_web("fill", "none"), only_web("stroke-width", "1.5px"));
        rules[14] = rule((CharSequence) null, ".chart-pie-label", only_web("stroke", "none"));
        rules[15] = rule((CharSequence) null, ".pie-legend-symbol.chart-pie", only_web("background-repeat", "no-repeat"));
        return rules;
    }

    private static Paint slice(int i) {
        var color = rgba(i);
        return named("radial-gradient(radius 100%, derive(-fx-pie-color,20%), derive(-fx-pie-color,-10%))",
            css_gradient("radial-gradient(100% 100% at 0% 0%, " + color.derive(0.2).css() + ", " + color.derive(-0.1).css() + ")"));
    }
}
