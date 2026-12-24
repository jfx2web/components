/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package luvsfx.modena;

import static luvsfx.Fx.*;
import static luvsfx.Look.*;
import static luvsfx.Rule.rule;
import static luvsfx.modena.Common.*;

import luvsfx.Rule;

/** Text field, password field and what a text area shares with them. */
public final class TextInputCss {
    private TextInputCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(".text-input",
                text_fill(TEXT_INNER_COLOR),
                highlight_fill(derive(CONTROL_INNER_BACKGROUND, -0.2)),
                highlight_text_fill(TEXT_INNER_COLOR),
                prompt_text_fill(derive(CONTROL_INNER_BACKGROUND, -0.3)),
                background_color(gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER), inside()),
                background_insets(0, 1),
                background_radius(3, 2),
                cursor("text"),
                padding(0.333333, 0.583, 0.333333, 0.583),
                only_web("border", "0"), only_web("font", "inherit"), only_web("outline", "none")),
            rule(".text-input:focused",
                highlight_fill(ACCENT),
                highlight_text_fill(LIGHT_TEXT_COLOR),
                background_color(FOCUS_COLOR, CONTROL_INNER_BACKGROUND, FAINT_FOCUS_COLOR, inside()),
                background_insets(-0.2, 1, -1.4, 3),
                background_radius(3, 2, 4, 0),
                prompt_text_fill(TRANSPARENT)),
            // twelve columns, JavaFX's default prefColumnCount
            rule(".text-field", only_web("width", "12.42em"), only_web("box-sizing", "border-box")),
            disabled(".text-input:disabled")
        };
    }

    /** White, with the shadow of the upper edge. */
    static luvsfx.Paint inside() { return gradient("5px", derive(CONTROL_INNER_BACKGROUND, -0.09), CONTROL_INNER_BACKGROUND); }
}
