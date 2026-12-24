/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package luvsfx.modena;

import static luvsfx.Box.box;
import static luvsfx.Fx.*;
import static luvsfx.Look.*;
import static luvsfx.Rule.rule;
import static luvsfx.modena.Common.*;
import static luvsfx.modena.CommonBox.*;

import luvsfx.*;

/** modena's check box inside a table cell (a CheckBoxTableCell on the desktop). */
final class TableCellCss {
    private TableCellCss() {}

    static Rule[] rules() {
        var cell = ".check-box-table-cell";
        var sheet = ".table-view:focused > .virtual-flow > .clipped-container > .sheet > ";
        return new Rule[] {
            rule(cell, only_fx("-fx-alignment", "center"), pad("0"), only_web("justify-content", "center")),
            rule(cell + " > .check-box", both("-fx-font-size", "font-size", "0.8em"), opacity(1), only_fx("-fx-padding", "0 0 1 0"),
                only_web("padding", "0 0 1px 0")),
            rule(cell + " > .check-box > .box", background_color(OUTER_BORDER, BACKGROUND), background_insets(0, 1)),
            rule(cell + " > .check-box:focused > .box", background_color(FOCUS_COLOR, OUTER_BORDER, BACKGROUND), background_insets(-0.2, 1, 1.6),
                background_radius(3, 2, 1)),
            rule(cell + " > .check-box:selected > .box > .mark", background_color(TEXT_BACKGROUND_COLOR), background_insets(0)),
            rule(sheet + ".table-row-cell:filled > .check-box-table-cell:selected > .check-box > .box, " + sheet
                    + ".table-row-cell:filled:selected > .check-box-table-cell > .check-box > .box",
                background_color(derive(ACCENT, 0.4), BACKGROUND))
        };
    }
}
