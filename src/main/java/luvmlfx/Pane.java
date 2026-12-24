package luvmlfx;

import javafx.collections.ObservableList;

/** A parent whose children list is public, as in JavaFX's Pane. */
public abstract class Pane extends Region {
    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }
    @Override public ObservableList<Node> getChildren() { return children; }
}
