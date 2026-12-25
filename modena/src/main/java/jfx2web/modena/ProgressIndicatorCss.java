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
import static jfx2web.modena.Common.*;

import jfx2web.css.Rule;

/**
 * The pie is --fx-progress (0 to 1) on the root; the tick shows when it is 1. The turning of the spinner and the fading of
 * its segments are done by JavaFX's skin, not by modena; on the web the component animates them.
 */
public final class ProgressIndicatorCss {
    private ProgressIndicatorCss() {}

    /** Where each segment's dot starts, segment0 to segment11. */
    private static final String[] DOTS = {"41.98 14.74", "33.75 6.51", "22.49 3.5", "11.24 6.51", "3.01 14.74", "0.0 26.0",
        "3.01 37.25", "11.25 45.48", "22.5 48.5", "33.75 45.48", "41.98 37.25", "45.0 26.0"};

    public static Rule[] rules() {
        var all = new Rule[] {
            disabled(".progress-indicator:disabled"),
            rule(".progress-indicator",
                only_fx("-fx-indeterminate-segment-count", "12"), only_fx("-fx-spin-enabled", "true"),
                only_web("display", "inline-block"), only_web("vertical-align", "middle"),
                only_web("max-width", "max-content"), only_web("max-height", "3.333333em")),
            rule(".progress-indicator:indeterminate", only_web("max-height", "4.375em")),
            rule(".progress-indicator > .determinate-indicator > .indicator",
                background_color(oval(BOX_BORDER),
                    radial_gradient(stop(CONTROL_INNER_BACKGROUND, 0.7), stop(derive(CONTROL_INNER_BACKGROUND, -0.09), 1)),
                    oval(CONTROL_INNER_BACKGROUND)),
                background_insets(box(0), box(1), box(5, 2, 1, 2)),
                padding(0.166667),
                only_web("position", "absolute"), only_web("inset", "0"), only_web("padding", "0"), only_web("border-radius", "50%")),
            rule(".progress-indicator > .determinate-indicator > .progress",
                background_color(ACCENT),
                padding(0.083333),
                only_web("position", "absolute"), only_web("inset", "2px"), only_web("padding", "0"), only_web("border-radius", "50%"),
                only_web("mask-image", "conic-gradient(#000 calc(var(--fx-progress, 0) * 1turn), transparent 0)")),
            rule(".progress-indicator > .determinate-indicator > .tick",
                only_fx("-fx-background-color", "white"), only_web("background-color", "white"),
                only_fx("-fx-background-insets", "0"),
                padding(0.666667),
                shape(CheckBoxCss.TICK, -0.360249, -0.936907, 16.391641, 17.102907),
                only_web("position", "absolute"), only_web("padding", "0.458333em"), only_web("top", "0.5em"), only_web("left", "0.416667em"),
                only_web("opacity", "calc((var(--fx-progress, 0) - 0.999) * 1000)")),
            rule(".progress-indicator > .determinate-indicator > .percentage",
                only_fx("-fx-font-size", "0.916667em"), // JavaFX's skin draws it at the full size
                paint("-fx-fill", "color", TEXT_BACKGROUND_COLOR),
                only_web("display", "block"), only_web("position", "absolute"), only_web("top", "calc(100% + 2px)"), only_web("left", "-50%"), only_web("right", "-50%"),
                only_web("text-align", "center"), only_web("white-space", "nowrap")),
            rule(".progress-indicator > .determinate-indicator", only_web("position", "relative"), only_web("width", "1.833333em"), only_web("height", "1.833333em"),
                only_web("margin-bottom", "1.25em")),
            rule(".progress-indicator:indeterminate > .spinner",
                background_color(TRANSPARENT),
                background_insets(0),
                background_radius(0),
                only_web("position", "relative"), only_web("width", "4.333333em"), only_web("height", "4.333333em")),
            rule(".progress-indicator:indeterminate .segment",
                background_color(ACCENT),
                only_web("position", "absolute"), only_web("inset", "0"))
        };
        var rules = java.util.Arrays.copyOf(all, all.length + DOTS.length);
        for (var i = 0; i < DOTS.length; i++)
            rules[all.length + i] = rule(".progress-indicator:indeterminate .segment" + i,
                // one box of 52 around the whole ring for all twelve, so each dot falls into its place
                shape("M" + DOTS[i] + " a3.5,3.5 0 1,1 0,1 Z", -0.036, 0.5, 52, 52),
                only_web("opacity", Integer.toString(100 - i * 7) + "%"));
        return rules;
    }
}
