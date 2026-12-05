package luvmlfx;

import static luvml.E.*;
import static luvml.Frags.*;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.util.Callback;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A list of items, one {@link ListCell} per item, made by the cell factory. The rows follow the items list: an added,
 * removed or moved item adds, removes or moves only its row. A FilteredList or SortedList works as the items.
 */
public class ListView<T> extends Control {
    final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final List<ListCell<T>> cells = new ArrayList<>();
    final ListChangeListener<T> follower = this::itemsChanged;
    JSObject list;

    public ListView() { this(FXCollections.observableArrayList()); }

    public ListView(ObservableList<T> items) {
        this.items.set(items);
        getStyleClass().add("list-view");
        this.items.addListener((o, was, now) -> {
            if (was != null) was.removeListener(follower);
            if (list == null) return;
            cells.forEach(c -> Dom.remove(c.element));
            cells.clear();
            now.addListener(follower);
            for (var item : now) append(item);
        });
    }

    @Override
    protected MutableElement_I<?> render() {
        var rows = frags();
        for (var item : items.get()) {
            var cell = cell(item);
            cells.add(cell);
            rows.____(cell.fragment());
        }
        return ul(rows, new OnAttach("items", el -> {
            if (list != null) return;
            list = el;
            items.get().addListener(follower);
        }));
    }

    private ListCell<T> cell(T item) {
        var factory = cellFactory.get();
        var cell = factory == null ? new ListCell<T>() : factory.call(this);
        cell.updateItem(item, false);
        return cell;
    }

    private void append(T item) {
        var cell = cell(item);
        cells.add(cell);
        Dom.append(list, Live.create(cell));
    }

    private void itemsChanged(ListChangeListener.Change<? extends T> c) {
        while (c.next()) {
            if (c.wasPermutated()) {
                var moved = new ArrayList<>(cells);
                for (var i = c.getFrom(); i < c.getTo(); i++) moved.set(c.getPermutation(i), cells.get(i));
                cells.clear();
                cells.addAll(moved);
                cells.forEach(cell -> Dom.append(list, cell.element));
                continue;
            }
            if (c.wasRemoved()) for (var i = 0; i < c.getRemovedSize(); i++) Dom.remove(cells.remove(c.getFrom()).element);
            if (c.wasAdded()) for (var i = c.getFrom(); i < c.getTo(); i++) {
                var cell = cell(c.getList().get(i));
                cells.add(i, cell);
                Dom.insert(list, Live.create(cell), i);
            }
        }
    }

    public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
    public final ObservableList<T> getItems() { return items.get(); }
    public final void setItems(ObservableList<T> value) { items.set(value); }
    public final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<ListView<T>, ListCell<T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) { cellFactory.set(value); }
}
