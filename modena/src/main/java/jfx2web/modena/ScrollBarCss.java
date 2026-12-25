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

/**
 * The scroll bar. The web keeps the browser's own scrolling, so these are also written for the ::-webkit-scrollbar parts
 * (Chrome, Edge, Safari; Firefox shows its own bars).
 */
public final class ScrollBarCss {
    private ScrollBarCss() {}

    static final String LEFT = "M5.997,5.072L5.995,6.501l-2.998-4l2.998-4l0.002,1.43l-1.976,2.57L5.997,5.072z",
        RIGHT = "M2.998-0.07L3-1.499l2.998,4L3,6.501l-0.002-1.43l1.976-2.57L2.998-0.07z",
        UP = "M1.929,4L0.5,3.998L4.5,1l4,2.998L7.07,4L4.5,2.024L1.929,4z",
        DOWN = "M7.071,1L8.5,1.002L4.5,4l-4-2.998L1.93,1L4.5,2.976L7.071,1z";

    public static Rule[] rules() {
        var buttons = ".scroll-bar > .increment-button, .scroll-bar > .decrement-button";
        var arrows = ".scroll-bar > .increment-button > .increment-arrow, .scroll-bar > .decrement-button > .decrement-arrow";
        return new Rule[] {
            rule(".scroll-bar:horizontal", track("to bottom"), background_insets(box(0), box(1, 0, 1, 0))),
            rule(".scroll-bar:vertical", track("to right"), background_insets(box(0), box(0, 1, 0, 1))),
            rule(".scroll-bar:focused", focused("to bottom"), background_insets(-0.2, 1, -1.4, 2.6)),
            rule(".scroll-bar:vertical:focused", focused("to right")),
            rule(".scroll-bar > .thumb", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(2, 3, 4), background_radius(3, 2, 1)),
            rule(".scroll-bar:vertical > .thumb", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR_TO_RIGHT)),
            rule(buttons, background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), only_fx("-fx-color", "transparent"), padding(0.25)),
            rule(".scroll-bar > .thumb:hover, .scroll-bar > .increment-button:hover, .scroll-bar > .decrement-button:hover", color(HOVER_BASE)),
            rule(".scroll-bar > .thumb:pressed, .scroll-bar > .increment-button:pressed, .scroll-bar > .decrement-button:pressed", color(PRESSED_BASE)),
            rule(".scroll-bar:horizontal > .increment-button, .scroll-bar:horizontal > .decrement-button",
                background_insets(box(2, 1, 2, 1), box(3, 2, 3, 2), box(4, 3, 4, 3))),
            rule(".scroll-bar:vertical > .increment-button, .scroll-bar:vertical > .decrement-button",
                background_insets(box(1, 2, 1, 2), box(2, 3, 2, 3), box(3, 4, 3, 4))),
            rule(arrows, background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.45))),
            rule(".scroll-bar > .increment-button:hover > .increment-arrow, .scroll-bar > .decrement-button:hover > .decrement-arrow",
                background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.5))),
            rule(".scroll-bar > .increment-button:pressed > .increment-arrow, .scroll-bar > .decrement-button:pressed > .decrement-arrow",
                background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.55))),
            arrow(".scroll-bar:horizontal > .decrement-button > .decrement-arrow", "0.333em 0.167em 0.333em 0.167em", shape(LEFT, 2.997, -1.499, 3, 8)),
            arrow(".scroll-bar:horizontal > .increment-button > .increment-arrow", "0.333em 0.167em 0.333em 0.167em", shape(RIGHT, 2.998, -1.499, 3, 8)),
            arrow(".scroll-bar:vertical > .decrement-button > .decrement-arrow", "0.167em 0.333em 0.167em 0.333em", shape(UP, 0.5, 1, 8, 3)),
            arrow(".scroll-bar:vertical > .increment-button > .increment-arrow", "0.167em 0.333em 0.167em 0.333em", shape(DOWN, 0.5, 1, 8, 3)),
            disabled(".scroll-bar:disabled")
        };
    }

    private static Rule arrow(String selector, String padding, Decl shape) {
        return rule(selector, pad(padding), shape, only_fx("-fx-effect", "dropshadow(two-pass-box , -fx-shadow-highlight-color, 1, 0.0 , 0, 1.4)"));
    }

    static Decl track(String to) {
        return background_color(derive(BOX_BORDER, 0.3), gradient(to, stop(derive(BASE, -0.03), 0), stop(derive(BASE, 0.05), 0.5), stop(derive(BASE, -0.03), 1)));
    }

    private static Decl focused(String to) {
        var body = gradient(to, stop(derive(BASE, -0.03), 0), stop(derive(BASE, 0.05), 0.5), stop(derive(BASE, -0.03), 1));
        return background_color(FOCUS_COLOR, body, FAINT_FOCUS_COLOR, body);
    }

    /** The browser's bars of one scrolling element, 13 px wide as in a scroll pane. */
    static Rule[] web(String s) {
        var bar = s + "::-webkit-scrollbar";
        var thumb = bar + "-thumb";
        var button = bar + "-button";
        return new Rule[] {
            web(bar, only_web("width", "13px"), only_web("height", "13px")),
            web(bar + ":horizontal", track("to bottom"), background_insets(box(0), box(1, 0, 1, 0))),
            web(bar + ":vertical", track("to right"), background_insets(box(0), box(0, 1, 0, 1))),
            web(thumb, on_web(only_web("border", "2px solid transparent")), on_web(only_web("background-clip", "padding-box")),
                background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(0, 1, 2), background_radius(5)),
            web(thumb + ":vertical", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR_TO_RIGHT), background_insets(0, 1, 2)),
            web(thumb + ":hover", color(HOVER_BASE)),
            web(thumb + ":active", color(PRESSED_BASE)),
            web(button + ":vertical:start:increment, " + button + ":vertical:end:decrement, " + button + ":horizontal:start:increment, "
                + button + ":horizontal:end:decrement", only_web("display", "none")),
            web(button + ":vertical", only_web("height", "10px")),
            web(button + ":horizontal", only_web("width", "10px")),
            drawn(button + ":vertical:decrement", UP, 0.5, 1, 8, 3, -0.45, 2, 3, "8px 4px"),
            drawn(button + ":vertical:increment", DOWN, 0.5, 1, 8, 3, -0.45, 2, 3, "8px 4px"),
            drawn(button + ":horizontal:decrement", LEFT, 2.997, -1.499, 3, 8, -0.45, 3, 2, "4px 8px"),
            drawn(button + ":horizontal:increment", RIGHT, 2.998, -1.499, 3, 8, -0.45, 4, 2, "4px 8px")
        };
    }

    /** An arrow and, one pixel below it, the highlight that JavaFX draws as a drop shadow. */
    private static Rule drawn(String selector, String path, double x, double y, double w, double h, double shade, int left, int top, String size) {
        return web(selector,
            web_image(path, x, y, w, h, SHADOW_HIGHLIGHT_COLOR, left + "px " + (top + 1) + "px", size),
            web_image(path, x, y, w, h, derive(BASE, shade), left + "px " + top + "px", size));
    }

    static Rule web(String selector, Decl... decls) { return new Rule(null, selector, decls); }
}
