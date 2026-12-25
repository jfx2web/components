package jfx2web;

import javafx.scene.control.TableColumnBase;

import java.util.ArrayList;

/** Unconstrained: a column takes what it is dragged to. Constrained: the columns share the view's width, the ones to the right giving way. */
final class ResizePolicies {
    private ResizePolicies() {}

    static boolean unconstrained(ResizeFeatures f) {
        if (f.column != null) f.column.web_resize(f.column.getWidth() + f.delta);
        return true;
    }

    static boolean constrained(ResizeFeatures f) {
        if (f.column == null) share(f.table);
        else give(f);
        return true;
    }

    /** Spreads the difference to the view's width equally over the columns, within each column's limits; whole pixels. */
    private static void share(ColumnView<?, ?> table) {
        var open = new ArrayList<TableColumnBase<?, ?>>();
        var total = 0.0;
        for (var column : table.getVisibleLeafColumns()) {
            total += column.getWidth();
            if (column.isResizable()) open.add(column);
        }
        var left = Math.floor(table.web_viewWidth()) - total;
        for (var round = 0; round < 8 && Math.abs(left) >= 1 && !open.isEmpty(); round++) {
            var equal = Math.floor(left / open.size());
            for (var i = open.size() - 1; i >= 0; i--) {
                var column = open.get(i);
                var was = column.getWidth();
                var part = i == 0 ? left : equal;
                column.web_resize(Math.floor(was + part));
                left -= column.getWidth() - was;
                if (Math.abs(column.getWidth() - was - part) >= 1) open.remove(i);
            }
        }
    }

    /** The dragged column grows by what the columns after it can give, and the other way round. */
    private static void give(ResizeFeatures f) {
        var columns = f.table.getVisibleLeafColumns();
        var from = columns.indexOf(f.column);
        if (from < 0 || !f.column.isResizable()) return;
        var was = f.column.getWidth();
        var want = Math.max(f.column.getMinWidth(), Math.min(f.column.getMaxWidth(), was + f.delta)) - was;
        var done = 0.0;
        for (var i = from + 1; i < columns.size() && Math.abs(want - done) >= 0.01; i++) {
            var next = columns.get(i);
            if (!next.isResizable()) continue;
            var before = next.getWidth();
            next.web_resize(before - (want - done));
            done += before - next.getWidth();
        }
        f.column.web_resize(was + done);
    }
}
