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

/** What list, table and tree views share around their rows: modena's "List, Tree, Table COMMON" scroll bars. */
final class CellViewCss {
    private CellViewCss() {}

    static Rule[] scrollBars(String view) {
        var bars = view + " > .virtual-flow > ";
        var web = view + " > .virtual-flow";
        return all(ScrollBarCss.web(web), new Rule[] {
            rule(bars + ".scroll-bar:vertical", web + "::-webkit-scrollbar:vertical",
                ScrollBarCss.track("to right"), background_insets(box(0), box(0, 0, 0, 1)), pad("-1 -1 -1 0")),
            rule(bars + ".scroll-bar:horizontal", web + "::-webkit-scrollbar:horizontal",
                ScrollBarCss.track("to bottom"), background_insets(box(0), box(1, 0, 0, 0)), pad("0 -1 -1 -1")),
            rule(bars + ".corner", web + "::-webkit-scrollbar-corner", background_color(derive(BASE, -0.01)))
        });
    }
}
