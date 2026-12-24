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

/** Dialog pane: div.dialog-pane > (div.header-panel, div.graphic-holder > div.graphic-container, .content, div.button-bar > div.container). */
public final class DialogCss {
    private DialogCss() {}

    private static final String JAR = "url(\"com/sun/javafx/scene/control/skin/modena/";

    public static Rule[] rules() {
        var pane = ".dialog-pane";
        var header = pane + ":header .header-panel";
        var details = pane + " > .button-bar > .container > .details-button";
        return all(new Rule[] {
            rule(pane, background_color(BACKGROUND), pad("0"), only_web("display", "grid"), only_web("grid-template-columns", "auto 1fr"),
                only_web("min-width", "360px"), only_web("line-height", "17px")),
            rule(null, ".dialog-pane > .header-panel, .dialog-pane > .button-bar, .dialog-pane[data-fx~=\"header\"] > .content", only_web("grid-column", "1 / -1")),
            rule(null, ".dialog-pane:not(.alert) > .graphic-holder:has(> .graphic-container:empty)", only_web("display", "none")),
            rule(null, ".dialog-pane:not(.alert) > .graphic-holder:has(> .graphic-container:empty) ~ .content", only_web("grid-column", "1 / -1")),
            rule(pane + " > .expandable-content", pad("0.666em")),
            rule(pane + " > .button-bar > .container", pad("0.833em"), only_web("display", "flex"), only_web("justify-content", "flex-end"),
                only_web("gap", "10px")),
            rule(null, ".dialog-pane > .button-bar > .container > .button", only_web("min-width", "75px"), only_web("min-height", "25px")),
            rule(pane + " > .content.label", only_fx("-fx-alignment", "top-left"), pad("1.333em 0.833em 0 0.833em")),
            rule(pane + " > .content", pad("0.833em")),
            rule(pane + ":no-header > * > .graphic-container", pad("0.833em 0 0 0.833em")),
            rule(header, pad("0.833em"), background_color(BOX_BORDER, gradient("to bottom", BACKGROUND, derive(BACKGROUND, 0.3))),
                background_insets(box(0), box(0, 0, 1, 0)), only_web("display", "flex"), only_web("justify-content", "space-between"),
                only_web("align-items", "center")),
            rule(header + " .label", both("-fx-font-size", "font-size", "1.167em"), only_fx("-fx-wrap-text", "true")),
            rule(header + " .graphic-container", pad("0 0 0 0.833em")),
            rule(details, only_fx("-fx-alignment", "baseline-left"), only_fx("-fx-focus-traversable", "false"), pad("0.416em")),
            rule(details + ".more", only_fx("-fx-graphic", JAR + "dialog-more-details.png\")")),
            rule(details + ".less", only_fx("-fx-graphic", JAR + "dialog-fewer-details.png\")")),
            rule(details + ":hover", both("-fx-underline", "text-decoration", "true")),
            rule(".alert.confirmation.dialog-pane, .text-input-dialog.dialog-pane, .choice-dialog.dialog-pane",
                only_fx("-fx-graphic", JAR + "dialog-confirm.png\")")),
            rule(".alert.information.dialog-pane", only_fx("-fx-graphic", JAR + "dialog-information.png\")")),
            rule(".alert.error.dialog-pane", only_fx("-fx-graphic", JAR + "dialog-error.png\")")),
            rule(".alert.warning.dialog-pane", only_fx("-fx-graphic", JAR + "dialog-warning.png\")"))
        }, icons(), window());
    }

    /** Where JavaFX has its alert pictures, a drawn disc. */
    private static Rule[] icons() {
        var icon = " .graphic-container:empty::before";
        return new Rule[] {
            rule(null, ".alert.information" + icon + ", .alert.confirmation" + icon + ", .alert.warning" + icon + ", .alert.error" + icon,
                only_web("display", "grid"), only_web("place-items", "center"), only_web("width", "48px"), only_web("height", "48px"),
                only_web("border-radius", "50%"), only_web("color", "#fff"), only_web("font", "bold 30px \"Segoe UI\", sans-serif")),
            rule(null, ".alert.information" + icon, only_web("content", "\"i\""), only_web("background", "#3a84c6")),
            rule(null, ".alert.confirmation" + icon, only_web("content", "\"?\""), only_web("background", "#3a84c6")),
            rule(null, ".alert.warning" + icon, only_web("content", "\"!\""), only_web("background", "#e8a317")),
            rule(null, ".alert.error" + icon, only_web("content", "\"\\2715\""), only_web("background", "#c9302c"))
        };
    }

    /** The window JavaFX gets from the desktop: the dialog element with a title bar. */
    private static Rule[] window() {
        return new Rule[] {
            rule(null, ".dialog-stage", only_web("padding", "0"), only_web("border", "1px solid var(--fx-box-border)"),
                only_web("background", "var(--fx-background)"), only_web("color", "inherit"), only_web("box-shadow", "0 8px 24px rgba(0, 0, 0, 0.3)")),
            rule(null, ".dialog-stage::backdrop", only_web("background", "rgba(0, 0, 0, 0.15)")),
            rule(null, ".dialog-title", only_web("display", "flex"), only_web("justify-content", "space-between"), only_web("align-items", "center"),
                only_web("padding", "0 0 0 10px"), only_web("background", "#fff"), only_web("color", "#000")),
            rule(null, ".dialog-close", only_web("border", "0"), only_web("background", "none"), only_web("font", "inherit"), only_web("width", "40px"),
                only_web("height", "28px")),
            rule(null, ".dialog-close::after", only_web("content", "\"\\2715\"")),
            rule(null, ".dialog-close:hover", only_web("background", "#c42b1c"), only_web("color", "#fff"))
        };
    }
}
