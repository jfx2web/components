package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/**
 * Children held at distances from the edges: absolute positions from the anchors. The pane takes no size from its
 * children (give it one, or a parent that stretches it).
 */
public class AnchorPane extends Pane {
    public AnchorPane(Node... children) {
        getStyleClass().add("anchor-pane");
        getChildren().addAll(children);
    }

    public static void setTopAnchor(Node child, Double value) { child.at.top = value; child.constrained(); }
    public static void setRightAnchor(Node child, Double value) { child.at.right = value; child.constrained(); }
    public static void setBottomAnchor(Node child, Double value) { child.at.bottom = value; child.constrained(); }
    public static void setLeftAnchor(Node child, Double value) { child.at.left = value; child.constrained(); }

    @Override
    protected void place(Node child) {
        var at = child.at;
        set(child, "position", "absolute");
        set(child, "top", px(at.top));
        set(child, "right", px(at.right));
        set(child, "bottom", px(at.bottom));
        set(child, "left", px(at.left));
        // inputs and buttons do not stretch between two edges by themselves
        set(child, "width", at.left != null && at.right != null ? "calc(100% - " + (at.left + at.right) + "px)" : null);
        set(child, "height", at.top != null && at.bottom != null ? "calc(100% - " + (at.top + at.bottom) + "px)" : null);
        set(child, "box-sizing", "border-box");
    }

    private static String px(Double value) { return value == null ? null : value + "px"; }

    @Override
    protected MutableElement_I<?> render() { return div(styleAttr("position:relative"), childrenFragment()); }
}
