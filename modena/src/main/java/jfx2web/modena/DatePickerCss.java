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
 * Date picker: div.combo-box-base.date-picker > (input.text-field, span.arrow-button > span.arrow); its calendar is
 * div.date-picker-popup > (div.month-year-pane > div.spinner, div.calendar-grid > div.date-cell).
 */
public final class DatePickerCss {
    private DatePickerCss() {}

    private static final String
        CALENDAR = "M0,0v9h9V0H0z M2,8H1V7h1V8z M2,6H1V5h1V6z M2,4H1V3h1V4z M4,8H3V7h1V8z M4,6H3V5h1V6z M4,4H3V3h1V4z M6,8H5V7h1V8z M6,6H5 V5h1V6z "
            + "M6,4H5V3h1V4z M8,8H7V7h1V8z M8,6H7V5h1V6z M8,4H7V3h1V4z",
        LEFT = "M5.997,5.072L5.995,6.501l-2.998-4l2.998-4l0.002,1.43l-1.976,2.57L5.997,5.072z",
        RIGHT = "M2.998-0.07L3-1.499l2.998,4L3,6.501l-0.002-1.43l1.976-2.57L2.998-0.07z";

    public static Rule[] rules() {
        return all(field(), head(), days());
    }

    private static Rule[] field() {
        return new Rule[] {
            rule(".date-picker > .arrow-button > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(1, 0, -1, 0), box(0)),
                padding(0.416667, 0.416667, 0.333333, 0.333333), shape(CALENDAR, 0, 0, 9, 9)),
            rule(null, ".date-picker > .text-field", only_web("flex", "1"), only_web("min-width", "0")),
            PopupCss.bare(".field-popup")
        };
    }

