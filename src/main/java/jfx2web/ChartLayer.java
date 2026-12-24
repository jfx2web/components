package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The pane of a chart's values: each child at its layoutX and layoutY, and nothing measured. */
final class ChartLayer extends Pane {
    ChartLayer() { getStyleClass().add("plot-content"); }

    @Override
    protected void place(Node child) { absolutely(child); }

    @Override protected void arranged(JSObject box) {}

    @Override
    protected MutableElement_I<?> render() { return div(styleAttr("position:absolute;left:0;top:0"), childrenFragment()); }
}
