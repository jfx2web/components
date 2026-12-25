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
 * Spinner: div.spinner > (input.text-field, button.increment-arrow-button > span.increment-arrow,
 * button.decrement-arrow-button > span.decrement-arrow); the style classes place the arrows.
 */
public final class SpinnerCss {
    private SpinnerCss() {}

    private static final String UP = "M 0 4 h 7 l -3.5 -4 z", DOWN = "M 0 0 h 7 l -3.5 4 z", RIGHT = "M 0 0 v 7 l 3.5 -4 z", LEFT = "M 4 0 v 7 l -4 -3.5 z";

    public static Rule[] rules() {
        var spinner = ".spinner";
        var field = ".spinner > .text-field";
        var inc = " .increment-arrow-button";
        var dec = " .decrement-arrow-button";
        var web = ".spinner:has(> .increment-arrow-button)";
        return all(new Rule[] {
            rule(spinner, background_color(edge(), TextInputCss.inside()), background_insets(0, 1), background_radius(3, 2)),
            // JavaFX's spinner is as tall as its text; the arrow buttons share that
            rule(null, web, only_web("display", "inline-grid"), only_web("box-sizing", "border-box"), only_web("vertical-align", "top"), only_web("width", "12.42em"),
                only_web("line-height", "1.25")),
            rule(null, web + ":not(.split-arrows-vertical)", only_web("grid-auto-rows", "1fr")),
            rule(null, ".spinner:not(.split-arrows-vertical) > .increment-arrow-button, .spinner:not(.split-arrows-vertical) > .decrement-arrow-button", only_web("padding-block", "0 !important")),
            rule(".spinner:focused, .spinner:contains-focus", ".spinner:focus-within",
                background_color(FOCUS_COLOR, INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR),
                background_insets(-0.2, 1, 2, -1.4, 2.6), background_radius(3, 2, 1, 4, 1)),
            rule(field, background_color(edge(), TextInputCss.inside()), background_insets(box(0), box(1, 0, 1, 1)), background_radius(box(3, 0, 0, 3), box(2, 0, 0, 2)),
                only_web("grid-area", "text"), only_web("min-width", "0"), only_web("width", "100%"), only_web("margin", "0")),
            rule(".spinner:focused > .text-field, .spinner:contains-focus > .text-field", ".spinner:focus-within > .text-field",
                background_color(CONTROL_INNER_BACKGROUND, FAINT_FOCUS_COLOR, TextInputCss.inside()),
                background_insets(box(1, 0, 1, 1), box(1, 0, 1, 1), box(3, 2, 3, 3)), background_radius(box(2, 0, 0, 2), box(1, 0, 0, 1), box(0))),
            rule(null, ".spinner > .increment-arrow-button, .spinner > .decrement-arrow-button", only_web("border", "0"), only_web("margin", "0"),
                only_web("font", "inherit"), only_web("outline", "none"), only_web("display", "flex"), only_web("align-items", "center"),
                only_web("justify-content", "center"), only_web("cursor", "default")),
            rule(null, ".spinner > .increment-arrow-button", only_web("grid-area", "inc")),
            rule(null, ".spinner > .decrement-arrow-button", only_web("grid-area", "dec")),
            rule(spinner + inc, background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(box(0, 0, -1, 0), box(1, 1, 0, 1), box(2, 2, 1, 2)),
                background_radius(box(0, 3, 0, 0), box(0, 2, 0, 0), box(0, 1, 0, 0)), padding(0.333335, 0.666667, 0.333335, 0.666667)),
            rule(spinner + dec, background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(box(0), box(1), box(1, 2, 2, 2)),
                background_radius(box(0, 0, 3, 0), box(0, 0, 2, 0), box(0, 0, 1, 0)), padding(0.333335, 0.666667, 0.333335, 0.666667)),
            rule(spinner + inc + ":hover, " + spinner + dec + ":hover", color(HOVER_BASE)),
            rule(spinner + inc + ":pressed, " + spinner + dec + ":pressed", color(PRESSED_BASE)),
            rule(".spinner:focused .increment-arrow-button, .spinner:contains-focus .increment-arrow-button, "
                + ".spinner:focused .decrement-arrow-button, .spinner:contains-focus .decrement-arrow-button",
                ".spinner:focus-within .increment-arrow-button, .spinner:focus-within .decrement-arrow-button",
                only_fx("-fx-background-color", "-fx-focus-color, -fx-body-color, -fx-faint-focus-color, -fx-body-color"),
                on_web(background_color(FOCUS_COLOR, BODY_COLOR, BODY_COLOR))),
            arrow(spinner + inc + " .increment-arrow", UP, 0, 7, 4),
            arrow(spinner + dec + " .decrement-arrow", DOWN, 0, 7, 4),
            disabled(".spinner:disabled")
        }, horizontal(), places());
    }

