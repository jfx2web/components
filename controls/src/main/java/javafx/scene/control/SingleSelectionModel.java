package javafx.scene.control;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;

/** The one selected item of a list, such as the tab of a {@link TabPane}. */
public class SingleSelectionModel<T> {
    private final java.util.function.Supplier<ObservableList<T>> list;
    final ReadOnlyObjectWrapper<T> selectedItem = new ReadOnlyObjectWrapper<>(this, "selectedItem");
    final ReadOnlyIntegerWrapper selectedIndex = new ReadOnlyIntegerWrapper(this, "selectedIndex", -1);

    SingleSelectionModel(ObservableList<T> items) { this(() -> items); }

    SingleSelectionModel(java.util.function.Supplier<ObservableList<T>> list) { this.list = list; }

    private ObservableList<T> items() { return list.get(); }

    /** A selection that is a control's value: each follows the other. */
    static <T> SingleSelectionModel<T> web_of(java.util.function.Supplier<ObservableList<T>> list, javafx.beans.property.ObjectProperty<T> value) {
        var model = new SingleSelectionModel<T>(list);
        model.follow(value.get());
        value.addListener((o, was, now) -> model.follow(now));
        model.selectedItem.addListener((o, was, now) -> { if (now != null && !value.isBound()) value.set(now); });
        return model;
    }

    private void follow(T value) {
        if (value == null) clearSelection();
        else if (getSelectedItem() != value) {
            selectedIndex.set(items().indexOf(value));
            selectedItem.set(value);
        }
    }

    public void select(int index) {
        if (index < 0 || index >= items().size()) return;
        selectedIndex.set(index);
        selectedItem.set(items().get(index));
    }

    public void select(T item) { select(items().indexOf(item)); }
    public void clearSelection() { selectedIndex.set(-1); selectedItem.set(null); }
    public void selectFirst() { select(0); }
    public void selectLast() { select(items().size() - 1); }
    public void selectNext() { select(getSelectedIndex() + 1); }
    public void selectPrevious() { select(getSelectedIndex() - 1); }
    public boolean isEmpty() { return getSelectedIndex() < 0; }

    /** After the list changed: the selection stays with its item; if that left, its neighbour is selected. */
    void web_itemsChanged() {
        var at = items().indexOf(getSelectedItem());
        if (at >= 0) selectedIndex.set(at);
        else if (items().isEmpty()) clearSelection();
        else select(Math.max(0, Math.min(getSelectedIndex(), items().size() - 1)));
    }

    public final ReadOnlyObjectProperty<T> selectedItemProperty() { return selectedItem.getReadOnlyProperty(); }
    public final T getSelectedItem() { return selectedItem.get(); }
    public final ReadOnlyIntegerProperty selectedIndexProperty() { return selectedIndex.getReadOnlyProperty(); }
    public final int getSelectedIndex() { return selectedIndex.get(); }
}
