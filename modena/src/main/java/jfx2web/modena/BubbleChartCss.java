/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.*;

import jfx2web.css.Paint;
import jfx2web.css.Rule;

public final class BubbleChartCss {
    private BubbleChartCss() {}

    public static Rule[] rules() {
        var rules = new Rule[10];
        rules[0] = rule(".bubble-legend-symbol", background_radius(8), both("-fx-padding", "padding", "8px"));
        rules[1] = rule(".chart-bubble", only_fx("-fx-bubble-fill", "CHART_COLOR_1_TRANS_70"), background_color(bubble(0)));
        for (var i = 0; i < 8; i++)
            rules[2 + i] = rule(".default-color" + i + ".chart-bubble", only_fx("-fx-bubble-fill", "CHART_COLOR_" + (i + 1) + "_TRANS_70"),
                on_web(background_color(bubble(i))));
        return rules;
    }

    private static Paint bubble(int i) {
        var fill = faded(i, 70);
        return named("radial-gradient(center 50% 50%, radius 80%, derive(-fx-bubble-fill,20%), derive(-fx-bubble-fill,-30%))",
            css_gradient("radial-gradient(80% 80% at 50% 50%, " + fill.derive(0.2).css() + ", " + fill.derive(-0.3).css() + ")"));
    }
}
