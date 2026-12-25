package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvx.mutable.MutableElement_I;

/** One colour of a palette. */
final class ColorSquare extends Node {
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected");
    final ColorPalette palette;
    final Color color;

    ColorSquare(ColorPalette palette, Color color) {
        this.palette = palette;
        this.color = color;
        getStyleClass().add("color-square");
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var web = ColorPicker.web_web(color);
        return div(attr("tabindex", "-1"), attr("title", web), attr("aria-label", web), Bind.pseudoClass("selected", selected), onclick(() -> palette.pick(color)),
            div(class_("color-rect"), styleAttr("background-color:" + web)));
    }
}
