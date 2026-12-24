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

/** Tool bar: div.tool-bar > div.container > items. */
public final class ToolBarCss {
    private ToolBarCss() {}

    static final String MORE = "M337.273,297.622l-0.016,1.069l2.724,2.639l-2.723,2.628l0.015,1.048h0.881l3.81-3.685l-3.788-3.699H337.273z "
        + "M343.783,297.622h-0.902l-0.015,1.069l2.724,2.639l-2.724,2.628l0.015,1.048h0.882l3.809-3.685L343.783,297.622z";

    /** modena's TOP-COLOR, looked up by JavaFX and worked out for the web, lightened by {@code by}: 0 or 0.25. */
    record TopColor(double by) implements Paint {
        @Override public String fx() { return by == 0 ? "TOP-COLOR" : "derive(TOP-COLOR, " + Math.round(by * 100) + "%)"; }

        @Override public String web(Palette p) {
            // the variables are there where a stylesheet of the app gives the bar an -fx-base of its own
            return "var(--fx-top-color" + (by == 0 ? "" : "-light") + ", " + p.top(by).css() + ")";
        }

        @Override public boolean gradient() { return false; }
    }

    public static Rule[] rules() {
        var bar = ".tool-bar";
        var more = ".tool-bar-overflow-button";
        var lower = gradient("to bottom", stop(new TopColor(0), 0.02), stop(derive(BASE, -0.021), 0.95));
        return new Rule[] {
            rule(bar + ":vertical",
                background_color(OUTER_BORDER, gradient("to right", stop(derive(BASE, 0), 0), stop(derive(BASE, 0.1), 0.5), stop(derive(BASE, 0), 1))),
                background_insets(box(0), box(0, 0, 0, 1)), padding(0.5, 0.416667, 0.5, 0.416667),
                only_fx("-fx-spacing", "0.333em"), only_fx("-fx-alignment", "TOP_LEFT")),
            rule(bar, only_fx("TOP-COLOR", "ladder(-fx-base, derive(-fx-base,0%) 0%, derive(-fx-base,46%) 100%)"),
                background_color(gradient("to bottom", stop(new TopColor(0.25), 0), stop(OUTER_BORDER, 0.9)), lower),
                background_insets(box(0), box(1, 0, 1, 0)), padding(0.416667, 0.5, 0.416667, 0.5),
                only_fx("-fx-spacing", "0.333em"), only_fx("-fx-alignment", "CENTER_LEFT")),
            rule(null, ".tool-bar > .container", only_web("display", "flex"), only_web("align-items", "center"), only_web("gap", "4px")),
            rule(null, ".tool-bar[data-fx~=\"vertical\"] > .container", only_web("flex-direction", "column"), only_web("align-items", "flex-start")),
            rule(bar + ":vertical.right", background_insets(box(0), box(0, 1, 0, 0))),
            rule(bar + ".bottom", background_color(OUTER_BORDER, new TopColor(0.25), lower),
                background_insets(box(0), box(1, 0, 0, 0), box(2, 0, 0, 0))),
            rule(".tool-bar > .container > .separator", only_fx("-fx-orientation", "vertical")),
            rule(".tool-bar:vertical > .container > .separator", only_fx("-fx-orientation", "horizontal")),
            rule(more, pad("0 0.75em 0 0")),
            rule(".tool-bar:vertical > .tool-bar-overflow-button", pad("0 0 0.75em 0")),
            rule(more + " > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(1, 0, -1, 0), box(0)),
                padding(0.666667, 0.916667, 0, 0), shape(MORE, 337.257, 297.622, 10.317, 7.384)),
            rule(more + ":focused > .arrow", background_color(MARK_HIGHLIGHT_COLOR, derive(ACCENT, -0.15)), background_insets(box(1, 0, -1, 0), box(0))),
            rule(more + ":hover > .arrow", background_color(MARK_HIGHLIGHT_COLOR, derive(HOVER_BASE, -0.35)), background_insets(box(1, 0, -1, 0), box(0)))
        };
    }
}
