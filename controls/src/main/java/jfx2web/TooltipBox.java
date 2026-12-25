package jfx2web;

import javafx.scene.control.Labeled;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** What a {@link Tooltip} shows. */
public final class TooltipBox extends Labeled {
    public TooltipBox() {
        super("");
        getStyleClass().add("tooltip");
    }

    @Override
    protected MutableElement_I<?> web_render() { return div(attr("role", "tooltip"), web_content()); }
}
