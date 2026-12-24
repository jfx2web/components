/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Look.*;
import static jfx2web.css.Rule.rule;

import jfx2web.css.Paint;
import jfx2web.css.Fallback;
import jfx2web.css.Rule;

public final class AxisCss {
    private AxisCss() {}

    public static Rule[] rules() {
        var axis = named("AXIS_COLOR", derive(BACKGROUND, -0.2));
        return new Rule[] {
            rule(".axis",
                only_fx("AXIS_COLOR", "derive(-fx-background, -20%)"),
                only_fx("-fx-tick-label-font-size", "0.833333em"),
                only_fx("-fx-tick-label-fill", "derive(-fx-text-background-color, 30%)"),
                only_web("border", "1px solid transparent")),
            rule(".axis:top", only_fx("-fx-border-color", "transparent transparent AXIS_COLOR transparent"), on_web(paint("", "border-bottom-color", axis))),
            rule(".axis:right", only_fx("-fx-border-color", "transparent transparent transparent AXIS_COLOR"), on_web(paint("", "border-left-color", axis))),
            rule(".axis:bottom", only_fx("-fx-border-color", "AXIS_COLOR transparent transparent transparent"), on_web(paint("", "border-top-color", axis))),
            rule(".axis:left", only_fx("-fx-border-color", "transparent AXIS_COLOR transparent transparent"), on_web(paint("", "border-right-color", axis))),
            rule(".axis:top > .axis-label, .axis:left > .axis-label", only_fx("-fx-padding", "0 0 4px 0")),
            rule(".axis:bottom > .axis-label, .axis:right > .axis-label", only_fx("-fx-padding", "4px 0 0 0")),
            rule(".axis-tick-mark, .axis-minor-tick-mark", only_fx("-fx-fill", "null"), paint("-fx-stroke", "stroke", axis), only_web("fill", "none")),
            rule((CharSequence) null, ".axis .tick-label", paint("-fx-fill", "fill", new Fallback("--fx-tick-label-fill", derive(TEXT_BACKGROUND_COLOR, 0.3)))),
            rule((CharSequence) null, ".axis-tick-mark", only_web("display", "var(--fx-tick-mark, inline)")),
            rule((CharSequence) null, ".axis-minor-tick-mark", only_web("display", "var(--fx-minor-tick-mark, inline)")),
            rule((CharSequence) null, ".axis .axis-label", paint("-fx-fill", "fill", TEXT_BACKGROUND_COLOR))
        };
    }
}
