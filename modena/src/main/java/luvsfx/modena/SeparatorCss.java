/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package luvsfx.modena;

import static luvsfx.Box.box;
import static luvsfx.Fx.*;
import static luvsfx.Look.*;
import static luvsfx.Rule.rule;
import static luvsfx.modena.Common.*;

import luvsfx.Rule;

/** The line is a JavaFX border in two layers; on the web, the element's own borders. */
public final class SeparatorCss {
    private SeparatorCss() {}

    public static Rule[] rules() {
        var dark = TEXT_BOX_BORDER.fx();
        var light = SHADOW_HIGHLIGHT_COLOR.fx();
        return new Rule[] {
            rule(".separator:horizontal .line",
                only_fx("-fx-border-color", dark + " transparent transparent transparent, " + light + " transparent transparent transparent"),
                only_fx("-fx-border-insets", "0, 1 0 0 0"),
                only_web("border-top", "1px solid var(--fx-text-box-border)"), only_web("border-bottom", "1px solid var(--fx-shadow-highlight-color)")),
            rule(".separator:vertical .line",
                only_fx("-fx-border-color", "transparent transparent transparent " + light + ", transparent transparent transparent " + dark),
                only_fx("-fx-border-width", "3, 1"),
                only_fx("-fx-border-insets", "0, 0 0 0 1"),
                only_web("width", "1px"), only_web("border-left", "1px solid var(--fx-shadow-highlight-color)"),
                only_web("border-right", "1px solid var(--fx-shadow-highlight-color)"), on_web(paint("-fx-background-color", "background-color", TEXT_BOX_BORDER)), only_web("background-clip", "padding-box")),
            rule(".separator", only_web("display", "flex"), only_web("justify-content", "center"), only_web("align-items", "center")),
            rule(".separator:horizontal > .line", only_web("width", "100%")),
            rule(".separator:vertical > .line", only_web("align-self", "stretch"))
        };
    }
}
