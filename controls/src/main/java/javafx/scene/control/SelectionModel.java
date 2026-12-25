package javafx.scene.control;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/** What is selected, one or several: the last one chosen, and how to choose. */
public abstract class SelectionModel<T> {
    final ReadOnlyObjectWrapper<T> selectedItem = new ReadOnlyObjectWrapper<>(this, "selectedItem");
    final ReadOnlyIntegerWrapper selectedIndex = new ReadOnlyIntegerWrapper(this, "selectedIndex", -1);

    public final ReadOnlyObjectProperty<T> selectedItemProperty() { return selectedItem.getReadOnlyProperty(); }
    public final T getSelectedItem() { return selectedItem.get(); }
    protected final void setSelectedItem(T value) { selectedItem.set(value); }
    public final ReadOnlyIntegerProperty selectedIndexProperty() { return selectedIndex.getReadOnlyProperty(); }
    public final int getSelectedIndex() { return selectedIndex.get(); }
    protected final void setSelectedIndex(int value) { selectedIndex.set(value); }

    public abstract void clearAndSelect(int index);
    public abstract void select(int index);
    public abstract void select(T item);
    public abstract void clearSelection(int index);
    public abstract void clearSelection();
    public abstract boolean isSelected(int index);
    public abstract boolean isEmpty();
    public abstract void selectPrevious();
    public abstract void selectNext();
    public abstract void selectFirst();
    public abstract void selectLast();
}
