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

/** Tab pane: div.tab-pane > div.tab-header-area > (background, headers-region > tab), then div.tab-content-area. */
public final class TabPaneCss {
    private TabPaneCss() {}

    static final String CROSS = "M 0,0 H1 L 4,3 7,0 H8 V1 L 5,4 8,7 V8 H7 L 4,5 1,8 H0 V7 L 3,4 0,1 Z";

    public static Rule[] rules() {
        var area = ".tab-pane > .tab-header-area";
        var tab = area + " > .headers-region > .tab";
        var close = tab + " > .tab-container > .tab-close-button";
        var down = area + " > .control-buttons-tab > .container > .tab-down-button";
        var behind = " > .tab-header-area > .tab-header-background";
        var bare = none();
        return new Rule[] {
            rule(".tab-pane", only_fx("-fx-tab-min-height", "1.8333em"), only_fx("-fx-tab-max-height", "1.8333em"),
                only_web("display", "flex"), only_web("flex-direction", "column")),
            rule(area, only_web("position", "relative")),
            rule(".tab-pane > .tab-content-area", only_web("flex", "1"), only_web("min-height", "0")),
            rule(area + " > .headers-region", only_web("display", "flex"), only_web("position", "relative")),
            rule(tab + " > .tab-container", only_web("display", "flex"), only_web("align-items", "center")),
            rule(tab + " > .tab-container > .tab-label", only_fx("-fx-alignment", "CENTER"), text_fill(TEXT_BASE_COLOR)),
            rule(tab, background_insets(box(0, 1, 1, 0), box(1, 2, 1, 1), box(2, 3, 1, 2)),
                background_radius(box(3, 3, 0, 0), box(2, 2, 0, 0), box(1, 1, 0, 0)), padding(0.083333, 0.5, 0.0769, 0.5),
                only_web("display", "flex"), only_web("position", "relative"), on_web(only_web("height", "24px")), only_web("box-sizing", "border-box"),
                only_web("white-space", "nowrap"), only_web("cursor", "default")),
            rule(tab + ":top", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR)),
            rule(tab + ":right", background_color(OUTER_BORDER, INNER_BORDER_BOTTOMUP, BODY_COLOR_BOTTOMUP)),
            rule(tab + ":bottom", background_color(OUTER_BORDER, INNER_BORDER_BOTTOMUP, BODY_COLOR_BOTTOMUP)),
            rule(tab + ":left", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR)),
            rule(tab + ":hover", color(HOVER_BASE)),
            rule(tab + ":selected", background_color(OUTER_BORDER, INNER_BORDER, BACKGROUND),
                background_insets(box(0, 1, 1, 0), box(1, 2, 0, 1), box(2, 3, 0, 2))),
            rule(".tab-pane:focused > .tab-header-area > .headers-region > .tab:selected .focus-indicator",
                only_fx("-fx-border-width", "1, 1"), only_fx("-fx-border-color", "-fx-focus-color, -fx-faint-focus-color"),
                only_fx("-fx-border-insets", "-4 -4 -6 -5, -2 -2 -5 -3"), only_fx("-fx-border-radius", "2, 1"),
                only_web("position", "absolute"), only_web("inset", "0 1px -3px 0"), only_web("clip-path", "inset(0 0 3px 0)"), on_web(only_web("border", "1px solid var(--fx-focus-color)")),
                on_web(only_web("border-radius", "3px 3px 0 0")), only_web("box-shadow", "inset 0 0 0 2px var(--fx-faint-focus-color)"),
                only_web("pointer-events", "none")),
            rule(".tab-pane:focused > .tab-header-area > .headers-region > .tab:bottom:selected .focus-indicator",
                only_fx("-fx-border-insets", "-6 -5 -4 -4, -5 -3 -2 -2")),
            rule(tab + ":disabled:hover", color(BASE)),
            rule(".tab-pane" + behind, background_color(OUTER_BORDER, TEXT_BOX_BORDER, gradient("5px", TEXT_BOX_BORDER, derive(TEXT_BOX_BORDER, 0.3))),
                only_web("position", "absolute"), only_web("inset", "0")),
            rule(".tab-pane:top" + behind, background_insets(box(0), box(0, 0, 1, 0), box(1))),
            rule(".tab-pane:bottom" + behind, background_insets(box(0), box(1, 0, 0, 0), box(1))),
            rule(".tab-pane:left" + behind, background_insets(box(0), box(0, 1, 0, 0), box(1))),
            rule(".tab-pane:right" + behind, background_insets(box(0), box(0, 0, 0, 1), box(1))),
            rule(".tab-pane:top > .tab-header-area", only_fx("-fx-padding", "0.416667em 5 0.0em 0.416667em"), on_web(only_web("padding", "0.416667em 5px 0 0.416667em"))),
            rule(".tab-pane:bottom > .tab-header-area", pad("0 0.166667em 0.416667em 0.416667em")),
            rule(".tab-pane:left > .tab-header-area", pad("0.416667em 0.0em 0.166667em 0.416667em")),
            rule(".tab-pane:right > .tab-header-area", pad("0.416667em 0.416667em 0.166667em 0.0em")),
            rule(close, background_color(MARK_COLOR), shape(CROSS, 0, 0, 8, 8), only_fx("-fx-scale-shape", "false"),
                only_fx("-fx-effect", "dropshadow(two-pass-box , rgba(255, 255, 255, 0.4), 1, 0.0 , 0, 1)"),
                only_web("width", "8px"), only_web("height", "8px"), only_web("margin", "0 4px !important")),
            rule(close + ":hover", background_color(derive(MARK_COLOR, -0.3))),
            rule(area + " > .control-buttons-tab > .container", pad("3 0 0 0")),
            rule(down, background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR),
                background_insets(box(-1, 0, 5, 0), box(0, 1, 6, 1), box(1, 2, 7, 2)), pad("4 4 9 4"), background_radius(10)),
            rule(down + ":hover", color(HOVER_BASE)),
            rule(down + ":pressed", color(PRESSED_BASE)),
            rule(down + " > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)),
                pad("0.166667em 0.333333em 0.166667em 0.333333em"), shape("M 0 0 h 7 l -3.5 4 z", 0, 0, 7, 4)),
            rule(".tab-pane:bottom > .tab-header-area > .control-buttons-tab > .container > .tab-down-button", pad("-5 4 4 4")),
            rule(".tab-pane.floating" + behind, bare),
            rule(".tab-pane.floating > .tab-header-area", bare),
            rule(".tab-pane.floating > .tab-content-area", background_color(OUTER_BORDER, BACKGROUND), background_insets(0, 1),
                background_radius(2, 0), pad("2")),
            disabled(tab + ":disabled"),
            rule(".split-pane > * > .tab-pane", background_insets(0, 0), pad("0"))
        };
    }
}