    private static Paint edge() { return gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER); }

    private static Rule arrow(String selector, String path, double x, double width, double height) {
        return rule(selector, background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)),
            padding(0.166667, 0.333333, 0.166667, 0.333333), shape(path, x, 0, width, height), only_web("display", "block"));
    }

    /** The arrows of the horizontal variants point left and right. */
    private static Rule[] horizontal() {
        return new Rule[] {
            rule(".spinner.split-arrows-horizontal .increment-arrow-button .increment-arrow, .spinner.arrows-on-right-horizontal .increment-arrow-button .increment-arrow, "
                + ".spinner.arrows-on-left-horizontal .increment-arrow-button .increment-arrow",
                padding(0.333333, 0.166667, 0.333333, 0.166667), shape(RIGHT, 0, 0, 3.5, 7)),
            rule(".spinner.split-arrows-horizontal .decrement-arrow-button .decrement-arrow, .spinner.arrows-on-right-horizontal .decrement-arrow-button .decrement-arrow, "
                + ".spinner.arrows-on-left-horizontal .decrement-arrow-button .decrement-arrow",
                padding(0.333333, 0.166667, 0.333333, 0.166667), shape(LEFT, 0, 0, 4, 7))
        };
    }

    /** A variant's web grid: its areas, and the columns. */
    private static Rule grid(String variant, String areas, String columns) {
        return rule(null, ".spinner" + variant + ":has(> .increment-arrow-button)", only_web("grid-template-areas", areas), only_web("grid-template-columns", columns));
    }

    private static Rule[] places() {
        var right = ".spinner.arrows-on-right-horizontal";
        var leftV = ".spinner.arrows-on-left-vertical";
        var leftH = ".spinner.arrows-on-left-horizontal";
        var splitV = ".spinner.split-arrows-vertical";
        var splitH = ".spinner.split-arrows-horizontal";
        var inc = " .increment-arrow-button";
        var dec = " .decrement-arrow-button";
        var focusedLeft = leftV + ":focused > .text-field, " + leftV + ":contains-focus > .text-field, " + leftH + ":focused > .text-field, "
            + leftH + ":contains-focus > .text-field";
        return new Rule[] {
            grid("", "\"text inc\" \"text dec\"", "1fr auto"),
            grid(".arrows-on-right-horizontal", "\"text dec inc\"", "1fr auto auto"),
            grid(".arrows-on-left-vertical", "\"inc text\" \"dec text\"", "auto 1fr"),
            grid(".arrows-on-left-horizontal", "\"dec inc text\"", "auto auto 1fr"),
            grid(".split-arrows-vertical", "\"inc\" \"text\" \"dec\"", "1fr"),
            grid(".split-arrows-horizontal", "\"dec text inc\"", "auto 1fr auto"),

            rule(right + inc, background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0)), background_insets(box(0, 0, 0, -1), box(1, 1, 1, 0), box(2, 2, 2, 1))),
            rule(right + dec, background_radius(0), background_insets(0, 1, 2)),

            rule(leftV + " > .text-field", background_insets(box(0), box(1, 1, 1, 0)), background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0))),
            rule(leftV + inc, background_radius(box(3, 0, 0, 0), box(2, 0, 0, 0), box(1, 0, 0, 0))),
            rule(leftV + dec, background_radius(box(0, 0, 0, 3), box(0, 0, 0, 2), box(0, 0, 0, 1))),

            rule(leftH + " > .text-field", background_insets(box(0), box(1, 1, 1, 0)), background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0))),
            rule(leftH + inc, background_insets(box(0, 0, 0, -1), box(1, 1, 1, 0), box(2, 2, 2, 1)), background_radius(0)),
            rule(leftH + dec, background_insets(0, 1, 2), background_radius(box(3, 0, 0, 3), box(2, 0, 0, 2), box(1, 0, 0, 1))),
            rule(focusedLeft, leftV + ":focus-within > .text-field, " + leftH + ":focus-within > .text-field",
                background_insets(box(1, 1, 1, 0), box(1, 1, 1, 0), box(3, 3, 3, 2))),

            rule(splitV + " > .text-field", background_insets(box(0), box(0, 1, 0, 1)), background_radius(0, 0)),
            rule(splitV + inc, background_insets(0, 1, 2), background_radius(box(3, 3, 0, 0), box(2, 2, 0, 0), box(1, 1, 0, 0))),
            rule(splitV + dec, background_insets(0, 1, 2), background_radius(box(0, 0, 3, 3), box(0, 0, 2, 2), box(0, 0, 1, 1))),
            rule(splitV + ":focused > .text-field, " + splitV + ":contains-focus > .text-field", splitV + ":focus-within > .text-field",
                background_insets(box(0, 1, 0, 1), box(0, 1, 0, 1), box(2, 3, 2, 3))),

            rule(splitH + " > .text-field", background_insets(box(0), box(1, 0, 1, 0)), background_radius(0, 0)),
            rule(splitH + inc, background_insets(0, 1, 2), background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0))),
            rule(splitH + dec, background_insets(0, 1, 2), background_radius(box(3, 0, 0, 3), box(2, 0, 0, 2), box(1, 0, 0, 1))),
            rule(splitH + ":focused > .text-field, " + splitH + ":contains-focus > .text-field", splitH + ":focus-within > .text-field",
                background_insets(box(1, 0, 1, 0), box(1, 0, 1, 0), box(3, 2, 3, 2)))
        };
    }
}
