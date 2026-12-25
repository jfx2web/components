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

/**
 * Tree table view: the header of a table view, then div.virtual-flow > div.tree-table-row-cell > div.tree-table-cell. The
 * tree column's cell holds div.tree-disclosure-node and span.tree-graphic before its content; on the desktop the arrow is
 * a child of the row.
 */
public final class TreeTableViewCss {
    private TreeTableViewCss() {}

    public static Rule[] rules() {
        var view = ".tree-table-view";
        var sheet = " > .virtual-flow > .clipped-container > .sheet > ";
        var row = ".tree-table-row-cell";
        var focused = view + ":focus-within > .virtual-flow > " + row;
        var node = row + " > .tree-disclosure-node";
        var webNode = row + " > .tree-table-cell > .tree-disclosure-node";
        var border = looked_up(TableViewCss.CELL_BORDER);
        return all(boxed(view, CONTROL_INNER_BACKGROUND), new Rule[] {
            rule(view, only_fx("-fx-table-header-border-color", "-fx-box-border"), TableViewCss.cellBorder(derive(COLOR, 0.05)),
                only_web("display", "flex"), only_web("flex-direction", "column"), only_web("outline", "none"), only_web("cursor", "default"),
                only_web("user-select", "none")),
            rule(row, background(CONTROL_INNER_BACKGROUND), background_color(BACKGROUND), pad("0"), text_fill(TEXT_BACKGROUND_COLOR),
                only_fx("-fx-indent", "1em"), only_web("display", "flex"), only_web("width", "max-content"), only_web("min-width", "100%")),
            rule(".tree-table-cell", padding(0.25, 0.166667, 0.083, 0.166667), only_fx("-fx-background-color", "null"),
                only_fx("-fx-border-color", "transparent " + TableViewCss.CELL_BORDER + " transparent transparent"), on_web(only_web("border", "1px solid transparent")),
                on_web(only_web("border-right-color", "var(-" + TableViewCss.CELL_BORDER + ")")), only_fx("-fx-cell-size", "2.0em"), on_web(only_web("height", "2em")),
                on_web(only_web("padding-bottom", "3px")),
                text_fill(TEXT_BACKGROUND_COLOR), only_web("box-sizing", "border-box"), only_web("display", "flex"), only_web("align-items", "center"),
                only_web("white-space", "nowrap"), only_web("overflow", "hidden")),
            rule(null, ".tree-table-cell > .graphic:empty, .tree-table-cell > .tree-graphic:empty", only_web("display", "none")),
            rule(null, ".tree-table-cell > .graphic, .tree-table-cell > .tree-graphic", only_web("margin-right", "0.333333em")),
            rule(null, ".tree-table-cell > .text", only_web("overflow", "hidden"), only_web("text-overflow", "ellipsis"), only_web("min-width", "0")),
            // the arrow starts at the row's edge, not inside the cell's padding and border
            rule(null, ".tree-table-cell > .tree-disclosure-node", only_web("margin-left", "calc(var(--fx-level, 0) * 1em - 0.166667em - 1px)"),
                only_web("margin-right", "3px")),
            rule(view + ":focused" + sheet + row + ":filled:selected, " + view + ":focused" + sheet + row + " .tree-table-cell:selected",
                focused + "[data-fx~=\"filled\"][data-fx~=\"selected\"]", background(SELECTION_BAR), TableViewCss.cellBorder(derive(SELECTION_BAR, 0.2))),
            rule(row + ":filled:selected, " + row + ":filled > .tree-table-cell:selected", background(SELECTION_BAR_NON_FOCUSED),
                TableViewCss.cellBorder(derive(SELECTION_BAR_NON_FOCUSED, 0.2))),
            rule(view + ":focused:row-selection" + sheet + row + ":focused, " + view + ":focused:cell-selection" + sheet + row + " > .tree-table-cell:focused",
                focused + "[data-fx~=\"focused\"]", background_color(BACKGROUND, derive(SELECTION_BAR, 0.3), BACKGROUND), background_insets(0, 1, 2)),
            rule(view + sheet + row + " .tree-table-cell:selected", background_color(border, BACKGROUND), background_insets(box(0), box(0, 0, 1, 0))),
            rule(node, webNode, only_fx("-fx-padding", "4 6 4 8"), only_web("padding", "4px 6px 4px 8px"), only_fx("-fx-background-color", "transparent"),
                only_web("margin-top", "-4px"), only_web("margin-bottom", "-4px"), only_web("flex", "0 0 auto")),
            rule(node + " > .arrow", webNode + " > .arrow", background_color(TEXT_BACKGROUND_COLOR), padding(0.333333, 0.229, 0.333333, 0.229),
                shape("M 0 -3.5 L 4 0 L 0 3.5 z", 0, -3.5, 4, 7), on_web(only_web("padding", "4px 3px"))),
            rule(row + ":expanded > .tree-disclosure-node > .arrow", row + "[data-fx~=\"expanded\"] > .tree-table-cell > .tree-disclosure-node > .arrow",
                only_fx("-fx-rotate", "90"), on_web(only_web("transform", "rotate(90deg)"))),
            rule(null, row + "[data-fx~=\"leaf\"] > .tree-table-cell > .tree-disclosure-node", only_web("visibility", "hidden")),
            rule(view + ":constrained-resize" + sheet + row + " > .tree-table-cell:last-visible",
                view + "[data-fx~=\"constrained-resize\"] > .virtual-flow > " + row + " > .tree-table-cell:last-child",
                only_fx("-fx-border-color", "transparent"), only_web("border-color", "transparent")),
            disabled(view + ":disabled"),
            disabled(node + ":disabled"),
            disabled(row + ":selected:disabled, .tree-table-cell:selected:disabled")
        }, TableHeaderCss.rules(view), TableCellCss.rules(view, row), CellViewCss.scrollBars(view), nested(view));
    }
}
