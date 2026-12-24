package jfx2web;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 * A view's slot for one item. Override {@link #updateItem} as in JavaFX, calling super first: a view makes only as many
 * cells as it shows and hands them other items as it scrolls, so everything a cell shows is set (and unset when empty) there.
 */
public abstract class Cell<T> extends Labeled {
    final ObjectProperty<T> item = new SimpleObjectProperty<>(this, "item");
    final ReadOnlyBooleanWrapper empty = new ReadOnlyBooleanWrapper(this, "empty", true);
    final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(this, "selected");

    final BooleanProperty editable = new SimpleBooleanProperty(this, "editable", true);
    final ReadOnlyBooleanWrapper editing = new ReadOnlyBooleanWrapper(this, "editing");

    public Cell() {
        super("");
        getStyleClass().add("cell");
        selected.addListener((o, was, now) -> {
            if (now) getStyleClass().add("selected");
            else getStyleClass().remove("selected");
        });
    }

    @Override boolean flex() { return true; }

    protected void updateItem(T item, boolean empty) {
        this.item.set(item);
        this.empty.set(empty);
    }

    /** Starts editing, when the cell and its view allow it: override to show an editor, calling super first and checking {@link #isEditing}. */
    public void startEdit() { if (isEditable() && !isEmpty()) editing.set(true); }
    public void cancelEdit() { editing.set(false); }
    public void commitEdit(T value) { editing.set(false); }

    /** Whether Enter or F2 on a row may start this cell's editor. */
    boolean keyboardEditable() { return true; }

    public final BooleanProperty editableProperty() { return editable; }
    public final boolean isEditable() { return editable.get(); }
    public final void setEditable(boolean value) { editable.set(value); }
    public final ReadOnlyBooleanProperty editingProperty() { return editing.getReadOnlyProperty(); }
    public final boolean isEditing() { return editing.get(); }
    public final ObjectProperty<T> itemProperty() { return item; }
    public final T getItem() { return item.get(); }
    public final ReadOnlyBooleanProperty emptyProperty() { return empty.getReadOnlyProperty(); }
    public final boolean isEmpty() { return empty.get(); }
    public final ReadOnlyBooleanProperty selectedProperty() { return selected.getReadOnlyProperty(); }
    public final boolean isSelected() { return selected.get(); }
}
