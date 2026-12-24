package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ColorPickerCss;

/** A button showing a colour, with a popup of modena's palette and, for a custom colour, the browser's own chooser. */
public class ColorPicker extends ComboBoxBase<Color> {
    final ObservableList<Color> customColors = FXCollections.observableArrayList();
    private ColorPalette palette;

    public ColorPicker() { this(Color.rgb(255, 255, 255)); }

    public ColorPicker(Color color) {
        getStyleClass().add("color-picker");
        Theme.needs("color-picker", ColorPickerCss::rules);
        value.set(color);
    }

    /** #rrggbb, with two more digits when the colour is not opaque. */
    static String web(Color c) {
        var opacity = c.getOpacity() >= 1 ? "" : pair(c.getOpacity());
        return "#" + pair(c.getRed()) + pair(c.getGreen()) + pair(c.getBlue()) + opacity;
    }

    private static String pair(double channel) {
        var n = (int) Math.round(channel * 255);
        return (n < 16 ? "0" : "") + Integer.toHexString(n);
    }

    private static String name(Color c) {
        if (c == null) return "";
        var web = web(c);
        return web.equals("#ffffff") ? "White" : web.equals("#000000") ? "Black" : web;
    }

    @Override
    void prepare() {
        if (palette == null) {
            palette = new ColorPalette(this);
            holder.getChildren().add(palette);
        }
        palette.refresh();
    }

    @Override void shown() { palette.focusChosen(); }

    @Override
    protected MutableElement_I<?> render() {
        var fill = value.map(ColorPicker::web).orElse("transparent");
        var name = Bindings.createStringBinding(() -> name(getValue()), value);
        return div(attr("tabindex", "0"), attr("role", "combobox"), Bind.pseudoClass("showing", popup.showingProperty()), Bind.attr("aria-expanded", popup.showingProperty()),
            span(class_("label color-picker-label"),
                span(class_("picker-color"), span(class_("picker-color-rect"), Bind.style("background-color", fill))),
                span(class_("text"), Bind.text(name))),
            span(class_("arrow-button"), span(class_("arrow"))), Bind.element("color", this::listen));
    }

    public final ObservableList<Color> getCustomColors() { return customColors; }
}
