package javafx.scene.control;

import jfx2web.ColumnView;
import jfx2web.EmptyRows;
import jfx2web.Theme;

import java.util.Comparator;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.TransformationList;
import javafx.util.Callback;
import jfx2web.modena.TableViewCss;

/**
 * A table: a row per item, a {@link TableColumn} per value shown. Headers sort by a click, resize by their edge and are
 * reordered by dragging. For a sorted view of a list, give it a SortedList and bind the list's comparatorProperty to the
 * table's. Only the rows in sight are in the page. Keys and selection as in {@link ListView}; rows are selected, not
 * single cells. In an editable table a double click, Enter or F2 edits.
 */
public class TableView<S> extends ColumnView<S, TableColumn<S, ?>> {
    final ObjectProperty<ObservableList<S>> items = new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());
    final ObjectProperty<Callback<TableView<S>, TableRow<S>>> rowFactory = new SimpleObjectProperty<>(this, "rowFactory");
    final ListChangeListener<S> follower = this::itemsChanged;
    private ObservableList<S> followed;

    public TableView() { this(FXCollections.observableArrayList()); }

    public TableView(ObservableList<S> items) {
        this.items.set(items);
        getStyleClass().add("table-view");
        Theme.needs("table-view", TableViewCss::rules);
        items.addListener(follower);
        followed = items;
        // not a change listener: that one is silent when an empty list replaces an empty list, as they are equal
        this.items.addListener(o -> {
            if (followed == getItems()) return;
            if (followed != null) followed.removeListener(follower);
            followed = getItems();
            if (followed != null) followed.addListener(follower);
            web_selection.clearSelection();
            web_sorting.apply();
            web_flow.rebuild();
            web_emptied();
        });
        web_flow.emptyRows = new EmptyRows(true, true);
        rowFactory.addListener((o, was, now) -> web_flow.rebuild());
        web_emptied();
    }

    @Override public ObservableList<S> web_rowItems() { return items.get() == null ? FXCollections.emptyObservableList() : items.get(); }
    @Override public String web_role() { return "grid"; }

    @Override
    public TableRow<S> web_newRow() {
        var factory = rowFactory.get();
        var row = factory == null ? new TableRow<S>() : factory.call(this);
        row.web_columns(this);
        return row;
    }

    @SuppressWarnings("unchecked")
    @Override public void web_fill(IndexedCell<?> row, S item) { ((TableRow<S>) row).updateItem(item, false); }

    /** Sorts a list that cannot sort itself; views of another list (filtered, sorted) are left alone. */
    @Override
    public void web_applySort(Comparator<S> comparator) {
        var list = getItems();
        if (comparator != null && list != null && !(list instanceof TransformationList<?, ?>)) FXCollections.sort(list, comparator);
    }

    private void itemsChanged(ListChangeListener.Change<? extends S> c) {
        web_selection.web_follow(c);
        c.reset();
        web_flow.changed(c);
        web_selection.web_publish();
        web_emptied();
    }

    /** Edits a cell, scrolling to its row. */
    public void edit(int row, TableColumn<S, ?> column) { web_editing.start(row, column); }

    public final ObjectProperty<ObservableList<S>> itemsProperty() { return items; }
    public final ObservableList<S> getItems() { return items.get(); }
    public final void setItems(ObservableList<S> value) { items.set(value); }
    public final ObjectProperty<Callback<TableView<S>, TableRow<S>>> rowFactoryProperty() { return rowFactory; }
    public final Callback<TableView<S>, TableRow<S>> getRowFactory() { return rowFactory.get(); }
    public final void setRowFactory(Callback<TableView<S>, TableRow<S>> value) { rowFactory.set(value); }
}
