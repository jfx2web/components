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

import jfx2web.css.Rule;

/** Modena's common styles, written once and used by the module of each control that looks that way. */
final class Common {
    private Common() {}

    /** The raised box of a button, toggle button, check box, choice box: normal, hover, pressed and focused. */
    static Rule[] raised(String box, String hover, String armed, String focused) {
        return new Rule[] {
            rule(box,
                background_color(SHADOW_HIGHLIGHT_COLOR, OUTER_BORDER, INNER_BORDER, BODY_COLOR),
                background_insets(box(0, 0, -1, 0), box(0), box(1), box(2)),
                background_radius(3, 3, 2, 1),
                padding(0.333333, 0.666667, 0.333333, 0.666667),
                text_fill(TEXT_BASE_COLOR),
                only_fx("-fx-alignment", "CENTER"), only_fx("-fx-content-display", "LEFT")),
            rule(hover, color(HOVER_BASE)),
            rule(armed, color(PRESSED_BASE)),
            focused(focused)
        };
    }

    static Rule focused(String selector) {
        return rule(selector,
            background_color(FOCUS_COLOR, INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
            background_insets(-0.2, 1, 2, -1.4, 2.6),
            background_radius(3, 2, 1, 4, 1));
    }

    /** The glow of a focused circle. */
    static final String ROUND_FOCUS = "0 0 0 0.2px var(--fx-focus-color), 0 0 0 1.4px var(--fx-faint-focus-color)";

    static Rule disabled(String selector) { return rule(selector, opacity(0.4)); }

    static Rule[] join(Rule[] first, Rule... more) {
        var all = java.util.Arrays.copyOf(first, first.length + more.length);
        System.arraycopy(more, 0, all, first.length, more.length);
        return all;
    }
}
