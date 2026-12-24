/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Box.box;
import static jfx2web.css.Fx.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.ChartColors.color;

import jfx2web.css.Rgba;
import jfx2web.css.Rule;

/** The eight symbols of a scatter chart: circle, square, diamond, cross, triangle, and the hollow ones. */
public final class ScatterChartCss {
    private ScatterChartCss() {}

    private static final String DIAMOND = "M5,0 L10,9 L5,18 L0,9 Z",
        CROSS = "M2,0 L5,4 L8,0 L10,0 L10,2 L6,5 L10,8 L10,10 L8,10 L5,6 L2,10 L0,10 L0,8 L4,5 L0,2 L0,0 Z",
        TRIANGLE = "M5,0 L10,8 L0,8 Z";

    public static Rule[] rules() {
        var white = named("white", Rgba.hex("#fff"));
        return new Rule[] {
            rule(".chart-symbol", background_color(color(0)), background_radius(5), both("-fx-padding", "padding", "5px")),
            rule(".default-color1.chart-symbol", background_color(color(1)), background_radius(0)),
            rule(".default-color2.chart-symbol", background_color(color(2)), background_radius(0), both("-fx-padding", "padding", "7px 5px 7px 5px"),
                shape(DIAMOND, 0, 0, 10, 18)),
            rule(".default-color3.chart-symbol", background_color(color(3)), background_radius(0), background_insets(0), shape(CROSS, 0, 0, 10, 10)),
            rule(".default-color4.chart-symbol", background_color(color(4)), background_radius(0), background_insets(0), shape(TRIANGLE, 0, 0, 10, 8)),
            rule(".default-color5.chart-symbol", background_color(color(5), white), background_insets(0, 2), background_radius(5),
                both("-fx-padding", "padding", "5px")),
            rule(".default-color6.chart-symbol", background_color(color(6), white), background_insets(0, 2), background_radius(0)),
            rule(".default-color7.chart-symbol", background_color(color(7), white), background_radius(0), background_insets(box(0), box(2.5)),
                both("-fx-padding", "padding", "7px 5px 7px 5px"), shape(DIAMOND, 0, 0, 10, 18),
                // the mask cuts the outer diamond; the inner white one is drawn
                only_web("background-image", "none"), only_web("background-color", "#888888"),
                web_image(DIAMOND, 0, 0, 10, 18, Rgba.hex("#fff"), "center", "5px 9px"))
        };
    }
}
