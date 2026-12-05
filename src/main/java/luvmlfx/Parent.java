package luvmlfx;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvml.Frags;
import luvx.Frag_I;
import org.teavm.jso.JSObject;

/** A node with children. The DOM follows {@link #getChildren()}: adding, removing or reordering children after it is shown moves only those elements. */
public abstract class Parent extends Node {
    final ObservableList<Node> children = FXCollections.observableArrayList();

    protected ObservableList<Node> getChildren() { return children; }

    /** The children as they are now, plus the binding that keeps the element's children in step with the list. */
    protected final Frag_I<?> childrenFragment() {
        var now = Frags.frags();
        for (var child : children) now.____(child.fragment());
        now.____(new OnAttach("children", this::follow));
        return now;
    }

    /** Lays one child out in this parent once its element exists (VBox and HBox stretch the children that fill). */
    protected void place(Node child) { }

    private void follow(JSObject el) {
        if (Dom.bound(el, "children")) return;
        Dom.markBound(el, "children");
        children.forEach(this::place);
        children.addListener((ListChangeListener<Node>) c -> {
            while (c.next()) {
                if (c.wasPermutated()) for (var child : children) Dom.append(el, child.element);
                for (var gone : c.getRemoved()) Dom.remove(gone.element);
                if (c.wasAdded()) for (var i = c.getFrom(); i < c.getTo(); i++) {
                    Dom.insert(el, Live.create(children.get(i)), i);
                    place(children.get(i));
                }
            }
        });
    }
}
