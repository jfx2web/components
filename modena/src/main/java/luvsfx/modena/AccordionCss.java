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
import static luvsfx.modena.CommonBox.*;

import luvsfx.*;

/** Accordion: div.accordion > div.titled-pane, the first also .first-titled-pane. Needs TitledPaneCss. */
public final class AccordionCss {
    private AccordionCss() {}

    public static Rule[] rules() {
        var inSplit = ".split-pane > * > .accordion > ";
        return new Rule[] {
            rule(".accordion", only_web("display", "flex"), only_web("flex-direction", "column")),
            rule(".accordion > .titled-pane > .title", TitledPaneCss.header(),
                background_insets(box(-1, 0, 0, 0), box(0, 1, 1, 1), box(1, 2, 2, 2)), background_radius(0, 0, 0)),
            rule(".accordion > .first-titled-pane > .title", background_insets(0, 1, 2)),
            disabled(".accordion:disabled > .titled-pane > .title"),
            rule(inSplit + ".titled-pane > .content", only_fx("-fx-border-color", "null"), only_fx("-fx-border-insets", "0"), only_web("border", "0"),
                only_web("margin-top", "0")),
            rule(inSplit + ".titled-pane > .title", background_insets(box(0), box(1, 0, 1, 0), box(2, 1, 2, 1))),
            rule(inSplit + ".first-titled-pane > .title", background_insets(box(0), box(0, 0, 1, 0), box(1, 1, 2, 1))),
            rule(inSplit + ".titled-pane:collapsed > .title", background_insets(box(0), box(1, 0, 0, 0), box(2, 1, 1, 1))),
            rule(inSplit + ".first-titled-pane:collapsed > .title", background_insets(box(0), box(0), box(1)))
        };
    }
}
