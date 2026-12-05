package luvmlfx;

import javafx.collections.ObservableList;

/** A parent whose children list is public, as in JavaFX's Pane. */
public abstract class Pane extends Parent {
    @Override public ObservableList<Node> getChildren() { return children; }
}
