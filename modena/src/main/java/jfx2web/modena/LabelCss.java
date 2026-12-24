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

public final class LabelCss {
    private LabelCss() {}

    public static Rule[] rules() { return new Rule[] {rule(".label", text_fill(TEXT_BACKGROUND_COLOR)), disabled(".label:disabled")}; }
}
