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
 * Table view: div.table-view > div.column-header-background > div.header-track > (div.column-header, div.filler), then
 * div.virtual-flow > div.table-row-cell > div.table-cell, or div.placeholder. Selected rows, not cells.
 */
public final class TableViewCss {
    private TableViewCss() {}

    static final String CELL_BORDER = "-fx-table-cell-border-color";

    public static Rule[] rules() {
        var sheet = " > .virtual-flow > .clipped-container > .sheet > ";
        var focused = ".table-view:focus-within > .virtual-flow > .table-row-cell";
        var border = looked_up(CELL_BORDER);
        return all(boxed(".table-view", CONTROL_INNER_BACKGROUND), new Rule[] {
            rule(".table-view", only_fx("-fx-table-header-border-color", "-fx-box-border"), cellBorder(derive(COLOR, 0.05)),
                only_web("display", "flex"), only_web("flex-direction", "column"), only_web("outline", "none"), only_web("cursor", "default"),
                only_web("user-select", "none")),
            rule(".table-row-cell", background(CONTROL_INNER_BACKGROUND), background_color(border, BACKGROUND), background_insets(box(0), box(0, 0, 1, 0)),
                pad("0"), text_fill(TEXT_BACKGROUND_COLOR), only_web("display", "flex"), only_web("width", "max-content"), only_web("min-width", "100%")),
            rule(".table-row-cell:odd", background(CONTROL_INNER_BACKGROUND_ALT)),
            rule(".table-cell", padding(0.166667), on_web(only_web("padding-bottom", "3px")), only_fx("-fx-background-color", "null"),
                only_fx("-fx-border-color", "transparent " + CELL_BORDER + " transparent transparent"), on_web(only_web("border", "1px solid transparent")),
                on_web(only_web("border-right-color", "var(-" + CELL_BORDER + ")")), only_fx("-fx-cell-size", "2.0em"), on_web(only_web("height", "2em")),
                text_fill(TEXT_BACKGROUND_COLOR), only_web("box-sizing", "border-box"), only_web("display", "flex"), only_web("align-items", "center"),
                only_web("gap", "0.333333em"), only_web("white-space", "nowrap"), only_web("overflow", "hidden")),
            rule(null, ".table-cell > .graphic:empty", only_web("display", "none")),
            rule(null, ".table-cell > .text", only_web("overflow", "hidden"), only_web("text-overflow", "ellipsis"), only_web("min-width", "0")),
            // selected rows, then selected while the table has no focus (the order modena has them in does not matter: the first is more specific)
            rule(".table-view:focused" + sheet + ".table-row-cell:filled:selected, .table-view:focused" + sheet + ".table-row-cell .table-cell:selected",
                focused + "[data-fx~=\"filled\"][data-fx~=\"selected\"]", background(SELECTION_BAR), cellBorder(derive(SELECTION_BAR, 0.2))),
            rule(".table-row-cell:filled:selected, .table-row-cell:filled > .table-cell:selected", background(SELECTION_BAR_NON_FOCUSED),
                cellBorder(derive(SELECTION_BAR_NON_FOCUSED, 0.2))),
            rule(".table-view:focused:row-selection" + sheet + ".table-row-cell:focused, .table-view:focused:cell-selection" + sheet
                    + ".table-row-cell > .table-cell:focused", focused + "[data-fx~=\"focused\"]",
                background_color(BACKGROUND, derive(SELECTION_BAR, 0.3), BACKGROUND), background_insets(0, 1, 2)),
            rule(".table-view" + sheet + ".table-row-cell .table-cell:selected", background_color(border, BACKGROUND),
                background_insets(box(0), box(0, 0, 1, 0))),
            rule(".table-view:constrained-resize" + sheet + ".table-row-cell > .table-cell:last-visible",
                ".table-view[data-fx~=\"constrained-resize\"] > .virtual-flow > .table-row-cell > .table-cell:last-child", only_fx("-fx-border-color", "transparent"),
                only_web("border-color", "transparent")),
            disabled(".table-view:disabled"),
            disabled(".table-row-cell:selected:disabled, .table-cell:selected:disabled")
        }, TableHeaderCss.rules(".table-view"), TableCellCss.rules(".table-view", ".table-row-cell"), CellViewCss.scrollBars(".table-view"), nested(".table-view"));
    }

    static Decl cellBorder(Paint paint) { return paint(CELL_BORDER, "-" + CELL_BORDER, paint); }
}
