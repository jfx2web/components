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
 * Colour picker: div.combo-box-base.color-picker > (span.label.color-picker-label > (span.picker-color >
 * span.picker-color-rect, span.text), span.arrow-button > span.arrow); its popup is div.color-palette >
 * (div.color-picker-grid > div.color-square > div.color-rect).
 */
public final class ColorPickerCss {
    private ColorPickerCss() {}

    public static Rule[] rules() {
        return all(button(), palette());
    }

    private static Rule[] button() {
        var picker = ".color-picker";
        var split = picker + ".split-button";
        return new Rule[] {
            rule(picker + " > .label", padding(0.333333, 0.666667, 0.333333, 0.666667), text_fill(TEXT_BASE_COLOR), only_web("display", "inline-flex"),
                only_web("align-items", "center"), only_web("gap", "4px"), only_web("flex", "1")),
            // JavaFX keeps the button wide enough for the longest colour name
            rule(null, picker + ".combo-box-base", only_web("min-width", "123px")),
            rule(picker + " > .arrow-button", only_fx("-fx-background-color", "null"), on_web(background_color(TRANSPARENT)), pad("0.5em 0.667em 0.5em 0")),
            rule(split + " > .color-picker-label", background_color(SHADOW_HIGHLIGHT_COLOR, OUTER_BORDER, INNER_BORDER, BODY_COLOR),
                background_insets(box(0, 0, -1, 0), box(0), box(1), box(2)), background_radius(3, 3, 2, 1)),
            rule(split + " > .arrow-button:hover, " + split + " > .color-picker-label:hover", color(HOVER_BASE)),
            rule(split + ":focused > .color-picker-label", background_color(FOCUS_COLOR, INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
                background_insets(-0.2, 1, 2, -1.4, 2.6), background_radius(3, 2, 1, 4, 1)),
            rule(split + " > .arrow-button", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(box(1, 1, 1, 0), box(1), box(2)),
                background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0))),
            rule(split + ":focused > .arrow-button", background_color(FOCUS_COLOR, INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
                background_insets(box(1, 1, 1, 0), box(1), box(2), box(1), box(2.6)),
                background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0), box(0, 1, 1, 0), box(0, 1, 1, 0))),
            rule(split + " > .color-picker-label, " + split + ":focused > .color-picker-label", only_fx("-fx-background-color", "null")),
            rule(split + " > .arrow-button", pad("0.5em 0.667em 0.5em 0.667em")),
            rule(picker + " > .color-picker-label > .picker-color > .picker-color-rect", only_fx("-fx-stroke", "-fx-box-border"),
                only_web("display", "block"), only_web("width", "12px"), only_web("height", "12px"), only_web("box-shadow", "0 0 0 0.5px var(--fx-box-border), inset 0 0 0 0.5px var(--fx-box-border)"))
        };
    }

    private static Rule[] palette() {
        var palette = ".color-palette";
        var square = palette + " > .color-picker-grid > .color-square";
        var shadow = PopupCss.shadow();
        var surface = gradient("to bottom", stop(derive(BACKGROUND, 0.1), 0), stop(derive(BACKGROUND, -0.05), 0.12), stop(derive(BACKGROUND, 0.15), 0.88),
            stop(derive(BACKGROUND, -0.1), 1));
        return new Rule[] {
            PopupCss.bare(".field-popup"),
            rule(palette, both("-fx-spacing", "gap", "0.833333em"), background_color(gradient("to bottom", derive(COLOR, -0.17), derive(COLOR, -0.30)), surface),
                background_insets(0, 1), background_radius(6, 5), pad("1em"), shadow[0], shadow[1], only_web("display", "inline-flex"),
                only_web("flex-direction", "column"), only_web("cursor", "default"), only_web("line-height", "1.25")),
            rule(palette + " > .color-picker-grid", pad("0.5px"), only_fx("-fx-snap-to-pixel", "false"), only_web("display", "grid"),
                only_web("grid-template-columns", "repeat(12, auto)"), only_web("justify-content", "start")),
            rule(square, background_color(TRANSPARENT), pad("0.5px"), only_web("outline", "none")),
            rule(null, square + " > .color-rect", only_web("width", "15px"), only_web("height", "15px")),
            // JavaFX lays a second, larger square over the one under the pointer
            rule(".color-palette-region > .color-square.hover-square", square + ":hover, " + square + ":focus",
                background_color(FAINT_FOCUS_COLOR, hex("#fff")), background_insets(-3, -1), background_radius(5, 0), both("-fx-scale-x", "scale", "1.5"),
                only_fx("-fx-scale-y", "1.5"), only_fx("-fx-border-color", "-fx-focus-color"), only_fx("-fx-border-insets", "-1, -1"),
                only_web("outline", "1px solid var(--fx-focus-color)"), only_web("position", "relative")),
            rule(null, ".color-palette .custom-color", only_web("border-top", "1px solid var(--fx-box-border)"), only_web("padding-top", "10px"), only_web("padding-bottom", "3px"),
                only_web("text-align", "center")),
            rule(null, ".color-palette .custom-color-link", only_web("border", "0"), only_web("background", "none"), only_web("font", "inherit"),
                only_web("color", "var(--fx-text-background-color)"), only_web("cursor", "pointer"), only_web("text-decoration", "underline")),
            rule(null, ".color-palette .custom-color > input", only_web("position", "absolute"), only_web("width", "0"), only_web("height", "0"),
                only_web("opacity", "0"), only_web("pointer-events", "none"))
        };
    }
}
