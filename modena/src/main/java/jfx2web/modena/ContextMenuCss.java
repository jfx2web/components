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

/** Context menu and menu items: div.context-menu > div.menu-item > (div.left-container > div.check, span.graphic, span.text, div.right-container > div.arrow). */
public final class ContextMenuCss {
    private ContextMenuCss() {}

    static final String TICK = "M0,5H2L4,8L8,0H10L5,10H3Z";

    public static Rule[] rules() {
        var item = ".menu-item";
        var mark = " > .left-container > ";
        var shadow = PopupCss.shadow();
        var arrow = ".menu > .right-container > .arrow";
        var focusedText = named("-fx-focused-text-base-color", TEXT_BACKGROUND_COLOR);
        var focusedMark = named("-fx-focused-mark-color", TEXT_BACKGROUND_COLOR);
        return new Rule[] {
            PopupCss.bare(".context-menu"),
            rule(".context-menu", PopupCss.surface(), background_insets(0, 1), padding(0.333333, 0.083333, 0.333333, 0.083333), shadow[0], shadow[1],
                only_web("overflow", "auto"), only_web("white-space", "nowrap"), only_web("cursor", "default")),
            rule(".context-menu .separator:horizontal .line", only_fx("-fx-border-color", "-fx-box-border transparent transparent transparent"),
                only_fx("-fx-border-insets", "1 0 0 0"), only_web("border-top", "1px solid var(--fx-box-border)"), only_web("border-bottom", "0")),
            rule(".context-menu > .scroll-arrow", pad("0.416667em 0.416667em 0.416667em 0.416667em"), background_color(TRANSPARENT)),
            rule(".context-menu > .scroll-arrow:hover", background(SELECTION_BAR), background_color(BACKGROUND), text_fill(TEXT_BACKGROUND_COLOR)),
            rule(".menu", background_color(TRANSPARENT), padding(0.333333, 0.666667, 0.333333, 0.666667)),
            rule(arrow, pad("0.458em 0.167em 0.458em 0.167em"), background_color(MARK_COLOR), shape("M0,-4L4,0L0,4Z", 0, -4, 4, 8),
                only_fx("-fx-scale-shape", "false"), only_web("padding", "0"), only_web("width", "4px"), only_web("height", "8px")),
            rule(".menu:focused > .right-container > .arrow", background_color(focusedMark)),
            rule(".menu-up-arrow", pad("0.666667em 0.416667em 0.0em 0.416667em"), background_color(derive(COLOR, -0.02)), shape("M0 1 L1 1 L.5 0 Z", 0, 0, 1, 1),
                only_fx("-fx-effect", "innershadow( two-pass-box , rgba(0,0,0,0.6) , 4, 0.0 , 0 , 1 )")),
            rule(".menu-down-arrow", background_color(derive(COLOR, -0.02)), pad("0.666667em 0.416667em 0.0em 0.416667em"), shape("M0 0 L1 0 L.5 1 Z", 0, 0, 1, 1),
                only_fx("-fx-effect", "innershadow( two-pass-box , rgba(0,0,0,0.6) , 4, 0.0 , 0 , 1 )")),
            rule(item, background_color(TRANSPARENT), padding(0.333333, 0.41777, 0.333333, 0.41777), only_web("display", "flex"),
                only_web("align-items", "center"), only_web("outline", "none"), only_web("line-height", "17px")),
            rule(null, ".menu-item > .separator", only_web("flex", "1")),
            rule(null, ".context-menu > .separator-menu-item", only_web("padding", "0.166667em 0.416667em")),
            rule(item + " > .left-container", pad("0.458em 0.791em 0.458em 0.458em")),
            rule(null, ".context-menu:not([data-fx~=\"marks\"]) > .menu-item > .left-container, .menu-item:not(.menu) > .right-container", only_web("display", "none")),
            rule(null, ".menu-item > .left-container > div", only_web("width", "10px"), only_web("height", "10px"), only_web("margin", "-5px")),
            rule(item + " > .graphic-container", ".menu-item > .graphic", pad("0em 0.333em 0em 0em")),
            rule(item + " >.label", ".menu-item > .text", pad("0em 0.5em 0em 0em"), text_fill(TEXT_BASE_COLOR), only_web("flex", "1")),
            rule(item + ":focused", ".menu-item:focus-within, .menu-item.menu[data-fx~=\"showing\"]", background(SELECTION_BAR), background_color(BACKGROUND),
                text_fill(TEXT_BACKGROUND_COLOR)),
            rule(item + ":focused > .label", ".menu-item:focus-within > .text, .menu-item.menu[data-fx~=\"showing\"] > .text", text_fill(focusedText)),
            rule(item + " > .right-container", pad("0em 0em 0em 0.5em")),
            rule(".radio-menu-item:checked" + mark + ".radio", background_color(MARK_COLOR), shape(TICK, 0, 0, 10, 10), only_fx("-fx-scale-shape", "false")),
            rule(".radio-menu-item:focused:checked" + mark + ".radio", background_color(focusedMark)),
            rule(".check-menu-item:checked" + mark + ".check", background_color(MARK_COLOR), shape(TICK, 0, 0, 10, 10), only_fx("-fx-scale-shape", "false")),
            rule(".check-menu-item:focused:checked" + mark + ".check", background_color(focusedMark)),
            rule(".context-menu:show-mnemonics > .mnemonic-underline, .menu:show-mnemonics > .mnemonic-underline, .menu-item:show-mnemonics > .mnemonic-underline",
                only_fx("-fx-stroke", "-fx-text-base-color")),
            rule(".menu-item:hover .label:show-mnemonics > .mnemonic-underline, .menu-item:focused .label:show-mnemonics > .mnemonic-underline",
                only_fx("-fx-stroke", "-fx-focused-text-base-color")),
            disabled(".menu:disabled"),
            disabled(".menu-item:disabled")
        };
    }
}
