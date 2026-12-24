package jfx2web;

import javafx.beans.property.*;

/** The details of a dialog: the link that opens them and the box they are in. */
final class Disclosed {
    final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "expandableContent");
    final BooleanProperty expanded = new SimpleBooleanProperty(this, "expanded");
    final Slot holder = new Slot("expandable-content", luvml.A.styleAttr("grid-column:1/-1;padding:0 10px")).display("grid");
    final Hyperlink link = new Hyperlink("Show Details");

    Disclosed() {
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
