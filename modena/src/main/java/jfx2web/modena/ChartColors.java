/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import static jfx2web.css.Fx.*;

import jfx2web.css.Paint;
import jfx2web.css.Rgba;

/** Modena's eight chart colours. JavaFX looks them up by name, so an app may set its own; the web has modena's. */
final class ChartColors {
    private ChartColors() {}

    static final String[] HEX = {"#f3622d", "#fba71b", "#57b757", "#41a9c9", "#4258c9", "#9a42c8", "#c84164", "#888888"};

    static Rgba rgba(int i) { return hex(HEX[i]); }
    static Paint color(int i) { return named("CHART_COLOR_" + (i + 1), rgba(i)); }

    /** The colour at 20 or 70 percent opacity, as modena's CHART_COLOR_n_TRANS_20 and _70. */
    static Paint trans(int i, int percent) { return named("CHART_COLOR_" + (i + 1) + "_TRANS_" + percent, faded(i, percent)); }

    static Rgba faded(int i, int percent) { return hex(HEX[i] + (percent == 20 ? "33" : "b3")); }
}
