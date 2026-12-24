package jfx2web;

import java.util.Comparator;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.TransformationList;

/**
 * A table's sort order and the comparator it makes. A SortedList as the items, its comparatorProperty bound to the
 * table's, sorts itself; a plain list is sorted where it is, as by JavaFX's default sort policy.
 */
final class TableSorting<S> {
    final TableView<S> table;
    final ObservableList<TableColumn<S, ?>> order = FXCollections.observableArrayList();
    final ReadOnlyObjectWrapper<Comparator<S>> comparator = new ReadOnlyObjectWrapper<>(this, "comparator");

    TableSorting(TableView<S> table) {
        this.table = table;
        order.addListener((ListChangeListener<TableColumn<S, ?>>) c -> sort());
    }

    /** A click on a header: ascending, then descending, then unsorted; with Shift the column is one more of the order. */
    @SuppressWarnings("unchecked")
    void click(TableColumn<?, ?> clicked, boolean add) {
        var column = (TableColumn<S, ?>) clicked;
        if (!column.isSortable()) return;
        if (!order.contains(column)) {
            column.setSortType(SortType.ASCENDING);
            if (add) order.add(column);
            else order.setAll(java.util.List.of(column));
        } else if (column.getSortType() == SortType.ASCENDING) {
            if (!add && order.size() > 1) order.setAll(java.util.List.of(column));
            column.setSortType(SortType.DESCENDING);
        } else if (add) order.remove(column);
        else order.clear();
    }

    void sort() {
        Comparator<S> all = null;
        for (var column : order) {
            var next = by(column);
            all = all == null ? next : all.thenComparing(next);
        }
        comparator.set(all);
        apply();
        table.headers();
    }

    /** Sorts a list that cannot sort itself; views of another list (filtered, sorted) are left alone. */
    void apply() {
        var items = table.getItems();
        if (comparator.get() != null && !(items instanceof TransformationList<?, ?>)) FXCollections.sort(items, comparator.get());
    }

    private <T> Comparator<S> by(TableColumn<S, T> column) {
        Comparator<S> up = (a, b) -> column.getComparator().compare(column.getCellData(a), column.getCellData(b));
        return column.getSortType() == SortType.DESCENDING ? up.reversed() : up;
    }
}
