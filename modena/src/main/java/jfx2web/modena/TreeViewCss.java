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

/** Tree view: div.tree-view > div.virtual-flow > div.tree-cell > (div.tree-disclosure-node > div.arrow, span.graphic, span.text). */
public final class TreeViewCss {
    private TreeViewCss() {}

    public static Rule[] rules() {
        var sheet = " > .virtual-flow > .clipped-container > .sheet > ";
        var focused = ".tree-view:focus-within > .virtual-flow > .tree-cell";
        var node = ".tree-cell > .tree-disclosure-node";
        return all(boxed(".tree-view", CONTROL_INNER_BACKGROUND), new Rule[] {
            rule(".tree-view", only_web("display", "flex"), only_web("flex-direction", "column"), only_web("outline", "none"), only_web("cursor", "default"),
                only_web("user-select", "none")),
            rule(".tree-cell", background(CONTROL_INNER_BACKGROUND), background_color(BACKGROUND), text_fill(TEXT_BACKGROUND_COLOR)),
            rule(".tree-view:focused" + sheet + ".tree-cell:filled:selected", focused + "[data-fx~=\"filled\"][data-fx~=\"selected\"]",
                background(SELECTION_BAR)),
            rule(".tree-cell:filled:selected", background(SELECTION_BAR_NON_FOCUSED)),
            rule(".tree-view:focused" + sheet + ".tree-cell:focused", focused + "[data-fx~=\"focused\"]",
                background_color(BACKGROUND, derive(SELECTION_BAR, 0.3), BACKGROUND), background_insets(0, 1, 2)),
            rule(".tree-cell", padding(0.25), only_fx("-fx-indent", "1em"),
                only_web("display", "flex"), only_web("align-items", "center"), only_web("white-space", "nowrap")),
            rule(".tree-cell .label", padding(0, 0, 0, 0.25)),
            rule(null, ".tree-cell > .graphic:empty", only_web("display", "none")),
            rule(null, ".tree-cell > .graphic", only_web("margin-right", "0.333333em")),
            rule(node, only_fx("-fx-padding", "4 6 4 8"), only_web("padding", "4px 6px 4px 8px"), only_fx("-fx-background-color", "transparent"),
                // as in JavaFX, the arrow does not make the row taller
                only_web("margin", "-4px 0 -4px calc(var(--fx-level, 0) * var(--fx-indent, 1em))"),
                only_web("flex", "0 0 auto")),
            rule(node + " > .arrow", background_color(TEXT_BACKGROUND_COLOR), padding(0.333333, 0.229, 0.333333, 0.229),
                shape("M 0 -3.5 L 4 0 L 0 3.5 z", 0, -3.5, 4, 7), on_web(only_web("padding", "4px 3px"))),
            rule(".tree-cell:expanded > .tree-disclosure-node > .arrow", only_fx("-fx-rotate", "90"), on_web(only_web("transform", "rotate(90deg)"))),
            rule(null, ".tree-cell[data-fx~=\"leaf\"] > .tree-disclosure-node", only_web("visibility", "hidden")),
            disabled(".tree-view:disabled"),
            disabled(".tree-cell:filled:selected:focused:disabled, .tree-cell:filled:selected:disabled"),
            disabled(node + ":disabled")
        }, CellViewCss.scrollBars(".tree-view"), nested(".tree-view"));
    }
}
