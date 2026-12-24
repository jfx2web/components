package luvmlfx;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleObjectProperty;

/**
 * A view's slot for one item. Override {@link #updateItem} as in JavaFX, calling super first: a view makes only as many
 * cells as it shows and hands them other items as it scrolls, so everything a cell shows is set (and unset when empty) there.
 */
public abstract class Cell<T> extends Labeled {
    final ObjectProperty<T> item = new SimpleObjectProperty<>(this, "item");
    final ReadOnlyBooleanWrapper empty = new ReadOnlyBooleanWrapper(this, "empty", true);
    final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(this, "selected");

    public Cell() {
        super("");
        getStyleClass().add("cell");
        selected.addListener((o, was, now) -> {
            if (now) getStyleClass().add("selected");
            else getStyleClass().remove("selected");
        });
    }

    protected void updateItem(T item, boolean empty) {
        this.item.set(item);
        this.empty.set(empty);
    }

    public final ObjectProperty<T> itemProperty() { return item; }
    public final T getItem() { return item.get(); }
    public final ReadOnlyBooleanProperty emptyProperty() { return empty.getReadOnlyProperty(); }
    public final boolean isEmpty() { return empty.get(); }
    public final ReadOnlyBooleanProperty selectedProperty() { return selected.getReadOnlyProperty(); }
    public final boolean isSelected() { return selected.get(); }
}
