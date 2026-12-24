package jfx2web;

import java.util.Collection;
import javafx.collections.ObservableList;

/** Children at their own coordinates; the group's size is what they cover, negative coordinates included. */
public class Group extends Parent {
    public Group() { getStyleClass().add("group"); }

    public Group(Node... children) {
        this();
        getChildren().addAll(children);
    }

    public Group(Collection<Node> children) {
        this();
        getChildren().addAll(children);
    }

    @Override public ObservableList<Node> getChildren() { return children; }
}
