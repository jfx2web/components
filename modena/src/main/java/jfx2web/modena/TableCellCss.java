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

/** modena's check box inside a table or tree table cell, and the web layout of the controls placed in cells. */
final class TableCellCss {
    private TableCellCss() {}

    static Rule[] rules(String view, String row) {
        var cell = ".check-box-table-cell";
        var sheet = view + ":focused > .virtual-flow > .clipped-container > .sheet > " + row;
        var web = view + ":focus-within > .virtual-flow > " + row;
        var box = " > .check-box > .box";
        var field = view + " .virtual-flow .cell > .graphic > .text-field";
        return new Rule[] {
            rule(cell, only_fx("-fx-alignment", "center"), pad("0"), only_web("justify-content", "center")),
            rule(cell + " > .check-box", cell + " > .graphic > .check-box", both("-fx-font-size", "font-size", "0.8em"), opacity(1),
                only_fx("-fx-padding", "0 0 1 0"), only_web("padding", "0 0 2px 0")),
            rule(cell + box, cell + " > .graphic" + box, background_color(OUTER_BORDER, BACKGROUND), background_insets(0, 1)),
            rule(cell + " > .check-box:focused > .box", cell + " > .graphic > .check-box:focus-within > .box",
                background_color(FOCUS_COLOR, OUTER_BORDER, BACKGROUND), background_insets(-0.2, 1, 1.6), background_radius(3, 2, 1)),
            rule(cell + " > .check-box:selected > .box > .mark", cell + " > .graphic > .check-box[data-fx~=\"selected\"] > .box > .mark",
                background_color(TEXT_BACKGROUND_COLOR), background_insets(0)),
            rule(sheet + ":filled > .check-box-table-cell:selected > .check-box > .box, " + sheet + ":filled:selected > .check-box-table-cell > .check-box > .box",
                web + "[data-fx~=\"filled\"][data-fx~=\"selected\"] > .check-box-table-cell > .graphic" + box, background_color(derive(ACCENT, 0.4), BACKGROUND)),
            // no text beside the box, so nothing to keep a gap to; the empty text span would move the box off the centre
            rule(null, cell + " > .text", only_web("display", "none")),
            rule(null, cell + " > .graphic > .check-box > .text", only_web("display", "none")),
            rule(null, ".check-box-tree-table-cell", only_web("justify-content", "center")),
            rule(null, view + " .virtual-flow .cell > .graphic:has(> .text-field)", only_web("flex", "1"), only_web("min-width", "0")),
            rule(null, field, only_web("width", "100%"), only_web("box-sizing", "border-box")),
            rule(null, field + " ~ .text", only_web("display", "none")),
            rule(null, view + " .virtual-flow .cell[data-fx~=\"editing\"]", only_web("height", "auto"))
        };
    }
}
