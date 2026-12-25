package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** "Custom Color…" under the palette: opens the browser's own colour chooser, from a hidden input of type color. */
final class CustomColorLink extends Node {
    final ColorPalette palette;
    private JSObject input;

    CustomColorLink(ColorPalette palette) {
        this.palette = palette;
        getStyleClass().add("custom-color");
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(button(typeButton(), class_("custom-color-link"), text("Custom Color…"), onclick(this::choose)),
            input(attr("type", "color"), attr("tabindex", "-1"), attr("aria-label", "custom colour"), Bind.element("chooser", this::listen)));
    }

    private void choose() {
        var now = palette.picker.getValue();
        FieldDom.chooseColor(input, ColorPicker.web_web(now == null ? Color.rgb(0, 0, 0) : now).substring(0, 7));
    }

    private void listen(JSObject el) {
        input = el;
        PopupDom.listen(el, "change", e -> palette.add(Color.web(FieldDom.value(el))));
    }
}