    private static Rule[] head() {
        var popup = ".date-picker-popup";
        var spinner = popup + " > * > .spinner";
        var button = spinner + " > .button";
        var arrows = button + " > .left-arrow, " + button + " > .right-arrow";
        var shadow = PopupCss.shadow();
        return new Rule[] {
            rule(popup, PopupCss.surface(), background_insets(0, 1), background_radius(0), only_fx("-fx-alignment", "CENTER"), only_fx("-fx-spacing", "0"),
                pad("0.083333em"), shadow[0], shadow[1], only_web("display", "inline-flex"), only_web("flex-direction", "column"),
                only_web("line-height", "1.25"), only_web("cursor", "default")),
            rule(popup + " > .month-year-pane", padding(0.588883, 0.5, 0.666667, 0.5),
                background_color(derive(BOX_BORDER, 0.3), gradient("to bottom", stop(derive(BASE, -0.03), 0), stop(derive(BASE, 0.05), 0.5), stop(derive(BASE, -0.03), 1))),
                background_insets(box(0), box(0, 0, 1, 0)), only_web("display", "flex"), only_web("justify-content", "space-between"), only_web("gap", "8px")),
            rule(spinner, only_fx("-fx-spacing", "0.25em"), only_fx("-fx-alignment", "CENTER"), only_fx("-fx-fill-height", "false"), background_color(TRANSPARENT),
                only_web("display", "flex"), only_web("align-items", "center"), only_web("gap", "0.25em")),
            rule(button, background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR), background_insets(0, 1, 2), only_fx("-fx-color", "transparent"), background_radius(0),
                only_web("border", "0"), only_web("font", "inherit"), only_web("outline", "none"), only_web("display", "flex"), only_web("align-items", "center")),
            // -fx-color: transparent leaves nothing of the button until it is pointed at or focused
            rule(null, button + ":not(:hover):not(:focus-within)", only_web("background", "none"), only_web("box-shadow", "none")),
            rule(button + ":focused", background_color(FOCUS_COLOR, INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR), color(HOVER_BASE),
                background_insets(-0.2, 1, 2, -1.4, 2.6)),
            rule(button + ":hover", color(HOVER_BASE)),
            rule(button + ":armed", color(PRESSED_BASE)),
            rule(spinner + " > .left-button", pad("0 0.333333em 0 0.25em")),
            rule(spinner + " > .right-button", pad("0 0.25em 0 0.333333em")),
            rule(arrows, background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.45)), background_insets(box(1, 0, -1, 0), box(0)),
                pad("0.333333em 0.166667em 0.333333em 0.166667em"), only_fx("-fx-effect", "dropshadow(two-pass-box , -fx-shadow-highlight-color, 1, 0.0 , 0, 1.4)"),
                only_web("display", "block")),
            rule(button + ":hover > .left-arrow, " + button + ":hover > .right-arrow", background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.50))),
            rule(button + ":pressed > .left-arrow, " + button + ":pressed > .right-arrow", background_color(MARK_HIGHLIGHT_COLOR, derive(BASE, -0.55))),
            rule(button + " > .left-arrow", pad("0.333333em 0.25em 0.333333em 0.166667em"), shape(LEFT, 2.997, -1.499, 3, 8)),
            rule(button + " > .right-arrow", pad("0.333333em 0.25em 0.333333em 0.166667em"), shape(RIGHT, 2.998, -1.499, 3, 8)),
            rule(spinner + " > .label", only_fx("-fx-alignment", "CENTER"), only_web("justify-content", "center")),
            rule(popup + " > .month-year-pane > .secondary-label", only_fx("-fx-alignment", "BASELINE_CENTER"), pad("0.5em 0 0 0"), only_fx("-fx-text-fill", "#f3622d"))
        };
    }

    private static Rule[] days() {
        var popup = ".date-picker-popup";
        var cell = popup + " > * > .date-cell";
        var day = popup + " > * > .day-cell";
        var today = popup + " > * > .today";
        var selected = popup + " > * > .selected";
        var other = popup + " > * > .previous-month, " + popup + " > * > .next-month";
        var line = derive(SELECTION_BAR_NON_FOCUSED, 0.6);
        var ring = named("-fx-cell-focus-inner-border", derive(SELECTION_BAR, 0.3));
        var mark = derive(SELECTION_BAR_NON_FOCUSED, -0.2);
        return new Rule[] {
            rule(popup + " > .calendar-grid", background_color(line), pad("0"), only_web("display", "grid")),
            rule(cell, background_color(TRANSPARENT), background_insets(1, 2), pad("0"), only_fx("-fx-alignment", "BASELINE_CENTER"), opacity(1),
                only_web("display", "flex"), only_web("justify-content", "center"), only_web("align-items", "center"), only_web("outline", "none")),
            rule(popup + " > * > .day-name-cell, " + popup + " > * > .week-number-cell", both("-fx-font-size", "font-size", "0.916667em")),
            rule(null, popup + " > * > .day-name-cell", on_web(only_web("padding", "4px 0"))),
            rule(popup + " > * > .week-number-cell", padding(0.333333, 0.583333, 0.333333, 0.583333), border_color(CONTROL_INNER_BACKGROUND),
                both("-fx-border-width", "border-width", "1px"), on_web(only_web("border-style", "solid")), background(CONTROL_INNER_BACKGROUND), background_color(BACKGROUND),
                text_fill(ACCENT), on_web(background_insets(0)), on_web(only_web("padding", "3px 7px")), on_web(only_web("line-height", "16px"))),
            rule(day, padding(0.333333, 0.583333, 0.333333, 0.583333), border_color(line), both("-fx-border-width", "border-width", "1px"),
                on_web(only_web("border-style", "solid")), both("-fx-font-size", "font-size", "1em"), background(CONTROL_INNER_BACKGROUND), background_color(BACKGROUND),
                text_fill(TEXT_BACKGROUND_COLOR), on_web(background_insets(0)), on_web(only_web("padding", "3px 7px")), on_web(only_web("line-height", "16px"))),
            rule(popup + " > * > .hijrah-day-cell", only_fx("-fx-alignment", "TOP_LEFT"), only_fx("-fx-padding", "0.083333em 0.333333em 0.083333em 0.333333em"),
                only_fx("-fx-cell-size", "2.75em")),
            rule(day + " > .secondary-text", only_fx("-fx-fill", "#f3622d")),
            rule(today, background_color(CONTROL_INNER_BACKGROUND, mark, CONTROL_INNER_BACKGROUND), only_fx("-fx-background-insets", "1, 2, 3"), on_web(background_insets(0, 1, 2))),
            rule(day + ":hover, " + selected + ", " + popup + " > * > .previous-month.selected, " + popup + " > * > .next-month.selected", background(SELECTION_BAR)),
            rule(popup + " > * > .previous-month:hover, " + popup + " > * > .next-month:hover", background(SELECTION_BAR_NON_FOCUSED)),
            rule(today + ":hover, " + today + ".selected", background_color(SELECTION_BAR, mark, SELECTION_BAR)),
            rule(day + ":focused, " + today + ":focused", background_color(CONTROL_INNER_BACKGROUND, ring, CONTROL_INNER_BACKGROUND), only_fx("-fx-background-insets", "1, 2, 3"), on_web(background_insets(0, 1, 2))),
            rule(day + ":focused:hover, " + today + ":focused:hover, " + selected + ":focused, " + today + ".selected:focused",
                background_color(SELECTION_BAR, ring, SELECTION_BAR)),
            rule(other, only_fx("-fx-background", "derive(-fx-control-inner-background, -4%)"),
                on_web(only_web("--fx-background", "color-mix(in srgb, black 4%, var(--fx-control-inner-background))"))),
            rule(day + ":hover > .secondary-text, " + popup + " > * > .previous-month > .secondary-text, " + popup + " > * > .next-month > .secondary-text, "
                + selected + " > .secondary-text", only_fx("-fx-fill", "-fx-text-background-color")),
            rule(".date-cell:disabled > *", opacity(0.4))
        };
    }
}
