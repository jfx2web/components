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

/** Titled pane: div.titled-pane > button.title > (arrow-button > arrow, graphic, text), then div.content. */
public final class TitledPaneCss {
    private TitledPaneCss() {}

    public static Rule[] rules() {
        var title = ".titled-pane > .title";
        var button = title + " > .arrow-button";
        var content = ".titled-pane > .content";
        return new Rule[] {
            rule(".titled-pane", text_fill(TEXT_BASE_COLOR), only_web("display", "flex"), only_web("flex-direction", "column")),
            rule(".titled-pane:focused", color(BASE)),
            rule(title, header(), background_insets(0, 1, 2), background_radius(box(3, 3, 0, 0), box(2, 2, 0, 0), box(1, 1, 0, 0)),
                padding(0.3333, 0.75, 0.3333, 0.75), only_web("display", "flex"), only_web("align-items", "center"), only_web("gap", "0"),
                only_web("border", "0"), only_web("font", "inherit"), only_web("color", "inherit"), only_web("text-align", "left"),
                only_web("outline", "none")),
            rule(".titled-pane:focused > .title > .arrow-button > .arrow", background_color(FOCUS_COLOR, MARK_COLOR), background_insets(-1, 0),
                only_fx("-fx-effect", "dropshadow(two-pass-box , -fx-focus-color, 5, 0.2 , 0, 0)")),
            rule(null, ".titled-pane:focus-within > .title > .arrow-button",
                only_web("filter", "drop-shadow(0 0 1px var(--fx-focus-color)) drop-shadow(0 0 2px var(--fx-focus-color))")),
            rule(button, only_fx("-fx-background-color", "null"), only_fx("-fx-background-insets", "0"), only_fx("-fx-background-radius", "0"),
                padding(0, 0.583, 0, 0), only_web("filter", "drop-shadow(0 1px 0 var(--fx-mark-highlight-color))")),
            rule(button + " > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(1, 0, -1, 0), box(0)),
                padding(0.25, 0.3125, 0.25, 0.3125), shape("M 0 0 h 7 l -3.5 4 z", 0, 0, 7, 4), on_web(only_web("padding", "0.25em 0.333333em"))),
            rule(null, ".titled-pane[data-fx~=\"collapsed\"] > .title > .arrow-button > .arrow", only_web("transform", "rotate(-90deg)")),
            rule(title + ":hover", color(HOVER_BASE)),
            rule(content, only_web("border-style", "solid"), only_web("border-width", "1px"), border_color(BOX_BORDER),
                only_fx("-fx-border-insets", "-1 0 0 0"), only_web("margin-top", "-1px"),
                background_color(gradient("5px", derive(BACKGROUND, -0.06), BACKGROUND)), only_web("display", "grid"), only_web("place-items", "center")),
            rule(null, ".titled-pane[data-fx~=\"collapsed\"] > .content", only_web("display", "none")),
            rule(".titled-pane:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", "-fx-text-base-color")),
            disabled(".titled-pane:disabled > .title")
        };
    }

    static Decl header() {
        return background_color(gradient("to bottom", stop(derive(COLOR, -0.15), 0.95), stop(derive(COLOR, -0.25), 1)), INNER_BORDER, BODY_COLOR);
    }
}
