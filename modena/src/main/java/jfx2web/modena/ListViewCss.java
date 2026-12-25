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

/** List view and its cells: ul.list-view > li.list-cell > span.graphic, span.text. */
public final class ListViewCss {
    private ListViewCss() {}

    public static Rule[] rules() {
        var sheet = " > .virtual-flow > .clipped-container > .sheet > ";
        var focused = ".list-view:focus-within > .list-cell";
        var bars = ".list-view > .virtual-flow > ";
        // the browser indents a ul
        return all(new Rule[] {rule(null, ".list-view", only_web("padding", "0"))}, boxed(".list-view", CONTROL_INNER_BACKGROUND), new Rule[] {
            rule(".list-view", only_web("margin", "0"), only_web("list-style", "none"), only_web("overflow", "auto"), only_web("outline", "none"),
                only_web("cursor", "default")),
            rule(".list-cell", background(CONTROL_INNER_BACKGROUND), background_color(BACKGROUND), text_fill(TEXT_BACKGROUND_COLOR),
                only_web("display", "flex"), only_web("align-items", "center"), only_web("gap", "0.333333em"), only_web("white-space", "nowrap")),
            rule(null, ".list-cell > .graphic:empty", only_web("display", "none")),
            rule(".list-view" + ":focused" + sheet + ".list-cell:filled:selected", focused + "[data-fx~=\"filled\"][data-fx~=\"selected\"]",
                background(SELECTION_BAR)),
            rule(".list-cell:filled:selected", background(SELECTION_BAR_NON_FOCUSED)),
            rule(".list-view:focused" + sheet + ".list-cell:focused", focused + "[data-fx~=\"focused\"]",
                background_color(BACKGROUND, derive(SELECTION_BAR, 0.3), BACKGROUND), background_insets(0, 1, 2)),
            rule(".list-cell", padding(0.25, 0.583, 0.25, 0.583)),
            rule(".list-cell:odd", background(CONTROL_INNER_BACKGROUND_ALT)),
            disabled(".list-view:disabled"),
            disabled(".list-cell:filled:selected:focused:disabled, .list-cell:filled:selected:disabled")
        }, ScrollBarCss.web(".list-view"), new Rule[] {
            rule(bars + ".scroll-bar:vertical", ".list-view::-webkit-scrollbar:vertical",
                ScrollBarCss.track("to right"), background_insets(box(0), box(0, 0, 0, 1)), pad("-1 -1 -1 0")),
            rule(bars + ".scroll-bar:horizontal", ".list-view::-webkit-scrollbar:horizontal",
                ScrollBarCss.track("to bottom"), background_insets(box(0), box(1, 0, 0, 0)), pad("0 -1 -1 -1")),
            rule(bars + ".corner", ".list-view::-webkit-scrollbar-corner", background_color(derive(BASE, -0.01)))
        }, nested(".list-view"));
    }
}
