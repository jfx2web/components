package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.Hyperlink;

import javafx.beans.property.*;

/** The details of a dialog: the link that opens them and the box they are in. */
public final class Disclosed {
    public final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "expandableContent");
    public final BooleanProperty expanded = new SimpleBooleanProperty(this, "expanded");
    public final Slot holder = new Slot("expandable-content", luvml.A.styleAttr("grid-column:1/-1;padding:0 10px")).display("grid");
    public final Hyperlink link = new Hyperlink("Show Details");

    public Disclosed() {
        link.getStyleClass().addAll("details-button", "more");
        link.setOnAction(e -> expanded.set(!expanded.get()));
        content.addListener((o, was, now) -> holder.show(now));
        expanded.addListener((o, was, now) -> show(now));
        show(false);
    }

    private void show(boolean open) {
        holder.setManaged(open);
        link.setText(open ? "Hide Details" : "Show Details");
        link.getStyleClass().remove(open ? "more" : "less");
        link.getStyleClass().add(open ? "less" : "more");
    }
}
