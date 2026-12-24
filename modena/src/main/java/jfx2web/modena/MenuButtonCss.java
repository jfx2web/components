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

/** Menu button: button.menu-button > (span.label, span.arrow-button > span.arrow); the split one is a div of those two parts. */
public final class MenuButtonCss {
    private MenuButtonCss() {}

    static final String RIGHT = "M 0 -3.5 v 7 l 4 -3.5 z";

    public static Rule[] rules() {
        var split = ".split-menu-button";
        var arrows = ".menu-button > .arrow-button > .arrow, .split-menu-button > .arrow-button > .arrow";
        var upright = ".menu-button:openvertically > .arrow-button > .arrow, .split-menu-button:openvertically > .arrow-button > .arrow";
        var part = new Decl[] {only_web("display", "flex"), only_web("align-items", "center")};
        return join(raised(".menu-button", ".menu-button:hover", ".menu-button:armed", ".menu-button:focused"),
            rule(".menu-button > .label", only_fx("-fx-alignment", "CENTER_LEFT")),
            rule(".menu-button", pad("0"), only_web("border", "0"), only_web("font", "inherit"), only_web("line-height", "1.25"), only_web("outline", "none"),
                only_web("display", "inline-flex"), only_web("align-items", "center"), only_web("white-space", "nowrap")),
            rule(".menu-button > .label", padding(0.333333, 0.666667, 0.333333, 0.666667), text_fill(TEXT_BASE_COLOR), part[0], part[1]),
            rule(".menu-button > .arrow-button", pad("0.5em 0.667em 0.5em 0.0em"), part[0], part[1]),
            rule(arrows, background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)), pad("0.25em"),
                shape(RIGHT, 0, -3.5, 4, 7), only_web("display", "block")),
            rule(upright, background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)),
                pad("0.166667em 0.333333em 0.166667em 0.333333em"), shape(ChoiceBoxCss.ARROW, 0, 0, 7, 4)),
            rule(split, background_color(SHADOW_HIGHLIGHT_COLOR, OUTER_BORDER), background_insets(box(0, 0, -1, 0), box(0)), background_radius(3, 3), pad("0"),
                only_web("display", "inline-flex"), only_web("outline", "none"), only_web("cursor", "default"), only_web("line-height", "1.25"),
                only_web("white-space", "nowrap")),
            rule(split + " > .label", text_fill(TEXT_BASE_COLOR), background_color(INNER_BORDER, BODY_COLOR),
                background_insets(box(1, 0, 1, 1), box(2, 1, 2, 2)), background_radius(box(2, 0, 0, 2), box(1, 0, 0, 1)),
                padding(0.333333, 0.667, 0.333333, 0.667), part[0], part[1]),
            rule(split + " > .arrow-button", background_color(INNER_BORDER, BODY_COLOR), background_insets(1, 2),
                background_radius(box(0, 2, 2, 0), box(0, 1, 1, 0)), pad("0.5em 0.667em 0.5em 0.667em"), part[0], part[1]),
            rule(split + " > .label:hover, " + split + " > .arrow-button:hover", color(HOVER_BASE)),
            rule(split + ":armed > .label, " + split + " > .arrow-button:pressed, " + split + ":showing > .arrow-button", color(PRESSED_BASE)),
            rule(split + ":focused", background_color(FOCUS_COLOR), background_insets(-0.2), background_radius(3)),
            rule(split + ":focused > .label", background_color(INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
                background_insets(box(1, 0, 1, 1), box(2, 1, 2, 2), box(-1.4, 0, -1.4, -1.4), box(2.6, 1.6, 2.6, 2.6)),
                background_radius(box(2, 0, 0, 2), box(1, 0, 0, 1), box(4, 0, 0, 4), box(0))),
            rule(split + ":focused > .arrow-button", background_color(INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
                background_insets(1, 2, -1.4, 2.6), background_radius(box(0, 2, 2, 0), box(0, 1, 1, 0), box(0, 4, 4, 0), box(0))),
            rule(".menu-button:show-mnemonics > .mnemonic-underline, .split-menu-button:show-mnemonics > .mnemonic-underline",
                only_fx("-fx-stroke", "-fx-text-base-color")),
            rule(".menu-button:showing > .label:show-mnemonics > .mnemonic-underline, .menu-button:hover > .label:show-mnemonics > .mnemonic-underline, "
                + ".menu-button:focused > .label:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", "-fx-focused-text-base-color")),
            disabled(".menu-button:disabled"),
            disabled(".split-menu-button:disabled"));
    }
}
