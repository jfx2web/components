package jfx2web;

import javafx.scene.control.TableColumnBase;

import java.util.Comparator;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/**
 * A table's sort order and the comparator it makes. A SortedList as the items, its comparatorProperty bound to the
 * table's, sorts itself; a plain list is sorted where it is, as by JavaFX's default sort policy.
 */
public final class TableSorting<R, C extends TableColumnBase<R, ?>> {
    final ColumnView<R, C> view;
    final ObservableList<C> order = FXCollections.observableArrayList();
    final ReadOnlyObjectWrapper<Comparator<R>> comparator = new ReadOnlyObjectWrapper<>(this, "comparator");

    TableSorting(ColumnView<R, C> view) {
        this.view = view;
        order.addListener((ListChangeListener<C>) c -> sort());
    }

    /** A click on a header: ascending, then descending, then unsorted; with Shift the column is one more of the order. */
    @SuppressWarnings("unchecked")
    void click(TableColumnBase<?, ?> clicked, boolean add) {
        var column = (C) clicked;
        if (!column.isSortable()) return;
        if (!order.contains(column)) {
            column.setSortType(SortType.ASCENDING);
            if (add) order.add(column);
            else order.setAll(List.of(column));
        } else if (column.getSortType() == SortType.ASCENDING) {
            if (!add && order.size() > 1) order.setAll(List.of(column));
            column.setSortType(SortType.DESCENDING);
        } else if (add) order.remove(column);
        else order.clear();
    }

    public void sort() {
        Comparator<R> all = null;
        for (var column : order) {
            var next = by((TableColumnBase<R, ?>) column);
            all = all == null ? next : all.thenComparing(next);
        }
        comparator.set(all);
        apply();
        view.web_headers();
    }

    public void apply() { view.web_applySort(comparator.get()); }

    private <T> Comparator<R> by(TableColumnBase<R, T> column) {
        Comparator<R> up = (a, b) -> column.getComparator().compare(column.getCellData(a), column.getCellData(b));
        return column.getSortType() == SortType.DESCENDING ? up.reversed() : up;
    }
}
