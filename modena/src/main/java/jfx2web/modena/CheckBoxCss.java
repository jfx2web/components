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

public final class CheckBoxCss {
    private CheckBoxCss() {}

    static final String TICK = "M-0.25,6.083c0.843-0.758,4.583,4.833,5.75,4.833S14.5-1.5,15.917-0.917c1.292,0.532-8.75,17.083-10.5,17.083C3,16.167-1.083,6.833-0.25,6.083z";

    public static Rule[] rules() {
        return join(raised(".check-box > .box", ".check-box:hover > .box", ".check-box:armed .box", ".check-box:focused > .box"),
            disabled(".check-box:disabled"),
            rule(".check-box:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", TEXT_BASE_COLOR.fx())),
            rule(".check-box:selected > .box > .mark, .check-box:indeterminate  > .box > .mark",
                background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR),
                background_insets(box(1, 0, -1, 0), box(0))),
            rule(".check-box",
                only_fx("-fx-label-padding", "0.0em 0.0em 0.0em 0.416667em"),
                text_fill(TEXT_BACKGROUND_COLOR),
                only_web("display", "inline-flex"), only_web("vertical-align", "middle"), only_web("align-items", "center"), only_web("position", "relative"), only_web("column-gap", "0.416667em")),
            rule(".check-box > .text", only_web("position", "relative"), only_web("top", "1px")),
            rule(".check-box > .box",
                only_fx("-fx-background-radius", "3, 2, 1"), on_web(only_web("border-radius", "3px")),
                padding(0.166667, 0.166667, 0.25, 0.25)),
            rule(".check-box > .box > .mark",
                only_fx("-fx-background-color", "null"),
                padding(0.416667, 0.416667, 0.5, 0.5),
                shape(TICK, -0.360249, -0.936907, 16.391641, 17.102907),
                only_web("display", "block")),
            rule(".check-box:indeterminate > .box", padding(0)),
            rule(".check-box:indeterminate  > .box > .mark",
                shape("M0,0H10V2H0Z", 0, 0, 10, 2),
                only_fx("-fx-scale-shape", "false"),
                padding(0.666667),
                only_web("mask-size", "10px 2px")));
    }
}
