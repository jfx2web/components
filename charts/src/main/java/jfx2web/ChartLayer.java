package jfx2web;

import javafx.scene.Node;
import javafx.scene.layout.Pane;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/** The pane of a chart's values: each child at its layoutX and layoutY, and nothing measured. */
public final class ChartLayer extends Pane {
    public ChartLayer() { getStyleClass().add("plot-content"); }

    @Override
    protected void web_place(Node child) { web_absolutely(child); }

    @Override protected void web_arranged(JSObject box) {}

    @Override
    protected MutableElement_I<?> web_render() { return div(styleAttr("position:absolute;left:0;top:0"), web_childrenFragment()); }
}
