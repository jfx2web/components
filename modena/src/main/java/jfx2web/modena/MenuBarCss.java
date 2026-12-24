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

/** Menu bar: div.menu-bar > div.container > button.menu-button.menu > (span.label, span.arrow-button > span.arrow). */
public final class MenuBarCss {
    private MenuBarCss() {}

    public static Rule[] rules() {
        var button = ".menu-bar > .container > .menu-button";
        var lit = button + ":hover, " + button + ":focused, " + button + ":showing";
        var litText = button + ":hover > .label, " + button + ":focused > .label, " + button + ":showing  > .label";
        return new Rule[] {
            rule(".menu-bar", padding(0, 0.666667, 0, 0.666667), only_fx("-fx-spacing", "0.166667em"),
                background_color(gradient("to bottom", stop(derive(BASE, 0.75), 0), stop(OUTER_BORDER, 0.9)),
                    gradient("to bottom", stop(derive(BASE, 0.469), 0.02), stop(derive(BASE, -0.021), 0.95))),
                background_insets(box(0), box(1, 0, 1, 0)), background_radius(0, 0)),
            rule(null, ".menu-bar > .container", only_web("display", "flex"), only_web("gap", "0.166667em")),
            rule(button, background_radius(0), background_color(TRANSPARENT), background_insets(0), only_web("border", "0"), only_web("font", "inherit"),
                only_web("outline", "none"), only_web("display", "flex"), only_web("align-items", "center"), only_web("cursor", "default"),
                only_web("padding", "0.333333em 0.666667em"), only_web("white-space", "nowrap")),
            rule(button + " > .label", pad("0"), only_web("display", "flex"), only_web("align-items", "center")),
            rule(button + " > .arrow-button > .arrow", pad("0.167em 0 0.250em 0"), background_color(TRANSPARENT), only_fx("-fx-shape", "null"),
                only_web("mask-image", "none"), only_web("display", "block")),
            rule(".menu-bar > .container > .menu > .arrow-button", pad("0.500em 0 0.500em 0")),
            rule(lit, background(SELECTION_BAR), background_color(BACKGROUND), only_web("box-shadow", "none")),
            rule(litText, text_fill(TEXT_BACKGROUND_COLOR)),
            rule(".menu-bar:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", "-fx-text-base-color"))
        };
    }
}
