package luvmlfx;

import static luvml.A.*;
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
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;
import luvsfx.modena.ListViewCss;

/**
 * A list of items, one {@link ListCell} per item, made by the cell factory. The rows follow the items list: an added,
 * removed or moved item adds, removes or moves only its row. A FilteredList or SortedList works as the items.
 * A click selects a row; with the list focused, arrow keys, Home and End move the selection.
 */
public class ListView<T> extends Control {
    final ObjectProperty<ObservableList<T>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactory = new SimpleObjectProperty<>(this, "cellFactory");
    final MultipleSelectionModel<T> selection = new MultipleSelectionModel<>(this);
    final List<ListCell<T>> cells = new ArrayList<>();
    final ListChangeListener<T> follower = this::itemsChanged;
    JSObject list;

    public ListView() { this(FXCollections.observableArrayList()); }

    public ListView(ObservableList<T> items) {
        this.items.set(items);
        getStyleClass().add("list-view");
        Theme.needs("list-view", ListViewCss::rules);
        this.items.addListener((o, was, now) -> {
            if (was != null) was.removeListener(follower);
            selection.clearSelection();
            if (list == null) return;
            cells.forEach(c -> Dom.remove(c.element));
            cells.clear();
            now.addListener(follower);
            for (var item : now) {
                var cell = cell(item);
                cells.add(cell);
                Dom.append(list, Live.create(cell));
            }
            number();
        });
        selection.selectedItemProperty().addListener((o, was, now) -> {
            mark(was, false);
            var cell = mark(now, true);
            if (cell != null) Dom.scrollIntoView(cell.element);
        });
    }

    @Override protected boolean fillsWidth() { return true; }
    @Override protected boolean fillsHeight() { return true; }

    @Override
    protected MutableElement_I<?> render() {
        var rows = frags();
        for (var item : items.get()) {
            var cell = cell(item);
            cells.add(cell);
            rows.____(cell.fragment());
        }
        number();
        return ul(attr("tabindex", "0"), rows, onkeydown(this::key), new OnAttach("items", el -> {
            if (list != null) return;
            list = el;
            items.get().addListener(follower);
        }));
    }

    private void key(DomEvent e) {
        switch (e.key()) {
            case "ArrowDown" -> selection.selectNext();
            case "ArrowUp" -> selection.selectPrevious();
            case "Home" -> selection.selectFirst();
            case "End" -> selection.selectLast();
            default -> { return; }
        }
        e.preventDefault();
    }

    private ListCell<T> cell(T item) {
        var factory = cellFactory.get();
        var cell = factory == null ? new ListCell<T>() : factory.call(this);
        cell.listView = this;
        cell.updateItem(item, false);
        cell.selected.set(item != null && item == selection.getSelectedItem());
        return cell;
    }

    private ListCell<T> mark(T item, boolean selected) {
        if (item == null) return null;
        for (var cell : cells) if (cell.getItem() == item) { cell.selected.set(selected); return cell; }
        return null;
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
        number();
        selection.itemsChanged();
    }

    /** Each row knows its place, for the stripes. */
    private void number() { for (var i = 0; i < cells.size(); i++) cells.get(i).index.set(i); }

    public final MultipleSelectionModel<T> getSelectionModel() { return selection; }
    public final ObjectProperty<ObservableList<T>> itemsProperty() { return items; }
    public final ObservableList<T> getItems() { return items.get(); }
    public final void setItems(ObservableList<T> value) { items.set(value); }
    public final ObjectProperty<Callback<ListView<T>, ListCell<T>>> cellFactoryProperty() { return cellFactory; }
    public final Callback<ListView<T>, ListCell<T>> getCellFactory() { return cellFactory.get(); }
    public final void setCellFactory(Callback<ListView<T>, ListCell<T>> value) { cellFactory.set(value); }
}
