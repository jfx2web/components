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

/** The browser's own input, invisible and laid over the control for the mouse, the keys and accessibility. Web only. */
public final class FxNativeCss {
    private FxNativeCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(".fx-native", only_web("position", "absolute"), only_web("inset", "0"), only_web("width", "100%"), only_web("height", "100%"),
                only_web("margin", "0"), only_web("opacity", "0"), only_web("z-index", "1"), only_web("cursor", "inherit"))
        };
    }
}
