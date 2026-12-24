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

public final class LabelCss {
    private LabelCss() {}

    public static Rule[] rules() { return new Rule[] {rule(".label", text_fill(TEXT_BACKGROUND_COLOR)), disabled(".label:disabled")}; }
}
