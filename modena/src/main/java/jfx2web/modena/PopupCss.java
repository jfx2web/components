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

/** What every popup shares: the browser's own popover look taken away, and modena's popup surface and shadow. */
final class PopupCss {
    private PopupCss() {}

    static Rule bare(String selector) {
        return rule(null, selector, only_web("border", "0"), only_web("margin", "0"), only_web("padding", "0"), only_web("background", "none"),
            only_web("overflow", "visible"), only_web("color", "inherit"), only_web("outline", "none"));
    }

    /** The grey edge around the inner background. */
    static Decl surface() {
        return background_color(gradient("to bottom", derive(COLOR, -0.17), derive(COLOR, -0.30)), CONTROL_INNER_BACKGROUND);
    }

    static Decl[] shadow() {
        return new Decl[] {only_fx("-fx-effect", "dropshadow( gaussian , rgba(0,0,0,0.2) , 12, 0.0 , 0 , 8 )"),
            only_web("filter", "drop-shadow(0 8px 6px rgba(0, 0, 0, 0.2))")};
    }
}
