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

/** Scroll pane: div.scroll-pane > div.viewport > content; the viewport scrolls with the browser's bars. */
public final class ScrollPaneCss {
    private ScrollPaneCss() {}

    public static Rule[] rules() {
        var v = ".scroll-pane > .viewport";
        var flush = ".scroll-pane.edge-to-edge > .scroll-bar, .tab-pane > * > .scroll-pane > .scroll-bar, .titled-pane > .content > .scroll-pane > .scroll-bar";
        var flushWeb = ".scroll-pane.edge-to-edge > .viewport::-webkit-scrollbar, .tab-pane > * > .scroll-pane > .viewport::-webkit-scrollbar, "
            + ".titled-pane > .content > .scroll-pane > .viewport::-webkit-scrollbar";
        return all(boxed(".scroll-pane", BACKGROUND), new Rule[] {
            rule(".scroll-pane", only_web("display", "flex")),
            rule(v, background_color(BACKGROUND), only_web("overflow", "auto"), only_web("flex", "1"), only_web("min-width", "0"), only_web("min-height", "0"))
        }, ScrollBarCss.web(v), new Rule[] {
            rule(".scroll-pane > .scroll-bar:horizontal", v + "::-webkit-scrollbar:horizontal",
                ScrollBarCss.track("to bottom"), background_insets(box(0, 1, 1, 1), box(1)), pad("0 1 0 1")),
            rule(".scroll-pane > .scroll-bar:horizontal > .increment-button, .scroll-pane > .scroll-bar:horizontal > .decrement-button",
                pad("0.166667em 0.25em 0.25em 0.25em")),
            rule(".scroll-pane > .scroll-bar:vertical > .increment-button, .scroll-pane > .scroll-bar:vertical > .decrement-button",
                pad("0.25em 0.25em 0.25em 0.166667em")),
            rule(".scroll-pane > .scroll-bar:vertical", v + "::-webkit-scrollbar:vertical",
                ScrollBarCss.track("to right"), background_insets(box(1, 1, 1, 0), box(1)), pad("1 0 1 0")),
            rule(".scroll-pane > .corner", v + "::-webkit-scrollbar-corner",
                background_color(derive(BASE, -0.01)), background_insets(box(0, 1, 1, 0))),
            rule(".scroll-pane.edge-to-edge, .tab-pane > * > .scroll-pane", background_color(BACKGROUND), background_insets(0), pad("0"), only_web("box-shadow", "none")),
            rule(flush, flushWeb, background_insets(0), pad("0")),
            rule(".scroll-pane.edge-to-edge > .scroll-bar > .increment-button, .scroll-pane.edge-to-edge > .scroll-bar > .decrement-button, "
                + ".tab-pane > * > .scroll-pane > .scroll-bar > .increment-button, .tab-pane > * > .scroll-pane > .scroll-bar > .decrement-button, "
                + ".titled-pane > .content > .scroll-pane > .scroll-bar > .increment-button, .titled-pane > .content > .scroll-pane > .scroll-bar > .decrement-button",
                padding(0.25)),
            rule(".tab-pane > * > .scroll-pane > .corner", background_insets(0)),
            disabled(".scroll-pane:disabled"),
            // the scroll pane inside a text area keeps the text area's look
            rule(".text-area > .scroll-pane", only_fx("-fx-background-color", "null")),
            rule(".text-area > .scroll-pane > .scroll-bar:horizontal", only_fx("-fx-background-radius", "0 0 2 2")),
            rule(".text-area > .scroll-pane > .scroll-bar:vertical", only_fx("-fx-background-radius", "0 2 2 0")),
            rule(".text-area > .scroll-pane > .corner", only_fx("-fx-background-radius", "0 0 2 0"))
        }, nested(".scroll-pane"));
    }
}
