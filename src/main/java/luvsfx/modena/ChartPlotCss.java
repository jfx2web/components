/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package luvsfx.modena;

import static luvsfx.Fx.*;
import static luvsfx.Look.*;
import static luvsfx.Rule.rule;

import luvsfx.Rule;

public final class ChartPlotCss {
    private ChartPlotCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(".chart-vertical-grid-lines", paint("-fx-stroke", "stroke", derive(BACKGROUND, -0.1)),
                only_fx("-fx-stroke-dash-array", "0.25em, 0.25em"), only_web("stroke-dasharray", "0.25em 0.25em")),
            rule(".chart-horizontal-grid-lines", paint("-fx-stroke", "stroke", derive(BACKGROUND, -0.1)),
                only_fx("-fx-stroke-dash-array", "0.25em, 0.25em"), only_web("stroke-dasharray", "0.25em 0.25em")),
            rule(".chart-alternative-column-fill", only_fx("-fx-fill", "null"), only_fx("-fx-stroke", "null")),
            rule(".chart-alternative-row-fill", only_fx("-fx-fill", "null"), only_fx("-fx-stroke", "null")),
            rule(".chart-vertical-zero-line, .chart-horizontal-zero-line", paint("-fx-stroke", "stroke", derive(TEXT_BACKGROUND_COLOR, 0.4)))
        };
    }
}
