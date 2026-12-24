package jfx2web;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** The items of a list, one after another. */
public class ListSpinnerValueFactory<T> extends SpinnerValueFactory<T> {
    final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items");
    private final ListChangeListener<T> changed = c -> keepInList();
    private int at;

    public ListSpinnerValueFactory(ObservableList<T> items) {
        converter.set(new Converter<>(String::valueOf, this::named));
        this.items.addListener((o, was, now) -> {
            if (was != null) was.removeListener(changed);
            if (now != null) now.addListener(changed);
            at = 0;
            value.set(now == null || now.isEmpty() ? null : now.get(0));
        });
        this.items.set(items);
    }

    /** The item that shows as this text; the value stays if there is none. */
    private T named(String text) {
        for (var item : items.get()) if (String.valueOf(item).equals(text)) return item;
        return getValue();
    }

    private void keepInList() {
        var list = items.get();
        if (list.contains(getValue())) return;
        at = Math.max(0, Math.min(at, list.size() - 1));
        value.set(list.isEmpty() ? null : list.get(at));
    }

    @Override public void increment(int steps) { step(steps); }
    @Override public void decrement(int steps) { step(-steps); }

    private void step(int steps) {
        var list = items.get();
        if (list == null || list.isEmpty()) return;
        var now = list.indexOf(getValue());
        var next = (now < 0 ? at : now) + steps;
        at = isWrapAround() ? Math.floorMod(next, list.size()) : Math.max(0, Math.min(list.size() - 1, next));
        value.set(list.get(at));
    }

    public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
    public final ObservableList<T> getItems() { return items.get(); }
    public final void setItems(ObservableList<T> v) { items.set(v); }
}
