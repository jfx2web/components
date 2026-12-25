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

/** Choice box: on the web JavaFX's parts, under an invisible native select. */
public final class ChoiceBoxCss {
    private ChoiceBoxCss() {}

    static final String ARROW = "M 0 0 h 7 l -3.5 4 z";

    public static Rule[] rules() {
        return join(raised(".choice-box", ".choice-box:hover", ".choice-box:showing", ".choice-box:focused"),
            rule(null, ".choice-box:has(> select:open)", color(PRESSED_BASE)),
            rule(".choice-box", pad("0"), only_web("display", "inline-flex"), only_web("align-items", "center"), only_web("position", "relative"),
                only_web("box-sizing", "border-box"), only_web("vertical-align", "top")),
            rule(".choice-box > .label", only_web("padding-right", "1em"), padding(0.333333, 0.666667, 0.333333, 0.666667), text_fill(TEXT_BASE_COLOR),
                only_web("flex", "1"), only_web("min-height", "1.25em"), only_web("white-space", "pre"), only_web("overflow", "hidden")),
            // as wide as the widest item, whichever is chosen: all of them as lines of no height
            rule(null, ".choice-box > .label::after", only_web("content", "attr(data-items)"), only_web("display", "block"), only_web("height", "0"), only_web("visibility", "hidden")),
            rule(".choice-box > .open-button", pad("0.5em 0.667em 0.5em 0.0em"), only_web("display", "flex"), only_web("align-items", "center"), on_web(only_web("padding-left", "1px"))),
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
