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

/** Toggle button, its selected state and the pill variants of a segmented row. */
public final class ToggleButtonCss {
    private ToggleButtonCss() {}

    public static Rule[] rules() {
        var pressed = gradient("to bottom", stop(derive(COLOR, -0.22), 0), stop(derive(COLOR, -0.13), 0.2), stop(derive(COLOR, -0.11), 0.5));
        var edge = only_web("box-shadow", "0 1px 0 var(--fx-shadow-highlight-color)");
        return join(raised(".toggle-button", ".toggle-button:hover", ".toggle-button:armed", ".toggle-button:focused"),
            rule(".toggle-button", only_web("border", "0"), only_web("font", "inherit"), only_web("outline", "none"), only_web("min-height", "fit-content")),
            disabled(".toggle-button:disabled"),
            rule(".toggle-button:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", TEXT_BASE_COLOR.fx())),
            rule(".toggle-button.left-pill",
                background_radius(box(3, 0, 0, 3), box(3, 0, 0, 3), box(2, 0, 0, 2), box(1, 0, 0, 1)),
                background_insets(box(0, 0, -1, 0), box(0), box(1), box(2)),
                padding(0.333333, 0.666667, 0.333333, 0.75),
                only_web("border-radius", "3px 0 0 3px")),
            rule(".toggle-button.center-pill",
                background_radius(0),
                background_insets(box(0, 0, -1, 0), box(0, 0, 0, 0), box(1, 1, 1, 0), box(2, 2, 2, 1)),
                edge),
            rule(".toggle-button.right-pill",
                background_radius(box(0, 3, 3, 0), box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0)),
                background_insets(box(0, 0, -1, 0), box(0), box(1, 1, 1, 0), box(2, 2, 2, 1)),
                only_web("border-radius", "0 3px 3px 0"), edge),
            rule(".toggle-button.left-pill:focused",
                background_insets(box(-0.2, 0, -0.2, -0.2), box(1), box(2), box(-1.4, 0, -1.4, -1.4), box(2.6)),
                background_radius(box(3, 0, 0, 3), box(2, 0, 0, 2), box(1, 0, 0, 1), box(4, 0, 0, 4), box(1, 0, 0, 1))),
            rule(".toggle-button.center-pill:focused",
                background_insets(box(-0.2, 0, -0.2, -1), box(1, 1, 1, 0), box(2, 2, 2, 1), box(-1.4, 0, -1.4, -1), box(2.6, 2.6, 2.6, 1.6)),
                background_radius(0, 0, 0, 0, 0)),
            rule(".toggle-button.right-pill:focused",
                background_insets(box(-0.2, -0.2, -0.2, -1), box(1, 1, 1, 0), box(2, 2, 2, 1), box(-1.4, -1.4, -1.4, -1), box(2.6, 2.6, 2.6, 1.6)),
                background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0), box(0, 4, 4, 0), box(0, 1, 1, 0))),
            rule(".toggle-button:selected.left-pill:focused",
                background_insets(box(-0.2, 0, -0.2, -0.2), box(1), box(-1.4, 0, -1.4, -1.4), box(2.6)),
                background_radius(box(3, 0, 0, 3), box(2, 0, 0, 2), box(4, 0, 0, 4), box(0))),
            rule(".toggle-button:selected.center-pill:focused",
                background_insets(box(-0.2, 0, -0.2, -1), box(1, 1, 1, 0), box(-1.4, 0, -1.4, -1), box(2.6, 2.6, 2.6, 1.6)),
                background_radius(0, 0, 0, 0)),
            rule(".toggle-button:selected.right-pill:focused",
                background_insets(box(-0.2, -0.2, -0.2, -1), box(1, 1, 1, 0), box(-1.4, -1.4, -1.4, -1), box(2.6, 2.6, 2.6, 1.6)),
                background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 4, 4, 0), box(0))),
            rule(".toggle-button:selected",
                background_color(SHADOW_HIGHLIGHT_COLOR, gradient("to bottom", derive(OUTER_BORDER, -0.2), OUTER_BORDER), pressed),
                background_insets(box(0, 0, -1, 0), box(0), box(1))),
            rule(".toggle-button:selected:focused",
                background_color(FOCUS_COLOR, pressed, FAINT_FOCUS_COLOR, pressed),
                background_insets(-0.2, 1, -1.4, 2.6),
                background_radius(3, 2, 4, 0)));
    }
}
