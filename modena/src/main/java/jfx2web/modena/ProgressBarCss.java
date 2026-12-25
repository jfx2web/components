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

/** The sweep of an indeterminate bar is done by JavaFX's skin, not by modena; on the web the component animates it. */
public final class ProgressBarCss {
    private ProgressBarCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            disabled(".progress-bar:disabled"),
            rule(".progress-bar",
                only_fx("-fx-indeterminate-bar-length", "60"), only_fx("-fx-indeterminate-bar-escape", "true"),
                only_fx("-fx-indeterminate-bar-flip", "true"), only_fx("-fx-indeterminate-bar-animation-time", "2"),
                only_web("display", "inline-block"), only_web("vertical-align", "middle"), only_web("position", "relative"),
                only_web("width", "100px")),
            rule(".progress-bar > .bar",
                background_color(gradient("to bottom", derive(ACCENT, -0.07), derive(ACCENT, 0), derive(ACCENT, -0.03), derive(ACCENT, -0.09))),
                background_insets(box(3, 3, 4, 3)),
                only_fx("-fx-background-radius", "2"),
                // the bar's padding is the height of the whole control; its width is the progress
                padding(0.75), only_web("padding-inline", "0 !important"),
                only_web("position", "relative"), only_web("box-sizing", "border-box"), only_web("min-height", "100%"),
                only_web("clip-path", "inset(3px 3px 4px 3px round 2px)")),
            rule(".progress-bar:indeterminate > .bar",
                background_color(gradient("to left", TRANSPARENT, ACCENT)),
                only_web("width", "60px")),
            rule(".progress-bar > .track",
                background_color(SHADOW_HIGHLIGHT_COLOR,
                    gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER),
                    gradient("to bottom", derive(CONTROL_INNER_BACKGROUND, -0.07), derive(CONTROL_INNER_BACKGROUND, 0),
                        derive(CONTROL_INNER_BACKGROUND, -0.03), derive(CONTROL_INNER_BACKGROUND, -0.09))),
                background_insets(box(0), box(0, 0, 1, 0), box(1, 1, 2, 1)),
                background_radius(4, 3, 2),
                only_web("position", "absolute"), only_web("inset", "0")),
            // web: the element ends 1 px higher and the highlight is a shadow, so that the lower corners are round too
            rule(".progress-bar > div.track",
                on_web(background_color(gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER),
                    gradient("to bottom", derive(CONTROL_INNER_BACKGROUND, -0.07), derive(CONTROL_INNER_BACKGROUND, 0),
                        derive(CONTROL_INNER_BACKGROUND, -0.03), derive(CONTROL_INNER_BACKGROUND, -0.09)))),
                on_web(background_insets(0, 1)),
                only_web("inset", "0 0 1px 0"), only_web("box-shadow", "0 1px 0 var(--fx-shadow-highlight-color)"))
        };
    }
}
