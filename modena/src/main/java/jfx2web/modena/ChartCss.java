/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Box.box;
import static jfx2web.css.Fx.*;
import static jfx2web.css.Look.*;
import static jfx2web.css.Rule.rule;

import jfx2web.css.Decl;
import jfx2web.css.Rule;

/** The chart itself, its title and legend, and the chart colours by name. */
public final class ChartCss {
    private ChartCss() {}

    public static Rule[] rules() {
        var colors = new Decl[24];
        for (var i = 0; i < 8; i++) {
            colors[i * 3] = only_fx("CHART_COLOR_" + (i + 1), ChartColors.HEX[i]);
            colors[i * 3 + 1] = only_fx("CHART_COLOR_" + (i + 1) + "_TRANS_20", ChartColors.HEX[i] + "33");
            colors[i * 3 + 2] = only_fx("CHART_COLOR_" + (i + 1) + "_TRANS_70", ChartColors.HEX[i] + "b3");
        }
        return new Rule[] {
            rule(".root", colors),
            rule(".chart", both("-fx-padding", "padding", "5px")),
            rule(".chart-plot-background", background_color(BACKGROUND)),
            rule(".chart-content", both("-fx-padding", "padding", "10px")),
            rule(".chart-title", both("-fx-font-size", "font-size", "1.4em")),
            rule(".chart-legend",
                background_color(SHADOW_HIGHLIGHT_COLOR,
                    gradient("to bottom", derive(BACKGROUND, -0.1), derive(BACKGROUND, -0.05)),
                    gradient("4px", derive(BACKGROUND, -0.04), derive(BACKGROUND, 0.1))),
                background_insets(box(0, 0, -1, 0), box(0), box(1)),
                background_radius(4, 4, 3),
                both("-fx-padding", "padding", "6px")),
            rule((CharSequence) null, ".chart-legend-item, .chart-title", paint("-fx-text-fill", "color", TEXT_BACKGROUND_COLOR))
        };
    }
}
