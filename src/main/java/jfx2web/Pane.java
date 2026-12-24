package jfx2web;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;

/** A parent whose children list is public, as in JavaFX's Pane. By itself it puts each child at its layoutX and layoutY. */
public class Pane extends Region {
    public Pane(Node... nodes) { children.addAll(nodes); }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override public ObservableList<Node> getChildren() { return children; }

    /** The layout panes render their own element and place children their way; this class's own is a Region's. */
    @Override
    protected MutableElement_I<?> render() {
        getStyleClass().add("pane");
        return super.render();
    }
}
