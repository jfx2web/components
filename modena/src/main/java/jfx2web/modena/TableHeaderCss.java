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

/** A table's and a tree table's column headers, filler and sort marks, and what its placeholder, resizing and column dragging look like. */
final class TableHeaderCss {
    private TableHeaderCss() {}

    static Rule[] rules(String view) {
        var t = view + " ";
        var header = t + ".column-header";
        var sorted = header + "[data-fx~=\"ascending\"] > .arrow, " + header + "[data-fx~=\"descending\"] > .arrow";
        return new Rule[] {
            rule(t + ".column-resize-line", background(ACCENT), background_color(BACKGROUND), padding(0, 0.0416667, 0, 0.0416667)),
            rule(t + ".column-header-background", background_color(INNER_BORDER, BODY_COLOR), background_insets(0, 1)),
            rule(header + ", " + t + ".filler, " + view + " > .column-header-background > .show-hide-columns-button, " + view + ":constrained-resize .filler",
                background_color(BOX_BORDER, INNER_BORDER, BODY_COLOR), background_insets(box(0), box(0, 1, 1, 0), box(1, 2, 2, 1)),
                both("-fx-font-weight", "font-weight", "bold"), only_fx("-fx-size", "2em"), only_web("height", "2em"),
                only_fx("-fx-text-fill", "-fx-selection-bar-text"), padding(0.166667)),
            rule(header + " .context-menu, " + view + " > .column-header-background > .show-hide-columns-button .context-menu",
                only_fx("-fx-font-weight", "null")),
            rule(t + ".filler, " + view + ":constrained-resize .filler", background_insets(box(0), box(0, 0, 1, 0), box(1, 1, 2, 1))),
            rule(view + " > .column-header-background > .show-hide-columns-button", background_insets(box(0), box(0, 0, 1, 1), box(1, 1, 2, 2))),
            rule(null, header, only_web("display", "flex"), only_web("align-items", "center"), only_web("white-space", "nowrap")),
            rule(header + " .sort-order-dots-container", only_fx("-fx-padding", "2 0 2 0"), only_web("padding", "2px 0"), only_web("display", "none"),
                only_web("position", "absolute"), only_web("right", "4px"), only_web("bottom", "0"), only_web("gap", "1px")),
            rule(null, header + "[data-sort-order] > .sort-order-dots-container", only_web("display", "flex")),
            rule(null, header + "[data-sort-order=\"1\"] .sort-order-dot:nth-child(n+2), " + header + "[data-sort-order=\"2\"] .sort-order-dot:nth-child(n+3)",
                only_web("display", "none")),
            rule(header + " .sort-order", both("-fx-font-size", "font-size", "0.916667em")),
            rule(header + " .sort-order-dot", background_color(MARK_COLOR), padding(0.115), only_fx("-fx-background-radius", "0.115em"),
                only_web("border-radius", "0.115em")),
            rule(header + " .label", only_fx("-fx-alignment", "center"), only_web("flex", "1"), only_web("min-width", "0"), only_web("overflow", "hidden"),
                only_web("text-overflow", "ellipsis"), only_web("text-align", "center")),
            rule(t + ".show-hide-column-image", background_color(MARK_COLOR), padding(0.25), only_fx("-fx-shape",
                "\"M398.902,298.045c0.667,0,1.333,0,2,0c0,0.667,0,1.333,0,2c0.667,0,1.333,0,2,0c0,0.667,0,1.333,0,2c-0.667,0-1.333,0-2,0c0,0.666,0,1.332,0,1.999"
                + "c-0.667,0-1.333,0-2,0c0-0.667,0-1.333,0-1.999c-0.666,0-1.333,0-1.999,0c0-0.667,0-1.334,0-2c0.666,0,1.333,0,1.999,0C398.902,299.378,398.902,298.711,398.902,298.045z\"")),
            rule(t + ".column-drag-header", background(ACCENT), background_color(SELECTION_BAR), border_color(TRANSPARENT), opacity(0.6)),
            rule(t + ".column-overlay", only_fx("-fx-background-color", "darkgray"), opacity(0.3)),
            rule(t + ".arrow", background_color(MARK_COLOR), padding(0.25, 0.3125, 0.25, 0.3125), shape("M 0 0 h 7 l -3.5 4 z", 0, 0, 7, 4)),
            rule(null, header + " > .arrow", only_web("display", "none"), only_web("flex", "0 0 auto"), only_web("margin-right", "4px")),
            rule(null, sorted, only_web("display", "block")),
            rule(null, header + "[data-fx~=\"ascending\"] > .arrow", only_web("transform", "rotate(180deg)")),
            rule(t + ".empty-table", only_fx("-fx-background-color", "white"), both("-fx-font-size", "font-size", "1.166667em"))
        };
    }
}
