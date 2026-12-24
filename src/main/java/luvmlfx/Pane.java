package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;

/** A parent whose children list is public, as in JavaFX's Pane. By itself it puts each child at its layoutX and layoutY. */
public class Pane extends Region {
    /** Set by this class's own element: the layout panes render their own and place children their way. */
    private boolean absolute;

    public Pane(Node... nodes) { children.addAll(nodes); }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override public ObservableList<Node> getChildren() { return children; }

    @Override
    protected void place(Node child) {
        if (!absolute) return;
        set(child, "position", "absolute");
        set(child, "left", child.getLayoutX() + "px");
        set(child, "top", child.getLayoutY() + "px");
    }

    @Override
    protected MutableElement_I<?> render() {
        absolute = true;
        getStyleClass().add("pane");
        return div(styleAttr("position:relative"), childrenFragment());
    }
}
