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

/** Split pane: div.split-pane > div > item, with div.split-pane-divider between. */
public final class SplitPaneCss {
    private SplitPaneCss() {}

    public static Rule[] rules() {
        var item = ".split-pane > div:not(.split-pane-divider)";
        return all(boxed(".split-pane", BACKGROUND), new Rule[] {
            rule(".split-pane", only_web("display", "flex")),
            rule(".split-pane:vertical", only_web("flex-direction", "column")),
            rule(null, item, only_web("flex", "1 1 0"), only_web("min-width", "0"), only_web("min-height", "0"), only_web("overflow", "hidden")),
            rule(".split-pane > .split-pane-divider", pad("0 0.25em 0 0.25em"), only_web("flex", "none")),
            rule(".split-pane:horizontal > .split-pane-divider",
                background_color(BOX_BORDER, INNER_BORDER_HORIZONTAL), background_insets(box(0), box(0, 1, 0, 1)), only_web("cursor", "col-resize")),
            rule(".split-pane:vertical > .split-pane-divider",
                background_color(BOX_BORDER, INNER_BORDER), background_insets(box(0), box(1, 0, 1, 0)), only_web("padding", "0.25em 0"), only_web("cursor", "row-resize"))
        }, nested(".split-pane"));
    }
}
