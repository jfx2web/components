package javafx.scene.control;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ToolBarCss;

/** A row (or column) of controls. Where JavaFX moves what does not fit into an overflow menu, this wraps. */
public class ToolBar extends Control {
    final ObjectProperty<Orientation> orientation = new SimpleObjectProperty<>(this, "orientation", Orientation.HORIZONTAL);
    private final Slot container;

    public ToolBar(Node... items) {
        getStyleClass().add("tool-bar");
        Theme.needs("tool-bar", ToolBarCss::rules);
        var across = orientation.map(o -> o == Orientation.HORIZONTAL);
        container = new Slot("container", styleAttr("flex:1;flex-wrap:wrap;align-items:center"),
            Bind.style("flex-direction", across.map(a -> a ? "row" : "column"))).display("flex");
        getChildren().add(container);
        container.getChildren().addAll(items);
    }

    @Override public boolean web_fillsWidth() { return orientation.get() == Orientation.HORIZONTAL; }
    @Override public boolean web_fillsHeight() { return orientation.get() == Orientation.VERTICAL; }

    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected MutableElement_I<?> web_render() {
        var across = orientation.map(o -> o == Orientation.HORIZONTAL);
        return div(Bind.pseudoClass("horizontal", across), Bind.pseudoClass("vertical", across.map(a -> !a)), web_childrenFragment());
    }

    public final ObservableList<Node> getItems() { return container.getChildren(); }
    public final ObjectProperty<Orientation> orientationProperty() { return orientation; }
    public final Orientation getOrientation() { return orientation.get(); }
    public final void setOrientation(Orientation value) { orientation.set(value); }
}
