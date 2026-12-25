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

/** The thumb sits at --fx-value (0 to 1) of the slider; the browser's range input lies over both. The axis is JavaFX only. */
public final class SliderCss {
    private SliderCss() {}

    public static Rule[] rules() {
        return new Rule[] {
            rule(".slider .thumb:hover", color(HOVER_BASE)),
            rule(".slider .thumb:pressed", color(PRESSED_BASE)),
            // web: the input covers the thumb, so the slider's own hover and press stand for the thumb's
            rule(".slider:hover .thumb", color(HOVER_BASE, BASE)),
            rule(".slider:armed .thumb", color(PRESSED_BASE, BASE)),
            focused(".slider:focused .thumb"),
            disabled(".slider:disabled"),
            rule(".slider .thumb",
                background_color(gradient("to bottom", derive(TEXT_BOX_BORDER, -0.2), derive(TEXT_BOX_BORDER, -0.3)), INNER_BORDER, BODY_COLOR),
                background_insets(0, 1, 2),
                only_fx("-fx-background-radius", "1.0em"),
                padding(0.583333),
                only_fx("-fx-effect", "dropshadow(two-pass-box , rgba(0, 0, 0, 0.1), 5, 0.0 , 0, 2)"),
                only_web("filter", "drop-shadow(0 2px 2px rgba(0, 0, 0, 0.1))"),
                only_web("position", "relative"), only_web("flex", "none"), only_web("box-sizing", "border-box"),
                on_web(only_web("min-width", "1.166667em")), on_web(only_web("min-height", "1.166667em")),
                on_web(only_web("padding", "1px")), on_web(only_web("border", "1px solid transparent")), round("content-box, padding-box, border-box")),
            rule(".slider:focused .thumb", only_fx("-fx-background-radius", "1.0em"), round("content-box, border-box, content-box, padding-box, border-box")),
            rule(".slider div.thumb", only_web("box-shadow", "none")),
            rule(".slider:focused div.thumb", only_web("box-shadow", ROUND_FOCUS)),
            rule(".slider .track",
                background_color(SHADOW_HIGHLIGHT_COLOR,
                    gradient("to bottom", derive(TEXT_BOX_BORDER, -0.1), TEXT_BOX_BORDER),
                    gradient("to bottom", derive(CONTROL_INNER_BACKGROUND, -0.09), derive(CONTROL_INNER_BACKGROUND, 0),
                        derive(CONTROL_INNER_BACKGROUND, -0.05), derive(CONTROL_INNER_BACKGROUND, -0.12))),
                background_insets(box(0, 0, -1, 0), box(0), box(1)),
                only_fx("-fx-background-radius", "0.25em, 0.25em, 0.166667em"), on_web(only_web("border-radius", "0.25em")),
                padding(0.25),
                only_web("position", "absolute")),
            rule(".slider:vertical .track",
                background_color(SHADOW_HIGHLIGHT_COLOR, TEXT_BOX_BORDER,
                    gradient("to right", derive(CONTROL_INNER_BACKGROUND, -0.09), CONTROL_INNER_BACKGROUND, derive(CONTROL_INNER_BACKGROUND, -0.09)))),
            rule(".slider .axis",
                only_fx("-fx-tick-label-fill", derive(TEXT_BACKGROUND_COLOR, 0.3).fx()),
                only_fx("-fx-tick-length", "5px"), only_fx("-fx-minor-tick-length", "3px"), only_fx("-fx-border-color", "null")),
            // as thick as its thumb, whatever the theme makes of it
            rule(".slider", only_web("display", "inline-flex"), only_web("align-items", "center"), only_web("position", "relative"), only_web("vertical-align", "top")),
            rule(".slider:horizontal", only_web("width", "140px")),
            rule(".slider:vertical", only_web("height", "140px"), only_web("flex-direction", "column")),
            // the room before and after the thumb, shared out by the value: laid out, so the thumb sits on whole pixels
            rule(null, ".slider::before, .slider::after", only_web("content", "\"\""), only_web("flex", "var(--fx-value, 0) 0 0px")),
            rule(null, ".slider[data-fx~=\"horizontal\"]::after, .slider[data-fx~=\"vertical\"]::before", only_web("flex-grow", "calc(1 - var(--fx-value, 0))")),
            // the track starts half a thumb in, less its own radius
            rule(".slider:horizontal > .track", only_web("left", "0.333333em"), only_web("right", "0.333333em"), only_web("top", "50%"), only_web("translate", "0 -50%")),
            rule(".slider:vertical > .track", only_web("top", "0.333333em"), only_web("bottom", "0.333333em"), only_web("left", "50%"), only_web("translate", "-50% 0")),

            rule(".slider:vertical > .fx-native", only_web("writing-mode", "vertical-lr"), only_web("direction", "rtl"))
        };
    }
}
