package jfx2web;

import java.util.function.IntConsumer;
import java.util.function.Supplier;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/**
 * What is selected in a {@link ListView}, {@link TableView} or {@link TreeView}: one item, or several with
 * {@link SelectionMode#MULTIPLE}. The selection stays with its items when the list changes; an item that leaves the list
 * (removed, filtered out) is no longer selected.
 */
public class MultipleSelectionModel<T> {
    final Supplier<ObservableList<T>> items;
    final Selected<T> picked = new Selected<>();
    final ObjectProperty<SelectionMode> selectionMode = new SimpleObjectProperty<>(this, "selectionMode", SelectionMode.SINGLE);
    final ReadOnlyObjectWrapper<T> selectedItem = new ReadOnlyObjectWrapper<>(this, "selectedItem");
    final ReadOnlyIntegerWrapper selectedIndex = new ReadOnlyIntegerWrapper(this, "selectedIndex", -1);
    private final ObservableList<Integer> indices = FXCollections.observableArrayList();
    private final ObservableList<T> chosen = FXCollections.observableArrayList();
    /** The selectedIndex to be, the row the keyboard is on, and where a Shift range starts. */
    int current = -1, focus = -1, anchor = -1;
    /** The view marks its rows again, and scrolls a row into view. */
    Runnable changed = () -> {};
    IntConsumer reveal = i -> {};

    MultipleSelectionModel(Supplier<ObservableList<T>> items) {
        this.items = items;
        selectionMode.addListener((o, was, now) -> {
            if (now == SelectionMode.SINGLE && current >= 0) clearAndSelect(current);
        });
    }

    private boolean valid(int i) { return i >= 0 && i < items.get().size(); }
    private boolean multiple() { return getSelectionMode() == SelectionMode.MULTIPLE; }

    /** Selects the row (as well as the others, when multiple); an index outside the list clears the selection. */
    public void select(int index) {
        if (!valid(index)) { clearSelection(); return; }
        if (!multiple()) picked.clear();
        picked.add(index, items.get().get(index));
        anchor = index;
        moved(index, index);
    }

    public void select(T item) { select(items.get().indexOf(item)); }

    public void clearAndSelect(int index) {
        picked.clear();
        select(index);
    }

    public void clearSelection(int index) {
        picked.remove(index);
        current = current == index ? picked.last() : current;
        publish();
    }

    public void clearSelection() {
        picked.clear();
        current = focus = anchor = -1;
        publish();
    }

    /** Rows start (inclusive) to end (exclusive), in either direction; only the last one when single. */
    public void selectRange(int start, int end) {
        if (start == end) return;
        var step = start < end ? 1 : -1;
        var last = -1;
        for (var i = start; i != end; i += step) {
            if (!valid(i)) continue;
            if (multiple()) picked.add(i, items.get().get(i));
            last = i;
        }
        if (last < 0) return;
        if (!multiple()) picked.put(last, items.get().get(last));
        moved(last, last);
    }

    public void selectAll() { if (multiple()) selectRange(0, items.get().size()); }

    /** Shift click and Shift with the arrows: from the anchor to here. */
    void extend(int to) {
        if (!valid(to)) return;
        var from = valid(anchor) ? anchor : to;
        picked.clear();
        selectRange(from, to + (to >= from ? 1 : -1));
        anchor = from;
    }

    /** Ctrl with the arrows: the keyboard moves, the selection stays. */
    void focusOn(int index) {
        if (!valid(index)) return;
        focus = index;
        changed.run();
        reveal.accept(index);
    }

    private void moved(int selected, int focused) {
        current = selected;
        focus = focused;
        var was = getSelectedItem();
        publish();
        if (was != getSelectedItem() || multiple()) reveal.accept(focus);
    }

    public void selectFirst() { if (!items.get().isEmpty()) select(0); }
    public void selectLast() { if (!items.get().isEmpty()) select(items.get().size() - 1); }
    public void selectNext() { if (getSelectedIndex() < items.get().size() - 1) select(getSelectedIndex() + 1); }
    public void selectPrevious() { if (getSelectedIndex() > 0) select(getSelectedIndex() - 1); else if (isEmpty()) selectLast(); }
    public boolean isSelected(int index) { return picked.contains(index); }
    public boolean isEmpty() { return picked.isEmpty(); }

    /** After the list changed, before the view lays its rows out again and {@link #publish} follows. */
    void follow(ListChangeListener.Change<? extends T> change) {
        var at = picked.follow(change, items.get(), current, focus, anchor);
        current = at[0] >= 0 && picked.contains(at[0]) ? at[0] : picked.last();
        focus = at[1] >= 0 ? at[1] : current;
        anchor = at[2];
    }

    /** The rows first, then the properties, so that a listener of the app finds the view already marked. */
    void publish() {
        changed.run();
        picked.copyTo(indices, chosen);
        selectedIndex.set(current);
        selectedItem.set(current < 0 ? null : picked.get(current));
    }

    public final ObservableList<Integer> getSelectedIndices() { return FXCollections.unmodifiableObservableList(indices); }
    public final ObservableList<T> getSelectedItems() { return FXCollections.unmodifiableObservableList(chosen); }
    public final ObjectProperty<SelectionMode> selectionModeProperty() { return selectionMode; }
    public final SelectionMode getSelectionMode() { return selectionMode.get(); }
    public final void setSelectionMode(SelectionMode value) { selectionMode.set(value); }
    public final ReadOnlyObjectProperty<T> selectedItemProperty() { return selectedItem.getReadOnlyProperty(); }
    public final T getSelectedItem() { return selectedItem.get(); }
    public final ReadOnlyIntegerProperty selectedIndexProperty() { return selectedIndex.getReadOnlyProperty(); }
    public final int getSelectedIndex() { return selectedIndex.get(); }
}
