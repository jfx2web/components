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
import static jfx2web.modena.CommonBox.*;

import jfx2web.css.*;

/** Choice box, on the web a native select: the arrow is part of its background. */
public final class ChoiceBoxCss {
    private ChoiceBoxCss() {}

    static final String ARROW = "M 0 0 h 7 l -3.5 4 z";

    public static Rule[] rules() {
        var raised = raised(".choice-box", ".choice-box:hover", ".choice-box:showing", ".choice-box:focused");
        for (var i : new int[] {0, 3})
            raised[i] = and(raised[i],
                web_image(ARROW, 0, 0, 7, 4, MARK_HIGHLIGHT_COLOR, "right 8px top 11px", "8px 4px"),
                web_image(ARROW, 0, 0, 7, 4, MARK_COLOR, "right 8px top 10px", "8px 4px"));
        return join(raised,
            rule(null, ".choice-box:open", color(PRESSED_BASE)),
            rule(".choice-box", pad("0"), only_web("padding", "0.333333em 25px 0.333333em 0.666667em"), only_web("appearance", "none"),
                only_web("border", "0"), only_web("font", "inherit"), only_web("line-height", "1.25"), only_web("outline", "none"),
                only_web("height", "23px")),
            rule(".choice-box > .label", padding(0.333333, 0.666667, 0.333333, 0.666667), text_fill(TEXT_BASE_COLOR)),
            rule(".choice-box > .open-button", pad("0.5em 0.667em 0.5em 0.0em")),
            rule(".choice-box > .open-button > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)),
                pad("0.166667em 0.333333em 0.166667em 0.333333em"), shape(ARROW, 0, 0, 7, 4)),
            rule(".choice-box > .context-menu", only_fx("-fx-background-radius", "6, 5, 4")),
            disabled(".choice-box:disabled"),
            rule(".cell > .choice-box", background_color(TRANSPARENT), background_insets(0), background_radius(0), pad("0.0em 0.5em 0.0em 0.0em"),
                only_fx("-fx-alignment", "CENTER_LEFT"), only_fx("-fx-content-display", "LEFT")),
            rule(".cell > .choice-box > .label", pad("0em 0.333333em 0.0em 0.333333")),
            rule(".cell:focused:selected > .choice-box > .label", text_fill(hex("#fff"))),
            rule(".cell:focused:selected > .choice-box > .open-button > .arrow", background_color(MARK_HIGHLIGHT_COLOR, hex("#fff"))));
    }
}
