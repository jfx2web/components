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
import static jfx2web.modena.CommonBox.*;

import jfx2web.css.*;

/** Modena's "box like things" and what its combinations do to them, shared by the modules of the controls concerned. */
final class CommonBox {
    private CommonBox() {}

    /** A padding in pixels, or any other text both sides read alike. */
    static Decl pad(String value) { return both("-fx-padding", "padding", value); }

    /** No background at all: -fx-background-color: null. */
    static Decl[] none() { return new Decl[] {only_fx("-fx-background-color", "null"), only_web("background", "none"), only_web("box-shadow", "none")}; }

    static Rule[] boxed(String selector, Look fill) {
        return new Rule[] {
            rule(selector, background_color(BOX_BORDER, fill), background_insets(0, 1), pad("1px"), only_web("box-sizing", "border-box")),
            rule(selector + ":focused", background_color(FAINT_FOCUS_COLOR, FOCUS_COLOR, fill), background_insets(-1.4, -0.3, 1), background_radius(2, 0, 0))
        };
    }

    /** Inside a tab pane, split pane or titled pane the control loses its own border. */
    static Rule[] nested(String child) {
        var bare = none();
        return new Rule[] {
            rule(".tab-pane > * > " + child + ", .split-pane > * > " + child, background_insets(0, 0), pad("0"), only_web("box-shadow", "none")),
            rule(".tab-pane.floating > * > " + child, background_insets(0, 0), pad("-1"), only_web("box-shadow", "none")),
            rule(".titled-pane > .content > " + child, bare[0], bare[1], bare[2], background_insets(0, 0), pad("0"))
        };
    }

    static Rule[] all(Rule[]... parts) {
        var all = new Rule[0];
        for (var part : parts) all = join(all, part);
        return all;
    }

    /** The rule with further properties, which must stay in it: layers drawn over its background. */
    static Rule and(Rule r, Decl... more) {
        var all = java.util.Arrays.copyOf(r.decls(), r.decls().length + more.length);
        System.arraycopy(more, 0, all, r.decls().length, more.length);
        return new Rule(r.selector(), r.webForm(), all);
    }
}
