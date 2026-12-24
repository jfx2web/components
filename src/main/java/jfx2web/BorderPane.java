package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import java.util.stream.Stream;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Top, bottom, left, right and center: a CSS grid of five areas, the center taking what the others leave. */
public class BorderPane extends Pane {
    final ObjectProperty<Node> top = slot("top"), left = slot("left"), center = slot("center"), right = slot("right"), bottom = slot("bottom");

    public BorderPane() { getStyleClass().add("border-pane"); }

    public BorderPane(Node center) {
        this();
        setCenter(center);
    }

    public BorderPane(Node center, Node top, Node right, Node bottom, Node left) {
        this(center);
        setTop(top);
        setRight(right);
        setBottom(bottom);
        setLeft(left);
    }

    private ObjectProperty<Node> slot(String name) {
        var property = new SimpleObjectProperty<Node>(this, name);
        property.addListener((o, was, now) -> {
            sync(children, Stream.of(top, left, center, right, bottom).map(ObjectProperty::get).filter(n -> n != null).toList());
            if (now != null) now.constrained();
        });
        return property;
    }

    public static void setAlignment(Node child, Pos value) {
        child.at.alignment = value;
        child.constrained();
    }

    public static void setMargin(Node child, Insets value) {
        child.at.margin = value;
        child.constrained();
    }

    @Override protected String naturalDisplay() { return "grid"; }

    @Override
    protected void place(Node child) {
        var area = child == top.get() ? "top" : child == bottom.get() ? "bottom" : child == left.get() ? "left"
            : child == right.get() ? "right" : child == center.get() ? "center" : null;
        if (area == null) return;
        var pos = child.at.alignment != null ? child.at.alignment : switch (area) {
            case "bottom" -> Pos.BOTTOM_LEFT;
            case "right" -> Pos.TOP_RIGHT;
            case "center" -> Pos.CENTER;
            default -> Pos.TOP_LEFT;
        };
        set(child, "grid-area", area);
        // a child that hangs over its area is under the later children, as in JavaFX
        set(child, "z-index", "0");
        Cells.align(this, child, pos.horizontal, pos.vertical);
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("grid-template-areas:'top top top' 'left center right' 'bottom bottom bottom';"
            + "grid-template-columns:auto minmax(0,1fr) auto;grid-template-rows:auto minmax(0,1fr) auto"), childrenFragment());
    }

    public final ObjectProperty<Node> topProperty() { return top; }
    public final Node getTop() { return top.get(); }
    public final void setTop(Node value) { top.set(value); }
    public final ObjectProperty<Node> bottomProperty() { return bottom; }
    public final Node getBottom() { return bottom.get(); }
    public final void setBottom(Node value) { bottom.set(value); }
    public final ObjectProperty<Node> leftProperty() { return left; }
    public final Node getLeft() { return left.get(); }
    public final void setLeft(Node value) { left.set(value); }
    public final ObjectProperty<Node> rightProperty() { return right; }
    public final Node getRight() { return right.get(); }
    public final void setRight(Node value) { right.set(value); }
    public final ObjectProperty<Node> centerProperty() { return center; }
    public final Node getCenter() { return center.get(); }
    public final void setCenter(Node value) { center.set(value); }
}
