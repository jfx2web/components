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
 * HTML editor: div.html-editor > (div.tool-bar.top-toolbar, div.tool-bar.bottom-toolbar, div.html-editor-content); its
 * buttons carry html-editor-cut and so on, their picture a div.html-editor-icon. JavaFX's pictures are PNGs of
 * javafx.web; the web draws shapes of its own.
 */
public final class HtmlEditorCss {
    private HtmlEditorCss() {}

    public static Rule[] rules() {
        var content = ".html-editor > .html-editor-content";
        return all(boxed(".html-editor", CONTROL_INNER_BACKGROUND), nested(".html-editor"), new Rule[] {
            rule(null, ".html-editor", only_web("display", "flex"), only_web("flex-direction", "column"), only_web("min-height", "240px"), only_web("min-width", "0")),
            rule(".html-editor:contains-focus", ".html-editor:focus-within", background_color(FAINT_FOCUS_COLOR, FOCUS_COLOR, CONTROL_INNER_BACKGROUND),
                background_insets(-1.4, -0.3, 1), background_radius(2, 0, 0)),
            rule(null, content, only_web("flex", "1"), only_web("min-height", "0"), only_web("overflow", "auto"), only_web("padding", "8px"),
                only_web("outline", "none"), only_web("color", "var(--fx-text-inner-color)"), only_web("cursor", "text"), only_web("line-height", "normal")),
            rule(null, ".html-editor > .tool-bar > .container", only_web("flex-wrap", "wrap")),
            rule(".html-editor .button, .html-editor .toggle-button", padding(0.333333, 0.416667, 0.333333, 0.416667)),
            rule(null, ".html-editor .html-editor-icon", only_web("width", "16px"), only_web("height", "16px"), only_web("background", "var(--fx-text-base-color)")),
            rule(".html-editor-foreground", only_fx("-fx-color-label-visible", "false"), only_fx("-fx-color-rect-x", "1"), only_fx("-fx-color-rect-y", "1"),
                only_fx("-fx-color-rect-width", "4"), only_fx("-fx-color-rect-height", "3"), only_fx("-fx-graphic", "url(\"HTMLEditor-Text-Color.png\")")),
            rule(".html-editor-background", only_fx("-fx-color-label-visible", "false"), only_fx("-fx-color-rect-x", "1"), only_fx("-fx-color-rect-y", "1"),
                only_fx("-fx-color-rect-width", "4"), only_fx("-fx-color-rect-height", "3"), only_fx("-fx-graphic", "url(\"HTMLEditor-Background-Color.png\")")),
            rule(".color-picker.html-editor-foreground > .color-picker-label > .picker-color > .picker-color-rect, "
                + ".color-picker.html-editor-background > .color-picker-label > .picker-color > .picker-color-rect", only_fx("-fx-stroke", "null")),
            rule(null, ".html-editor .color-picker.combo-box-base > .color-picker-label > .text", only_web("display", "none")),
            rule(null, ".html-editor .color-picker > .color-picker-label::before", only_web("content", "'A'"), only_web("font-weight", "bold")),
            rule(null, ".html-editor .html-editor-background > .color-picker-label::before", only_web("content", "'▨'"))
        }, icons());
    }

    /** JavaFX's picture under its own name, and the web's shape in the icon of that button. */
    private static Rule[] icon(String name, String png, String path) {
        return new Rule[] {
            rule(".html-editor-" + name, only_fx("-fx-graphic", "url(\"HTMLEditor-" + png + ".png\")")),
            rule(null, ".html-editor-" + name + " .html-editor-icon", on_web(shape(path, 0, 0, 16, 16)))
        };
    }

    private static Rule[] mirrored(String name, String png) {
        return new Rule[] {rule(".html-editor-" + name + ":dir(rtl)", ".html-editor-" + name + ":dir(rtl) .html-editor-icon",
            only_fx("-fx-graphic", "url(\"HTMLEditor-" + png + "-rtl.png\")"), only_web("transform", "scaleX(-1)"))};
    }

    private static Rule[] icons() {
        var lines = "M1 2h14v2H1z M1 12h14v2H1z ";
        return all(
            icon("cut", "Cut", "M4 1l4 6 4-6h1.6L9 8.500000l1.200000 2a2.500000 2.500000 0 1 1-1.400000 1L8 10l-.800000 1.500000a2.500000 2.500000 0 1 1-1.400000-1L7 8.500000 2.400000 1z"),
            icon("copy", "Copy", "M2 1h8v3H9V2H3v8h2v1H2z M6 5h8v10H6z M7 6v8h6V6z"),
            icon("paste", "Paste", "M2 2h3V1h4v1h3v4h-1V3h-1v2H4V3H3v10h3v1H2z M7 7h7v8H7z M8 8v6h5V8z"),
            icon("align-left", "Left", lines + "M1 5h9v1H1z M1 7h14v2H1z M1 10h9v1H1z"),
            icon("align-center", "Center", lines + "M3.500000 5h9v1h-9z M1 7h14v2H1z M3.500000 10h9v1h-9z"),
            icon("align-right", "Right", lines + "M6 5h9v1H6z M1 7h14v2H1z M6 10h9v1H6z"),
            icon("align-justify", "Justify", lines + "M1 5h14v1H1z M1 7h14v2H1z M1 10h14v1H1z"),
            icon("outdent", "Outdent", "M1 2h14v2H1z M1 12h14v2H1z M7 5h8v2H7z M7 9h8v2H7z M5 5v6L1 8z"),
            icon("indent", "Indent", "M1 2h14v2H1z M1 12h14v2H1z M7 5h8v2H7z M7 9h8v2H7z M1 5l4 3-4 3z"),
            icon("bullets", "Bullets", "M1 2h3v3H1z M6 3h9v1H6z M1 7h3v3H1z M6 8h9v1H6z M1 12h3v3H1z M6 13h9v1H6z"),
            icon("numbers", "Numbered", "M2 1h2v4H3V2H2z M6 3h9v1H6z M1 7h3v2L2.500000 10H4v1H1v-1l2-2H1z M6 8h9v1H6z M1 12h3v4H1v-1h2v-.500000H2v-1h1V13H1z M6 13h9v1H6z"),
            icon("bold", "Bold", "M3 2h6a3.200000 3.200000 0 0 1 2 5.700000A3.400000 3.400000 0 0 1 9.500000 14H3z M6 4v3h2.500000a1.500000 1.500000 0 0 0 0-3z M6 9v3h3a1.500000 1.500000 0 0 0 0-3z"),
            icon("italic", "Italic", "M6 2h7v2h-2.500000L7.500000 12H10v2H3v-2h2.500000L8.500000 4H6z"),
            icon("underline", "Underline", "M3 1h2.500000v7a2.500000 2.500000 0 0 0 5 0V1H13v7a5 5 0 0 1-10 0z M2 14h12v1.500000H2z"),
            icon("strike", "Strikethrough", "M1 7.200000h14v1.600000H1z M4 6c-1-6 8-6 8-2h-2.500000c0-1.800000-3.500000-1.800000-3 .200000l1 1.800000z M9 10h3c1 6-8 6-8 2h2.500000c0 1.800000 3.800000 1.800000 3-.500000z"),
            icon("hr", "Break", "M2 7h12v2H2z M2 2h1v3H2z M13 2h1v3h-1z M2 11h1v3H2z M13 11h1v3h-1z"),
            mirrored("outdent", "Outdent"), mirrored("indent", "Indent"), mirrored("bullets", "Bullets"), mirrored("numbers", "Numbered"));
    }
}
