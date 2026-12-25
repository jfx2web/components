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

import jfx2web.css.Rule;

public final class RadioButtonCss {
    private RadioButtonCss() {}

    public static Rule[] rules() {
        return join(raised(".radio-button > .radio", ".radio-button:hover > .radio", ".radio-button:armed > .radio", ".radio-button:focused > .radio"),
            disabled(".radio-button:disabled"),
            rule(".radio-button:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", TEXT_BASE_COLOR.fx())),
            rule(".radio-button:selected > .radio > .dot",
                background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR),
                background_insets(box(1, 0, -1, 0), box(0))),
            rule(".radio-button",
                only_fx("-fx-label-padding", "0.0em 0.0em 0.0em 0.416667em"),
                text_fill(TEXT_BACKGROUND_COLOR),
                only_web("display", "inline-flex"), only_web("vertical-align", "middle"), only_web("align-items", "center"), only_web("position", "relative"), only_web("column-gap", "0.416667em")),
            rule(".radio-button > .text", only_web("position", "relative"), only_web("top", "1px")),
            rule(".radio-button > .radio, .radio-button:focused > .radio",
                only_fx("-fx-background-radius", "1.0em"), on_web(only_web("border-radius", "50%")),
                padding(0.333333),
                on_web(only_web("padding", "1px")), on_web(only_web("border", "1px solid transparent"))),
            rule(".radio-button > .radio > .dot",
                background_color(TRANSPARENT),
                only_fx("-fx-background-radius", "1.0em"), on_web(only_web("border-radius", "50%")),
                padding(0.333333),
                only_web("display", "block"), on_web(only_web("margin", "calc(0.333333em - 2px)"))),
            // web: the layers are round (border and padding stand for JavaFX's insets 1 and 2), so the shadows are given again
            rule(".radio-button > .radio", round("content-box, padding-box, border-box, border-box")),
            rule(".radio-button:focused > .radio", round("content-box, border-box, content-box, padding-box, border-box")),
            rule(".radio-button > span.radio", only_web("box-shadow", "0 1px 0 var(--fx-shadow-highlight-color)")),
            rule(".radio-button:focused > span.radio", only_web("box-shadow", ROUND_FOCUS)));
    }
}
