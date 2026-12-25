package jfx2web;

import javafx.scene.layout.Region;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/**
 * The node of one value: a symbol, a bar, a bubble or a pie slice. A symbol is centred on its place and sized by the
 * stylesheet's padding; the others are given their bounds by the chart.
 */
public final class ChartShape extends Region {
    private final boolean symbol;
    private double width = -1, height = -1;

    public ChartShape(boolean symbol) { this.symbol = symbol; }

    public void bounds(double x, double y, double w, double h) {
        relocate(x, y);
        if (w == width && h == height) return;
        width = w;
        height = h;
        web_whenShown(el -> {
            Dom.style(el, "width", width + "px");
            Dom.style(el, "height", height + "px");
        });
    }

    @Override protected String web_naturalDisplay() { return "block"; }

    /** The chart places its nodes itself, without measuring them first. */
    @Override public void relocate(double x, double y) {
        setLayoutX(x);
        setLayoutY(y);
    }

    /** Region's padding and size bindings are left out: they would override the stylesheet's box sizing. */
    @Override protected void web_decorate(MutableElement_I<?> el) {}

    @Override
    protected MutableElement_I<?> web_render() {
        return div(styleAttr(symbol ? "position:absolute;box-sizing:content-box;transform:translate(-50%,-50%)" : "position:absolute;box-sizing:border-box"));
    }
}
