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
 * Pagination: div.pagination > (div.page, div.pagination-control > (div.control-box > button.left-arrow-button, the
 * page buttons, button.right-arrow-button; div.page-information > span.label)).
 */
public final class PaginationCss {
    private PaginationCss() {}

    private static final String LEFT = "M 0 0 L -13 7 L 0 13 z", RIGHT = "M 0 0 L 13 7 L 0 13 z";

    public static Rule[] rules() {
        var control = ".pagination > .pagination-control";
        var box = control + " > .control-box";
        var left = box + " > .left-arrow-button";
        var right = box + " > .right-arrow-button";
        var bulletBox = ".pagination.bullet > .pagination-control > .control-box";
        var bullet = box + " > .bullet-button";
        var number = box + " > .number-button";
        return new Rule[] {
            rule(".pagination", pad("0"), only_fx("-fx-arrows-visible", "true"), only_fx("-fx-tooltip-visible", "true"), only_fx("-fx-page-information-visible", "true"),
                only_fx("-fx-page-information-alignment", "bottom"), only_fx("-fx-arrow-button-gap", "0"), only_web("display", "inline-flex"),
                only_web("flex-direction", "column"), only_web("outline", "none"), only_web("line-height", "1.25")),
            rule(".pagination > .page", background_color(TRANSPARENT), only_web("flex", "1"), only_web("place-items", "center")),
            rule(control, background_color(TRANSPARENT), both("-fx-font-size", "font-size", "0.82em"), only_web("display", "flex"),
                only_web("flex-direction", "column"), only_web("align-items", "center")),
            rule(box, pad("5px 0 0 0"), only_fx("-fx-spacing", "2"), only_fx("-fx-alignment", "center"), only_web("gap", "2px"), only_web("align-items", "stretch")),
            rule(null, box + " > button", only_web("border", "0"), only_web("font", "inherit"), only_web("outline", "none"),
                only_web("display", "flex"), only_web("align-items", "center"), only_web("justify-content", "center"),
                // JavaFX makes every indicator as wide as it is tall
                only_web("min-width", "20px"), only_web("min-height", "20px"), only_web("box-sizing", "border-box")),
            rule(left, background_radius(box(3, 0, 0, 3), box(3, 0, 0, 3), box(2, 0, 0, 2), box(1, 0, 0, 1)),
                only_fx("-fx-background-insets", "0 0 -1 5, 0 0 0 5, 1 1 1 6, 2 2 2 7"), on_web(background_insets(box(0, 0, -1, 0), box(0), box(1), box(2))),
                padding(0, 0.417, 0, 0.833), only_web("margin-left", "5px"), only_web("padding", "0"), only_web("min-width", "15px")),
            rule(right, background_radius(box(0, 3, 3, 0), box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0)),
                only_fx("-fx-background-insets", "0 5 -1 0, 0 5 0 0, 1 6 1 1, 2 7 2 2"), on_web(background_insets(box(0, 0, -1, 0), box(0), box(1), box(2))),
                padding(0, 0.75, 0, 0.417), only_web("margin-right", "5px"), only_web("padding", "0"), only_web("min-width", "15px")),
            rule(control + " .left-arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(1, 0, -1, 0), box(0)),
                padding(0.375, 0.291, 0.375, 0.291), shape(LEFT, -13, 0, 13, 13), only_fx("-fx-scale-shape", "true"), only_web("display", "block")),
            rule(control + " .right-arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(1, 0, -1, 0), box(0)),
                padding(0.375, 0.291, 0.375, 0.291), shape(RIGHT, 0, 0, 13, 13), only_fx("-fx-scale-shape", "true"), only_web("display", "block")),
            rule(bullet, background_radius(box(0), box(48), box(48), box(48), box(48)), padding(0.333), background_color(TRANSPARENT, OUTER_BORDER, INNER_BORDER, BODY_COLOR),
                background_insets(0, 5, 6, 7)),
            // a background layer inset from a round box stays square on the web: the circle is the element itself
            rule(null, bullet, on_web(only_web("width", "10px")), on_web(only_web("height", "10px")), on_web(only_web("min-width", "10px")), on_web(only_web("min-height", "10px")),
                on_web(only_web("margin", "5px")), on_web(only_web("padding", "0")), on_web(only_web("border", "1px solid var(--fx-outer-border)")), on_web(only_web("border-radius", "50%")),
                only_web("background", "var(--fx-body-color)"), only_web("box-shadow", "none")),
            rule(bullet + ":selected", base(SELECTION_BAR_NON_FOCUSED)),
            rule(".pagination:focused > .pagination-control > .control-box > .bullet-button:selected", base(ACCENT)),
            rule(bulletBox, only_fx("-fx-spacing", "0"), only_fx("-fx-alignment", "center"), only_web("gap", "0")),
            rule(bulletBox + " > .left-arrow-button", background_radius(48), background_insets(0, 1, 2), padding(0, 0.25, 0, 0.083), only_web("margin", "0"), only_web("padding", "0"), only_web("min-width", "20px")),
            rule(bulletBox + " > .right-arrow-button", background_radius(48), background_insets(0, 1, 2), padding(0, 0.083, 0, 0.25), only_web("margin", "0"), only_web("padding", "0"), only_web("min-width", "20px")),
            rule(number, background_radius(0), padding(0.166667, 0.333, 0.25, 0.333), background_color(SHADOW_HIGHLIGHT_COLOR, OUTER_BORDER, INNER_BORDER, BODY_COLOR)),
            rule(number + ":selected", base(SELECTION_BAR_NON_FOCUSED)),
            rule(".pagination:focused > .pagination-control > .control-box > .number-button:selected", base(ACCENT)),
            rule(control + " > .page-information", padding(0.416, 0, 0, 0))
        };
    }
}
