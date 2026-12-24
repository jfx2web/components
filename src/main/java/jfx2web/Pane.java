package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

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
        // a shape is drawn at its own coordinates: its element begins where its bounds do
        var drawn = child instanceof Graphic g ? g : null;
        set(child, "left", child.getLayoutX() + (drawn == null ? 0 : drawn.originX) + "px");
        set(child, "top", child.getLayoutY() + (drawn == null ? 0 : drawn.originY) + "px");
    }

    /** JavaFX's preferred size of a plain pane reaches its furthest child; here that is known for the drawn nodes. */
    @Override
    void arranged(JSObject box) {
        if (!absolute) return;
        double width = 0, height = 0;
        for (var child : children)
            if (child instanceof Graphic g && g.placed.contains("position")) {
                width = Math.max(width, g.getLayoutX() + g.spanX);
                height = Math.max(height, g.getLayoutY() + g.spanY);
            }
        if (width > 0 && getMinWidth() == USE_COMPUTED_SIZE) Dom.style(box, "min-width", width + "px");
        if (height > 0 && getMinHeight() == USE_COMPUTED_SIZE) Dom.style(box, "min-height", height + "px");
    }

    @Override
    protected MutableElement_I<?> render() {
        absolute = true;
        getStyleClass().add("pane");
        return div(styleAttr("position:relative"), childrenFragment());
    }
}
