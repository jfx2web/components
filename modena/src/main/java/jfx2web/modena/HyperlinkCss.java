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

public final class HyperlinkCss {
    private HyperlinkCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            disabled(".hyperlink:disabled"),
            rule(".hyperlink:show-mnemonics > .mnemonic-underline", only_fx("-fx-stroke", "-fx-text-fill")),
            rule(".hyperlink",
                padding(0.166667, 0.25, 0.166667, 0.25),
                only_fx("-fx-cursor", "hand"), only_web("cursor", "pointer"),
                only_fx("-fx-content-display", "LEFT"),
                only_fx("-fx-border-color", "transparent"), only_fx("-fx-border-width", "1px"),
                only_web("vertical-align", "middle"), on_web(only_web("border", "1px solid transparent")), only_web("background", "none"), only_web("font", "inherit"), only_web("outline", "none")),
            rule(".hyperlink, .hyperlink:hover, .hyperlink:hover:visited", text_fill(ACCENT)),
            rule(".hyperlink:armed, .hyperlink:visited, .hyperlink:hover:armed", text_fill(TEXT_BACKGROUND_COLOR)),
            rule(".hyperlink:hover, .hyperlink:visited, .hyperlink:hover:visited", only_fx("-fx-underline", "true"), on_web(only_web("text-decoration", "underline"))),
            rule(".hyperlink:visited:armed", only_fx("-fx-underline", "false"), on_web(only_web("text-decoration", "none"))),
            rule(".hyperlink:focused",
                only_fx("-fx-border-color", FOCUS_COLOR.fx()), only_fx("-fx-border-style", "segments(0.166667em, 0.166667em)"), only_fx("-fx-border-width", "1px"),
                on_web(paint("-fx-border-color", "border-color", FOCUS_COLOR)), on_web(only_web("border-style", "dashed"))),
            rule(".cell:selected .hyperlink, .cell:selected .hyperlink:hover, .cell:selected .hyperlink:hover:visited", text_fill(TEXT_BACKGROUND_COLOR))
        };
    }
}
