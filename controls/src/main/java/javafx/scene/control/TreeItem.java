package javafx.scene.control;

import javafx.scene.Node;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** A node of a {@link TreeView}: a value, a graphic, whether it is expanded, and its children. */
public class TreeItem<T> {
    final ObjectProperty<T> value = new SimpleObjectProperty<>(this, "value");
    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");
    final BooleanProperty expanded = new SimpleBooleanProperty(this, "expanded");
    final ObservableList<TreeItem<T>> children = FXCollections.observableArrayList();
    /** Told of any change of the shape of the subtree: what a tree view registers on its root. */
    public final List<Runnable> web_watchers = new ArrayList<>();
    TreeItem<T> parent;

    public TreeItem() { this(null); }

    public TreeItem(T value) { this(value, null); }

    public TreeItem(T value, Node graphic) {
        this.value.set(value);
        this.graphic.set(graphic);
        expanded.addListener((o, was, now) -> changed());
        children.addListener((ListChangeListener<TreeItem<T>>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) if (gone.parent == this && !children.contains(gone)) gone.parent = null;
                for (var added : c.getAddedSubList()) added.parent = this;
            }
            changed();
        });
    }

    private void changed() {
        for (var item = this; item != null; item = item.parent) for (var watcher : item.web_watchers) watcher.run();
    }

    public boolean isLeaf() { return children.isEmpty(); }
    public final TreeItem<T> getParent() { return parent; }
    public final ObservableList<TreeItem<T>> getChildren() { return children; }
    public final ObjectProperty<T> valueProperty() { return value; }
    public final T getValue() { return value.get(); }
    public final void setValue(T to) { value.set(to); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node to) { graphic.set(to); }
    public final BooleanProperty expandedProperty() { return expanded; }
    public final boolean isExpanded() { return expanded.get(); }
    public final void setExpanded(boolean to) { expanded.set(to); }
    @Override public String toString() { return "TreeItem [ value: " + getValue() + " ]"; }
}
