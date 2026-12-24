package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A parent whose children list is public, as in JavaFX's Pane. As it is, it lays nothing out: each child sits at its own
 * coordinates plus its layoutX and layoutY. Its subclasses replace that with their layouts.
 */
public class Pane extends Region {
    public Pane(Node... children) {
        if (children.length > 0) this.children.addAll(children);
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override public ObservableList<Node> getChildren() { return children; }

    @Override
    protected void place(Node child) {
        double x = 0, y = 0;
        switch (child) {
            case Graphic g -> {
                x = g.getLayoutX() + g.originX;
                y = g.getLayoutY() + g.originY;
            }
            case Region r -> {
                x = r.getLayoutX();
                y = r.getLayoutY();
            }
            default -> {}
        }
        set(child, "position", "absolute");
        set(child, "left", x + "px");
        set(child, "top", y + "px");
    }

    /** JavaFX's preferred size of a plain pane reaches its furthest child; here that is known for the drawn nodes. */
    @Override
    void arranged(JSObject box) {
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
    protected MutableElement_I<?> render() { return div(styleAttr("position:relative"), childrenFragment()); }
}
