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

import jfx2web.css.Rule;

/** A textarea is also a .text-input. JavaFX has a scroll pane and a content region inside; the web draws both on the element. */
public final class TextAreaCss {
    private TextAreaCss() {}

    public static Rule[] rules() {
        var border = gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER);
        return new Rule[] {
            rule(".text-input:disabled > .scroll-pane", opacity(1)),
            rule(".text-area",
                padding(0),
                cursor("default"),
                background_color(border, derive(BASE, -0.01)),
                // web: the content's background and padding, inside the scroll pane's 1px
                on_web(background_color(border, gradient("4px", derive(CONTROL_INNER_BACKGROUND, -0.08), CONTROL_INNER_BACKGROUND))),
                only_web("padding", "calc(0.25em + 1px) calc(0.583em + 1px)"), only_web("cursor", "text"),
                only_web("box-sizing", "border-box"), only_web("resize", "none")),
            // the 1 px is the scroll pane's own, from modena's "box like things": without it, the content covers the border until ScrollPane is converted
            rule(".text-area > .scroll-pane", only_fx("-fx-background-color", "null"), only_fx("-fx-padding", "1")),
            // likewise the scroll pane's viewport, seen at the content's round corners
            rule(".text-area > .scroll-pane > .viewport", only_fx("-fx-background-color", BACKGROUND.fx())),
            rule(".text-area > .scroll-pane > .scroll-bar:horizontal", only_fx("-fx-background-radius", "0 0 2 2")),
            rule(".text-area > .scroll-pane > .scroll-bar:vertical", only_fx("-fx-background-radius", "0 2 2 0")),
            rule(".text-area > .scroll-pane > .corner", only_fx("-fx-background-radius", "0 0 2 0")),
            rule(".text-area .content",
                padding(0.25, 0.583, 0.25, 0.583),
                cursor("text"),
                background_color(gradient("4px", derive(CONTROL_INNER_BACKGROUND, -0.08), CONTROL_INNER_BACKGROUND)),
                background_radius(2)),
            rule(".text-area:focused .content",
                background_color(CONTROL_INNER_BACKGROUND, FAINT_FOCUS_COLOR, TextInputCss.inside()),
                background_insets(0, 0, 2),
                background_radius(2, 1, 0)),
            rule(".text-area:focused",
                on_web(background_color(FOCUS_COLOR, CONTROL_INNER_BACKGROUND, FAINT_FOCUS_COLOR, TextInputCss.inside())),
                on_web(background_insets(-0.2, 1, 1, 3)))
        };
    }
}
