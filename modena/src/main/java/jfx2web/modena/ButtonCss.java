/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;
import static jfx2web.css.Look.*;
import static jfx2web.css.Rule.rule;
import static jfx2web.modena.Common.*;

import jfx2web.css.Rule;

public final class ButtonCss {
    private ButtonCss() {}

    public static Rule[] rules() {
        return join(raised(".button", ".button:hover", ".button:armed", ".button:focused"),
            rule(".button", only_web("border", "0"), only_web("font", "inherit"), only_web("outline", "none"), only_web("min-height", "fit-content")),
            rule(".button:default", base(DEFAULT_BUTTON)),
            rule(".button:default:hover", color(HOVER_BASE, DEFAULT_BUTTON)),
            rule(".button:default:armed", color(PRESSED_BASE, DEFAULT_BUTTON)),
            disabled(".button:disabled"));
    }
}
