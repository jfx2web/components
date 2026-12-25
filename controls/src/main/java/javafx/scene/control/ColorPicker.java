package javafx.scene.control;

import javafx.scene.paint.Color;
import jfx2web.Bind;
import jfx2web.ColorPalette;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ColorPickerCss;

/** A button showing a colour, with a popup of modena's palette and, for a custom colour, the browser's own chooser. */
public class ColorPicker extends ComboBoxBase<Color> {
    public final ObservableList<Color> web_customColors = FXCollections.observableArrayList();
    private ColorPalette palette;

    public ColorPicker() { this(Color.rgb(255, 255, 255)); }

    public ColorPicker(Color color) {
        getStyleClass().add("color-picker");
        Theme.needs("color-picker", ColorPickerCss::rules);
        web_value.set(color);
    }

    /** #rrggbb, with two more digits when the colour is not opaque. */
    public static String web_web(Color c) {
        var opacity = c.getOpacity() >= 1 ? "" : pair(c.getOpacity());
        return "#" + pair(c.getRed()) + pair(c.getGreen()) + pair(c.getBlue()) + opacity;
    }

    private static String pair(double channel) {
        var n = (int) Math.round(channel * 255);
        return (n < 16 ? "0" : "") + Integer.toHexString(n);
    }

    private static String name(Color c) {
        if (c == null) return "";
        var web = web_web(c);
        return web.equals("#ffffff") ? "White" : web.equals("#000000") ? "Black" : web;
    }

    @Override
    void web_prepare() {
        if (palette == null) {
            palette = new ColorPalette(this);
            holder.getChildren().add(palette);
        }
        palette.refresh();
    }

    @Override void web_shown() { palette.focusChosen(); }

    @Override
    protected MutableElement_I<?> web_render() {
        var fill = web_value.map(ColorPicker::web_web).orElse("transparent");
        var name = Bindings.createStringBinding(() -> name(getValue()), web_value);
        return div(attr("tabindex", "0"), attr("role", "combobox"), Bind.pseudoClass("showing", popup.showingProperty()), Bind.attr("aria-expanded", popup.showingProperty()),
            span(class_("label color-picker-label"),
                span(class_("picker-color"), span(class_("picker-color-rect"), Bind.style("background-color", fill))),
                span(class_("text"), Bind.text(name))),
            span(class_("arrow-button"), span(class_("arrow"))), Bind.element("color", this::web_listen));
    }

    public final ObservableList<Color> getCustomColors() { return web_customColors; }
}
