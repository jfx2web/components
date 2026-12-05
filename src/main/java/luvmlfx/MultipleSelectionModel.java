package luvmlfx;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

/** Which item of a {@link ListView} is selected. One at a time for now. When the selected item leaves the list (removed, filtered out), the selection clears. */
public class MultipleSelectionModel<T> {
    final ListView<T> list;
    final ReadOnlyObjectWrapper<T> selectedItem = new ReadOnlyObjectWrapper<>(this, "selectedItem");
    final ReadOnlyIntegerWrapper selectedIndex = new ReadOnlyIntegerWrapper(this, "selectedIndex", -1);

    MultipleSelectionModel(ListView<T> list) { this.list = list; }

    public void select(int index) {
        var items = list.getItems();
        if (index < 0 || index >= items.size()) { clearSelection(); return; }
        selectedIndex.set(index);
        selectedItem.set(items.get(index));
    }

    public void select(T item) { select(list.getItems().indexOf(item)); }
    public void clearSelection() { selectedIndex.set(-1); selectedItem.set(null); }
    public void selectFirst() { if (!list.getItems().isEmpty()) select(0); }
    public void selectLast() { if (!list.getItems().isEmpty()) select(list.getItems().size() - 1); }
    public void selectNext() { if (getSelectedIndex() < list.getItems().size() - 1) select(getSelectedIndex() + 1); }
    public void selectPrevious() { if (getSelectedIndex() > 0) select(getSelectedIndex() - 1); else if (isEmpty()) selectLast(); }
    public boolean isEmpty() { return getSelectedIndex() < 0; }

    void itemsChanged() {
        var item = getSelectedItem();
        if (item == null) return;
        var index = list.getItems().indexOf(item);
        if (index < 0) clearSelection();
        else selectedIndex.set(index);
    }

    public final ReadOnlyObjectProperty<T> selectedItemProperty() { return selectedItem.getReadOnlyProperty(); }
    public final T getSelectedItem() { return selectedItem.get(); }
    public final ReadOnlyIntegerProperty selectedIndexProperty() { return selectedIndex.getReadOnlyProperty(); }
    public final int getSelectedIndex() { return selectedIndex.get(); }
}
