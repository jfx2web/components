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

/** Tooltip: div.tooltip > (span.graphic, span.text). */
public final class TooltipCss {
    private TooltipCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            PopupCss.bare(".tooltip"),
            rule(".tooltip", only_fx("-fx-background", "rgba(30,30,30)"), text_fill(hex("#ffffff")),
                background_color(new Rgba(30 / 255.0, 30 / 255.0, 30 / 255.0, 0.8)), background_radius(6), background_insets(0),
                pad("0.667em 0.75em 0.667em 0.75em"), only_fx("-fx-effect", "dropshadow( three-pass-box , rgba(0,0,0,0.5) , 10, 0.0 , 0 , 3 )"),
                both("-fx-font-size", "font-size", "0.85em"), only_web("filter", "drop-shadow(0 3px 5px rgba(0, 0, 0, 0.5))"),
                on_web(only_web("color", "#fff")), only_web("pointer-events", "none"), only_web("display", "flex"), only_web("gap", "0.333333em"),
                only_web("white-space", "pre"), only_web("width", "max-content"))
        };
    }
}
