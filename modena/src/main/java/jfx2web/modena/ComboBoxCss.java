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

/** Combo box: div.combo-box-base.combo-box > (span or li.list-cell, or input.text-field, then span.arrow-button > span.arrow); its list in div.combo-box-popup. */
public final class ComboBoxCss {
    private ComboBoxCss() {}

    public static Rule[] rules() {
        var base = ".combo-box-base";
        var editable = base + ":editable";
        var button = editable + " > .arrow-button";
        return all(raised(base, base + ":hover", base + ":armed", base + ":focused"), new Rule[] {
            rule(base + ":showing", color(PRESSED_BASE)),
            // modena lists the editable arrow button among the raised boxes, whose padding then wins over the arrow button's own
            rule(button, padding(0.333333, 0.666667, 0.333333, 0.666667), text_fill(TEXT_BASE_COLOR), only_fx("-fx-alignment", "CENTER"), only_fx("-fx-content-display", "LEFT")),
            rule(button + ":hover", color(HOVER_BASE)),
            rule(editable + ":showing > .arrow-button", color(PRESSED_BASE)),
            rule(base, pad("0"), only_web("display", "inline-flex"), only_web("align-items", "center"), only_web("outline", "none"),
                only_web("cursor", "default"), only_web("line-height", "1.25"), only_web("box-sizing", "border-box"), only_web("vertical-align", "top")),
            rule(".combo-box > .list-cell", only_fx("-fx-background", "transparent"), background_color(TRANSPARENT), text_fill(TEXT_BASE_COLOR),
                padding(0.333333, 0.666667, 0.333333, 0.666667), only_web("flex", "1"), only_web("line-height", "17px")),
            rule(base + " > .arrow-button", background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0)), pad("0.5em 0.667em 0.5em 0.833333em"),
                background_color(TRANSPARENT), only_web("display", "flex"), only_web("align-items", "center"), only_web("align-self", "stretch")),
            rule(base + " > .arrow-button > .arrow", background_color(MARK_HIGHLIGHT_COLOR, MARK_COLOR), background_insets(box(0, 0, -1, 0), box(0)),
                pad("0.166667em 0.333333em 0.166667em 0.333333em"), shape(ChoiceBoxCss.ARROW, 0, 0, 7, 4)),
            rule(button + ", .date-picker > .arrow-button", background_color(OUTER_BORDER, INNER_BORDER, BODY_COLOR),
                background_insets(box(1, 1, 1, 0), box(1), box(2)), background_radius(box(0, 3, 3, 0), box(0, 2, 2, 0), box(0, 1, 1, 0))),
            rule(editable + " > .text-field, .date-picker > .text-field",
                background_color(gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER), TextInputCss.inside()),
                background_insets(box(1, 0, 1, 1)), background_radius(box(2, 0, 0, 2))),
            rule(editable + ":focused, .date-picker:focused", background_color(FOCUS_COLOR), background_insets(-0.2), background_radius(3)),
            rule(editable + ":focused > .text-field, " + editable + " > .text-field:focused, .date-picker:focused > .text-field, .date-picker > .text-field:focused",
                background_color(CONTROL_INNER_BACKGROUND, FAINT_FOCUS_COLOR, TextInputCss.inside()),
                background_insets(box(1, 0, 1, 1), box(1, 0, 1, 1), box(3, 2, 3, 3)), background_radius(box(2, 0, 0, 2), box(1, 0, 0, 1), box(0))),
            rule(editable + ":focused > .arrow-button, .date-picker:focused > .arrow-button",
                background_color(INNER_BORDER, BODY_COLOR, FAINT_FOCUS_COLOR, BODY_COLOR), background_insets(1, 2, 1, 2.6),
                background_radius(box(0, 2, 2, 0), box(0, 1, 1, 0), box(0, 1, 1, 0), box(0, 1, 1, 0))),
            disabled(base + ":disabled")
        }, popup());
    }

    private static Rule[] popup() {
        var list = ".combo-box-popup > .list-view";
        var cell = list + " > .virtual-flow > .clipped-container > .sheet > .list-cell";
        var web = ".combo-box-popup > .list-view > .list-cell";
        var picked = web + "[data-fx~=\"filled\"][data-fx~=\"selected\"]";
        var shadow = PopupCss.shadow();
        return new Rule[] {
            PopupCss.bare(".combo-box-popup"),
            rule(list, PopupCss.surface(), background_insets(0, 1), shadow[0], shadow[1], only_web("box-sizing", "border-box")),
            rule(cell, web, only_fx("-fx-padding", "4 0 4 5"), only_web("padding", "4px 0 4px 5px"), background(CONTROL_INNER_BACKGROUND)),
            rule(cell + ":filled:hover", web + "[data-fx~=\"filled\"]:hover", background(ACCENT), background_color(SELECTION_BAR)),
            rule(cell + ":filled:selected, " + cell + ":filled:selected:hover", picked + ", " + picked + ":hover", background(ACCENT),
                background_color(BACKGROUND, named("-fx-cell-focus-inner-border", derive(SELECTION_BAR, 0.3)), BACKGROUND), background_insets(0, 1, 2)),
            rule(list + " > .placeholder > .label", text_fill(derive(CONTROL_INNER_BACKGROUND, -0.3)))
        };
    }
}
