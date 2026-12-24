package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children on top of each other, later ones above: a CSS grid with every child in its one cell. */
public class StackPane extends Pane {
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.CENTER);

    public StackPane(Node... children) {
        getStyleClass().add("stack-pane");
        alignment.addListener((o, was, now) -> relayoutAll());
        getChildren().addAll(children);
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
        var pos = child.at.alignment != null ? child.at.alignment : alignment.get();
        set(child, "grid-area", "1 / 1");
        // an effect or opacity lifts an element over its later neighbours unless each is a layer of its own
        set(child, "z-index", "0");
        Cells.align(this, child, pos.horizontal, pos.vertical);
    }

    @Override
    protected MutableElement_I<?> render() {
        return div(styleAttr("grid-template-columns:minmax(0,1fr);grid-template-rows:minmax(0,1fr)"), childrenFragment());
    }

    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
